// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.isGone
import helium314.keyboard.keyboard.KeyboardSwitcher
import helium314.keyboard.keyboard.KeyboardTypeface
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.LatinIME
import helium314.keyboard.latin.R
import helium314.keyboard.latin.common.ColorType
import helium314.keyboard.latin.database.ClipboardDao
import helium314.keyboard.latin.databinding.ClipboardSuggestionBinding
import helium314.keyboard.latin.inputlogic.InputLogic
import helium314.keyboard.latin.personalization.PersonalizationHelper
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.settings.SettingsValues
import helium314.keyboard.latin.utils.SubtypeSettings
import helium314.keyboard.latin.utils.dpToPx
import helium314.keyboard.latin.utils.locale
import helium314.keyboard.latin.utils.prefs
import androidx.core.content.edit
import java.util.concurrent.Executors

/** What the YoloBoard toolbar keys do. */
class YoloActions(private val ime: LatinIME, private val inputLogic: InputLogic) {
    private val connection = inputLogic.mConnection
    private val main = Handler(Looper.getMainLooper())
    private val background = Executors.newSingleThreadExecutor()

    /** the last encrypted message that was offered automatically, so it's not shown again and again */
    private var lastShownSecret: String? = null
    private var dismissedCalculation: String? = null

    /** returns whether [code] was handled */
    fun onCode(code: Int): Boolean {
        when (code) {
            KeyCode.FIX_LAYOUT -> fixLayout(false)
            KeyCode.FIX_LAYOUT_ALL -> fixLayout(true)
            KeyCode.SECRET_TEXT -> secretText()
            KeyCode.GENERATE_PASSWORD -> insertPassword()
            KeyCode.TOGGLE_APP_INCOGNITO -> toggleAppIncognito()
            else -> return false
        }
        return true
    }

    fun onDestroy() {
        background.shutdown()
        main.removeCallbacksAndMessages(null)
    }

    private fun fixLayout(everything: Boolean) {
        inputLogic.finishInput()
        val selected = connection.getSelectedText(0)?.toString().orEmpty()
        val source = selected.ifEmpty {
            val before = connection.getTextBeforeCursor(if (everything) MAX_LENGTH else 100, 0)?.toString().orEmpty()
            if (everything) before else LayoutFixer.lastWord(before)
        }
        if (source.isBlank()) return
        val languages = SubtypeSettings.getEnabledSubtypes(true).map { it to it.locale().language }
        val ukrainian = languages.any { it.second == "uk" } && languages.none { it.second == "ru" }
        val fixed = LayoutFixer.convert(source, ukrainian)
        connection.beginBatchEdit()
        if (selected.isEmpty()) connection.deleteTextBeforeCursor(source.length)
        connection.commitText(fixed, 1)
        connection.endBatchEdit()

        // the next word will most likely be in the same language
        val language = if (!LayoutFixer.isCyrillic(fixed)) "en" else if (ukrainian) "uk" else "ru"
        if (Settings.getValues().mLocale.language != language)
            languages.firstOrNull { it.second == language }?.let { ime.switchToSubtype(it.first) }
    }

    private fun insertPassword() {
        val prefs = ime.prefs()
        inputLogic.finishInput()
        connection.commitText(PasswordGenerator.generate(
            prefs.getInt(YoloPrefs.PASSWORD_LENGTH, YoloPrefs.DEFAULT_PASSWORD_LENGTH),
            prefs.getBoolean(YoloPrefs.PASSWORD_SYMBOLS, YoloPrefs.DEFAULT_PASSWORD_SYMBOLS)
        ), 1)
    }

    private fun toggleAppIncognito() {
        val packageName = ime.currentInputEditorInfo?.packageName ?: return
        val incognito = !YoloPrefs.isIncognitoApp(ime.prefs(), packageName)
        YoloPrefs.setIncognitoApp(ime.prefs(), packageName, incognito)
        toast(if (incognito) R.string.yolo_incognito_app_on else R.string.yolo_incognito_app_off)
    }

    /** encrypts the text in the field, or shows the content of an encrypted message from the field or clipboard */
    private fun secretText() {
        val phrase = SecretPhrase.get(ime.prefs()) ?: return toast(R.string.yolo_secret_no_phrase)
        inputLogic.finishInput()
        val text = fieldText() ?: return toast(R.string.yolo_secret_too_long)
        val message = SecretText.find(text) ?: if (text.isBlank())
            ime.clipboardHistoryManager.getPrimaryClipIfText()?.let { SecretText.find(it) } ?: return toast(R.string.yolo_secret_nothing)
        else null
        if (message != null) {
            decrypt(message, phrase) { toast(R.string.yolo_secret_wrong_phrase) }
            return
        }
        // deriving the key takes a moment
        background.execute {
            val encrypted = SecretText.encrypt(text, phrase)
            main.post {
                // the user may have continued typing or switched to a different field
                if (fieldText() != text) return@post
                inputLogic.finishInput()
                connection.beginBatchEdit()
                connection.setSelection(0, text.length)
                connection.commitText(encrypted, 1)
                connection.endBatchEdit()
            }
        }
    }

