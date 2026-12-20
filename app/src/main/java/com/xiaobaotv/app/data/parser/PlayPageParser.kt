package com.xiaobaotv.app.data.parser

import com.xiaobaotv.app.domain.model.Episode
import com.xiaobaotv.app.domain.model.VideoSource
import com.squareup.moshi.JsonReader
import okio.Buffer
import org.jsoup.Jsoup
import timber.log.Timber

object PlayPageParser {

    fun parseVideoSources(html: String): List<VideoSource> {
        val sources = mutableListOf<VideoSource>()
        try {
            val doc = Jsoup.parse(html)

            // 1. Find source tabs
            val tabElements = doc.select(".myui-panel_hd li a")
            val tabNames = tabElements.map { it.text() }

            // 2. Find episode lists for each source
            val episodeLists = doc.select(".myui-content__list")

            episodeLists.forEachIndexed { index, ul ->
                val name = if (index < tabNames.size) tabNames[index] else "线路 ${index + 1}"
                val episodes = ul.select("li a").mapIndexed { epIndex, a ->
                    Episode(
                        index = epIndex + 1,
                        name = a.text(),
                        url = a.attr("href")
                    )
                }
                sources.add(VideoSource(name, episodes))
            }
        } catch (e: Exception) {
            Timber.e(e, "Error parsing play page")
        }
        return sources
    }

    /**
     * Extract the actual .m3u8 or .mp4 URL from a play page HTML.
     * This usually requires parsing the "player_xxxx" Javascript variable.
     */
    fun extractPlaybackUrl(html: String): String? {
        try {
            // Handle server behavior: sometimes returns HTML wrapped in a JSON string
            // (content-type: application/json) with escaped quotes. Unwrap it first.
            val processed = try {
                val trimmed = html.trim()
                if (trimmed.startsWith("\"")) {
                    org.json.JSONTokener(trimmed).nextValue() as String
                } else {
                    html
                }
            } catch (_: Exception) {
                html
            }

            // 1. Preferred: read "url" from the player JSON object
            //    (var player_aaaa = {...}). The page has other "url" keys too:
            //    the MacCMS config ("url":"ibaotv.com") comes before it, and
            //    ibaotv.com adds another "url" after it, so "last match" is no
            //    longer the video.
            extractPlayerJsonUrl(processed)?.let { return it }

            // 2. Fallback: scan every "url":"..." value and take the last one
            //    that is a real http(s) address after unescaping \/ to /.
            val regex = "\"url\":\"([^\"]+)\"".toRegex()
            val rawUrl = regex.findAll(processed)
                .map { it.groupValues[1].replace("\\/", "/") }
                .lastOrNull { it.startsWith("http") }

            if (rawUrl != null) return rawUrl
        } catch (e: Exception) {
            Timber.e(e, "Error extracting playback URL")
        }
        return null
    }

    private val PLAYER_VAR_REGEX = Regex("""player_\w+\s*=\s*\{""")

    /** Finds `player_xxx = {...}`, cuts out the balanced JSON object and reads its top-level "url". */
    private fun extractPlayerJsonUrl(html: String): String? {
        val match = PLAYER_VAR_REGEX.find(html) ?: return null
        val start = match.range.last // index of the opening '{'
        val json = sliceJsonObject(html, start) ?: return null
        return try {
            val reader = JsonReader.of(Buffer().writeUtf8(json))
            reader.isLenient = true
            var url: String? = null
            reader.beginObject()
            while (reader.hasNext()) {
                if (reader.nextName() == "url" && reader.peek() == JsonReader.Token.STRING) {
                    url = reader.nextString()
                } else {
                    reader.skipValue()
                }
            }
            reader.endObject()
            url?.trim()?.takeIf { it.startsWith("http") }
        } catch (e: Exception) {
            Timber.w(e, "Player JSON could not be read, falling back to regex")
            null
        }
    }

    /** Returns the text of the JSON object that opens at [start], honouring strings and escapes. */
    private fun sliceJsonObject(text: String, start: Int): String? {
        var depth = 0
        var inString = false
        var escaped = false
        for (i in start until text.length) {
            val c = text[i]
            if (inString) {
                when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == '"' -> inString = false
                }
                continue
            }
            when (c) {
                '"' -> inString = true
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return text.substring(start, i + 1)
                }
            }
        }
        return null
    }
}
