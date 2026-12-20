package com.xiaobaotv.app.data.remote

/**
 * The one place the site's address lives. The old www.xiaobaotv.tv is down;
 * the same MacCMS site now runs at ibaotv.com with every page under /index.php/vod/.
 * No trailing slash: callers add their own path. Retrofit adds the slash it needs.
 */
const val SITE_BASE_URL = "https://ibaotv.com"
