package com.xiaobaotv.app.data.parser

import com.squareup.moshi.JsonReader
import okio.Buffer

object HtmlBody {

    /**
     * ibaotv.com sometimes answers a normal page request with the HTML wrapped in a
     * JSON string ("<!DOCTYPE html>..." with escaped quotes and slashes). Seen on the
     * phone for detail pages, so every HTML fetch runs its body through this before parsing.
     * Plain HTML is returned unchanged. Uses Moshi rather than org.json so it also runs in
     * JVM unit tests.
     */
    fun unwrap(body: String): String {
        val trimmed = body.trimStart()
        if (!trimmed.startsWith("\"")) return body
        return try {
            val reader = JsonReader.of(Buffer().writeUtf8(trimmed))
            reader.isLenient = true
            if (reader.peek() == JsonReader.Token.STRING) reader.nextString() else body
        } catch (_: Exception) {
            body
        }
    }
}
