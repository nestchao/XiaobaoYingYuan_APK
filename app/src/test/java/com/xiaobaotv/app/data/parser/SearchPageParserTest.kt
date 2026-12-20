package com.xiaobaotv.app.data.parser

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchPageParserTest {

    @Test
    fun buildSearchUrl_usesPagedFormForEveryPage() {
        // The short /search/wd/{q}.html form returns 0 results on ibaotv.com,
        // so page 1 uses the paged form too.
        assertEquals(
            "https://ibaotv.com/index.php/vod/search/page/1/wd/%E6%B5%B7.html",
            SearchPageParser.buildSearchUrl("海", page = 1)
        )
        assertEquals(
            "https://ibaotv.com/index.php/vod/search/page/2/wd/%E6%B5%B7.html",
            SearchPageParser.buildSearchUrl("海", page = 2)
        )
    }

    @Test
    fun parse_readsIdFromNewDetailLinks() {
        val html = """
            <ul id="searchList">
              <li class="clearfix">
                <a class="myui-vodlist__thumb" href="/index.php/vod/detail/id/987.html"
                   title="海边" data-original="https://img.example/p.jpg"></a>
              </li>
            </ul>
        """.trimIndent()

        val items = SearchPageParser.parse(html, "海")

        assertEquals(1, items.size)
        assertEquals(987, items[0].id)
        assertEquals("海边", items[0].name)
    }
}
