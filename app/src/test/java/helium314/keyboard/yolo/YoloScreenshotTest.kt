// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Looper
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.edit
import helium314.keyboard.ShadowInputMethodManager2
import helium314.keyboard.ShadowLocaleManagerCompat
import helium314.keyboard.ShadowProximityInfo
import helium314.keyboard.keyboard.KeyboardSwitcher
import helium314.keyboard.latin.InputAttributes
import helium314.keyboard.latin.LatinIME
import helium314.keyboard.latin.RichInputMethodManager
import helium314.keyboard.latin.common.LocaleUtils.constructLocale
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.SubtypeSettings
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.settings.WelcomeWizard
import helium314.keyboard.settings.screens.AppearanceScreen
import helium314.keyboard.settings.screens.LanguageScreen
import helium314.keyboard.settings.screens.MainSettingsScreen
import helium314.keyboard.settings.screens.PrivacyScreen
import helium314.keyboard.settings.screens.ToolsScreen
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowBuild
import java.io.File
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertTrue

/** Draws screens and keyboards to build/screens, so the look can be reviewed without a device. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    qualifiers = "ru-rRU-w411dp-h891dp-night-420dpi",
    shadows = [ShadowLocaleManagerCompat::class, ShadowInputMethodManager2::class, ShadowProximityInfo::class]
)
class YoloScreenshotTest {
    private val fingerprint = Build.FINGERPRINT

    // rounded shapes are replaced with rectangles otherwise
    @Before fun setup() = ShadowBuild.setFingerprint("screenshots")
    @After fun tearDown() = ShadowBuild.setFingerprint(fingerprint)

    @Test fun mainScreen() = screen("main") { MainSettingsScreen({}, {}) }
    @Test fun appearance() = screen("appearance") { AppearanceScreen {} }
    @Test fun privacy() = screen("privacy") { PrivacyScreen {} }
    @Test fun tools() = screen("tools") { ToolsScreen {} }
    @Test fun languages() = screen("languages") { LanguageScreen {} }
    @Test fun welcome() = screen("welcome") { WelcomeWizard({}, {}) }
    @Test fun mainScreenLight() {
        RuntimeEnvironment.setQualifiers("+notnight")
        screen("main-light") { MainSettingsScreen({}, {}) }
    }

    @Test fun keyboardDark() = keyboard("keyboard-dark")
    @Test fun keyboardGreen() = keyboard("keyboard-green-pill") {
        it.edit { putString(YoloPrefs.PALETTE, YoloPalette.GREEN.name); putInt(YoloPrefs.CORNERS, 100) }
    }
    @Test fun keyboardAmoled() = keyboard("keyboard-amoled") {
        it.edit { putString(YoloPrefs.PALETTE, YoloPalette.ORANGE.name); putBoolean(YoloPrefs.AMOLED, true); putInt(YoloPrefs.CORNERS, 25) }
    }
    @Test fun keyboardLight() {
        RuntimeEnvironment.setQualifiers("+notnight")
        keyboard("keyboard-light")
    }

    private fun screen(name: String, content: @Composable () -> Unit) {
        val activity = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        activity.prefs().edit { clear() }
        activity.setContentView(ComposeView(activity).apply { setContent { Theme { Surface { content() } } } })
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        save(name, activity.window.decorView)
    }

    private fun keyboard(name: String, configure: (android.content.SharedPreferences) -> Unit = {}) {
        val ime = Robolectric.setupService(LatinIME::class.java)
        ime.prefs().edit { clear() } // some settings are cached in static fields
        configure(ime.prefs())
        val editorInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
            packageName = "org.example"
        }
        val switcher = KeyboardSwitcher.getInstance()
        val russian = SubtypeSettings.getResourceSubtypesForLocale("ru".constructLocale()).first()
        SubtypeSettings.addEnabledSubtype(ime.prefs(), russian)
        RichInputMethodManager.getInstance().onSubtypeChanged(russian)
        Settings.getInstance().loadSettings(ime, "ru".constructLocale(), InputAttributes(editorInfo, false, ime.packageName))
        switcher.setThemeNeedsReload()
        val view = switcher.onCreateInputView(ime, false)
        ime.setInputView(view)
        switcher.loadKeyboard(editorInfo, Settings.getValues(), 0, null, null)
        view.measure(
            View.MeasureSpec.makeMeasureSpec(ime.resources.displayMetrics.widthPixels, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(ime.resources.displayMetrics.heightPixels, View.MeasureSpec.AT_MOST)
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300))
        save(name, view)
    }

    private fun save(name: String, view: View) {
        assertTrue(view.width > 0 && view.height > 0, "$name is empty")
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val file = File("build/screens/$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
