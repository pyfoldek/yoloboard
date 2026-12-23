// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

/** Removes tracking parameters from links and invisible characters from text. */
object LinkCleaner {
    private val url = Regex("https?://[^\\s<>\"]+", RegexOption.IGNORE_CASE)

    private val trackingPrefixes = listOf("utm_", "mc_", "pk_", "piwik_", "matomo_", "hsa_", "oly_", "vero_", "ga_", "_hs", "yclid", "ysclid")
    private val tracking = setOf(
        "fbclid", "gclid", "gclsrc", "dclid", "gbraid", "wbraid", "msclkid", "twclid", "ttclid", "igshid", "igsh",
        "mkt_tok", "_openstat", "erid", "wickedid", "s_cid", "ref_src", "ref_url", "srsltid", "epik", "rb_clickid", "_gl", "mibextid",
    )
    // these names mean something else on other sites
    private val perHost = mapOf(
        "youtube.com" to setOf("si", "feature", "pp"),
        "youtu.be" to setOf("si", "feature"),
        "open.spotify.com" to setOf("si", "context"),
        "twitter.com" to setOf("s", "t"),
        "x.com" to setOf("s", "t"),
        "tiktok.com" to setOf("_t", "_r", "is_from_webapp", "sender_device", "share_app_id", "share_link_id", "tt_from", "u_code", "user_id"),
        "vk.com" to setOf("from", "ref"),
    )

    // zero width characters are used to mark copies of a text; joiners (200c, 200d) are left alone, emoji and some languages need them
    private val invisible = Regex("[\u200b\u2060-\u2064\u180e\ufeff\u00ad]")

    fun clean(text: String): String = url.replace(text) { cleanUrl(it.value) }.replace(invisible, "")

    fun cleanUrl(link: String): String {
        val queryStart = link.indexOf('?')
        val fragmentStart = link.indexOf('#').let { if (it < 0) link.length else it }
        if (queryStart < 0 || queryStart > fragmentStart) return link
        val host = link.substringAfter("://").takeWhile { it != '/' && it != '?' && it != ':' }.lowercase()
        val hostParams = perHost.entries.filter { host == it.key || host.endsWith("." + it.key) }.flatMap { it.value }
        val params = link.substring(queryStart + 1, fragmentStart).split('&')
        val kept = params.filterNot { param ->
            val name = param.substringBefore('=').lowercase()
            name in tracking || name in hostParams || trackingPrefixes.any { name.startsWith(it) }
        }
        if (kept.size == params.size) return link
        val query = if (kept.isEmpty()) "" else "?" + kept.joinToString("&")
        return link.substring(0, queryStart) + query + link.substring(fragmentStart)
    }
}
