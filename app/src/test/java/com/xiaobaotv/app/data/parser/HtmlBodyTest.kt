package com.xiaobaotv.app.data.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class HtmlBodyTest {

    private val page = """<!DOCTYPE html><html><body><h1 class="title">雷·古恩</h1>""" +
        """<ul class="myui-content__list"><li><a href="/index.php/vod/play/id/85607/sid/1/nid/1.html">HD</a></li></ul></body></html>"""

    @Test
    fun plainHtml_isUnchanged() {
        assertEquals(page, HtmlBody.unwrap(page))
    }

    @Test
    fun jsonWrappedHtml_isUnwrappedAndParses() {
        val wrapped = "\"" + page.replace("\"", "\\\"").replace("/", "\\/") + "\""
        val html = HtmlBody.unwrap(wrapped)
        assertEquals(page, html)
        assertNotNull(VodDetailParser.parse(html, 85607))
        assertEquals(1, PlayPageParser.parseVideoSources(html).single().episodes.size)
    }
}
