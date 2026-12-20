package com.xiaobaotv.app.data.parser

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayPageParserTest {

    // Shape of an ibaotv.com play page: the MacCMS config "url" first, then the
    // player JSON, then an extra "url" key (a detail link) after the player JSON.
    private val playPage = """
        <html><head>
        <script type="text/javascript">var maccms={"path":"","mid":"1","url":"ibaotv.com","wapurl":"ibaotv.com","mob_status":"0"};</script>
        </head><body>
        <div class="myui-player__video">
        <script type="text/javascript">var player_aaaa={"flag":"play","encrypt":0,"trysee":0,"points":0,"link":"\/index.php\/vod\/play\/id\/123\/sid\/1\/nid\/2.html","link_next":"\/index.php\/vod\/play\/id\/123\/sid\/1\/nid\/3.html","link_pre":"\/index.php\/vod\/play\/id\/123\/sid\/1\/nid\/1.html","vod_data":{"vod_name":"测试片","vod_actor":"甲,乙","vod_director":"丙","vod_class":"纪录片"},"url":"https:\/\/vip.example-cdn.com\/20261201\/abcd\/index.m3u8","url_next":"https:\/\/vip.example-cdn.com\/20261201\/efgh\/index.m3u8","from":"ffm3u8","server":"no","note":"","id":"123","sid":1,"nid":2}</script>
        </div>
        <script type="application/ld+json">{"@context":"https://schema.org","name":"测试片","url":"/index.php/vod/detail/id/123.html"}</script>
        <script>var page_info={"url":"ibaotv.com/index.php/vod/detail/id/123.html"};</script>
        </body></html>
    """.trimIndent()

    @Test
    fun extractPlaybackUrl_readsUrlFromPlayerJson() {
        assertEquals(
            "https://vip.example-cdn.com/20261201/abcd/index.m3u8",
            PlayPageParser.extractPlaybackUrl(playPage)
        )
    }

    @Test
    fun extractPlaybackUrl_fallbackTakesLastHttpUrl() {
        // No player_xxx variable: the regex fallback must skip the config
        // value and the trailing relative link, and keep the http one.
        val html = """
            <script>var maccms={"url":"ibaotv.com"};</script>
            <script>var cfg={"url":"https:\/\/cdn.example.com\/v\/index.m3u8"};</script>
            <script>var page_info={"url":"\/index.php\/vod\/detail\/id\/1.html"};</script>
        """.trimIndent()

        assertEquals(
            "https://cdn.example.com/v/index.m3u8",
            PlayPageParser.extractPlaybackUrl(html)
        )
    }
}