    /** null if the text is too long to be sure that it's complete */
    private fun fieldText(): String? {
        val before = connection.getTextBeforeCursor(MAX_LENGTH, 0) ?: ""
        val after = connection.getTextAfterCursor(MAX_LENGTH, 0) ?: ""
        if (before.length >= MAX_LENGTH || after.length >= MAX_LENGTH) return null
        return "$before${connection.getSelectedText(0) ?: ""}$after"
    }

    private fun decrypt(message: String, phrase: String, onError: () -> Unit) = background.execute {
        val decrypted = SecretText.decrypt(message, phrase)
        main.post {
            if (decrypted == null) onError()
            else showSecret(decrypted)
        }
    }

    /** The message is only shown on the keyboard, it's never stored and the app doesn't get it. */
    private fun showSecret(text: String) {
        val strip = ime.suggestionStripView
        if (strip == null || !ime.isInputViewShown) return
        val colors = Settings.getValues().mColors
        val textView = TextView(ime)
        textView.text = text
        textView.setTextColor(colors.get(ColorType.KEY_TEXT))
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        textView.gravity = Gravity.CENTER_VERTICAL
        textView.setPadding(12.dpToPx(ime.resources), 0, 12.dpToPx(ime.resources), 0)
        KeyboardTypeface.applyToTextView(textView)
        val scroll = ScrollView(ime)
        scroll.isFillViewport = true
        scroll.addView(textView)
        scroll.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        strip.setToolbarVisibility(false)
        strip.setExternalSuggestionView(scroll, true)
    }

    /** returns whether [clip] is an encrypted message that is going to be shown instead of a paste suggestion */
    fun onClipSuggestion(clip: CharSequence): Boolean {
        val message = SecretText.find(clip) ?: return false
        if (message == lastShownSecret) return false
        val phrase = SecretPhrase.get(ime.prefs()) ?: return false
        lastShownSecret = message
        decrypt(message, phrase) { } // probably for a different phrase
        return true
    }

    /** a view with the result if the text before the cursor is a calculation like "12*3=" */
    fun getCalculationView(parent: ViewGroup): View? {
        if (connection.codePointBeforeCursor != '='.code) return null // most common case, needs to be fast
        if (!ime.prefs().getBoolean(YoloPrefs.CALCULATOR, YoloPrefs.DEFAULT_CALCULATOR)) return null
        val text = connection.getTextBeforeCursor(80, 0)?.toString() ?: return null
        if (text == dismissedCalculation) return null
        dismissedCalculation = null
        val result = Calculator.resultFor(text) ?: return null

        val binding = ClipboardSuggestionBinding.inflate(LayoutInflater.from(ime), parent, false)
        val colors = Settings.getValues().mColors
        binding.clipboardSuggestionText.text = result
        binding.clipboardSuggestionText.setTextColor(colors.get(ColorType.KEY_TEXT))
        KeyboardTypeface.applyToTextView(binding.clipboardSuggestionText)
        colors.setBackground(binding.root, ColorType.CLIPBOARD_SUGGESTION_BACKGROUND)
        colors.setColor(binding.clipboardSuggestionClose, ColorType.REMOVE_SUGGESTION_ICON)
        binding.clipboardSuggestionText.setOnClickListener {
            binding.root.isGone = true
            ime.onTextInput(result)
        }
        binding.clipboardSuggestionClose.setOnClickListener {
            dismissedCalculation = text
            ime.setNeutralSuggestionStrip()
        }
        return binding.root
    }

    private fun toast(id: Int) = KeyboardSwitcher.getInstance().showToast(ime.getString(id), false)

    companion object {
        private const val MAX_LENGTH = 10_000

        /** excludes the keyboard from screenshots and screen recordings, depending on the setting */
        @JvmStatic
        fun protectWindow(window: Window?, settingsValues: SettingsValues, context: Context) {
            if (window == null) return
            val secure = when (YoloPrefs.hideFromScreenshots(context.prefs())) {
                YoloPrefs.HideFromScreenshots.NEVER -> false
                YoloPrefs.HideFromScreenshots.PASSWORDS -> settingsValues.mInputAttributes.mIsPasswordField
                YoloPrefs.HideFromScreenshots.ALWAYS -> true
            }
            val isSecure = window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0
            if (secure == isSecure) return
            window.setFlags(if (secure) WindowManager.LayoutParams.FLAG_SECURE else 0, WindowManager.LayoutParams.FLAG_SECURE)
        }

        /** forgets everything that was learned from typing: words, clipboard, recent emojis */
        fun wipe(context: Context) {
            PersonalizationHelper.removeAllUserHistoryDictionaries(context)
            ClipboardDao.getInstance(context)?.clear()
            context.prefs().edit { remove(Settings.PREF_RECENT_EMOJIS) }
            KeyboardSwitcher.getInstance().setThemeNeedsReload() // the emoji view keeps recent emojis
        }
    }
}
