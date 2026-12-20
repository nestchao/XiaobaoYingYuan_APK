package com.xiaobaotv.app.data.parser

import org.junit.Assert.assertEquals
import org.junit.Test

class ShowPageParserTest {

    @Test
    fun buildShowPageUrl_usesSitePaginationFormat() {
        assertEquals(
            "https://ibaotv.com/index.php/vod/show/id/21.html",
            ShowPageParser.buildShowPageUrl(typeId = 21, page = 1)
        )
        assertEquals(
            "https://ibaotv.com/index.php/vod/show/id/21/page/2.html",
            ShowPageParser.buildShowPageUrl(typeId = 21, page = 2)
        )
    }

    @Test
    fun parse_readsIdFromNewDetailLinks() {
        val html = """
            <div class="myui-vodlist__box">
              <a class="myui-vodlist__thumb" href="/index.php/vod/detail/id/123456.html"
                 title="测试片" data-original="/upload/vod/poster.jpg">
                <span class="pic-text text-right">更新至第3集</span>
              </a>
              <div class="myui-vodlist__detail"><p class="text-muted">纪录片</p></div>
            </div>
        """.trimIndent()

        val items = ShowPageParser.parse(html, typeId = 21)

        assertEquals(1, items.size)
        assertEquals(123456, items[0].id)
        assertEquals("测试片", items[0].name)
        assertEquals("https://ibaotv.com/upload/vod/poster.jpg", items[0].pic)
        assertEquals(21, items[0].typeId)
    }
}
