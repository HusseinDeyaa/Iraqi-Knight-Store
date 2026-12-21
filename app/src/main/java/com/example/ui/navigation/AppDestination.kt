package com.example.ui.navigation

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val BOOKMARKS = "bookmarks"
    const val MORE = "more"
    const val POST_DETAIL = "post_detail/{postId}"
    const val PAGE_DETAIL = "page_detail/{pageId}"
    const val LIVE_SITE = "live_site"

    fun postDetail(postId: String): String = "post_detail/${android.net.Uri.encode(postId)}"
    fun pageDetail(pageId: String): String = "page_detail/${android.net.Uri.encode(pageId)}"
}
