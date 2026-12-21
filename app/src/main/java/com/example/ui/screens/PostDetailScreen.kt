package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextDecrease
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.BlogPage
import com.example.data.model.BlogPost
import com.example.ui.components.PostImage

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostDetailScreen(
    post: BlogPost?,
    isBookmarked: Boolean,
    fontScale: Float,
    onBack: () -> Unit,
    onToggleBookmark: (BlogPost) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bgHex = MaterialTheme.colorScheme.background.toHex()
    val textHex = MaterialTheme.colorScheme.onBackground.toHex()
    val mutedHex = MaterialTheme.colorScheme.onSurfaceVariant.toHex()
    val accentHex = MaterialTheme.colorScheme.primary.toHex()
    val surfaceHex = MaterialTheme.colorScheme.surfaceContainer.toHex()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                title = {
                    Text(
                        text = post?.categories?.firstOrNull() ?: stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onFontScaleChange((fontScale - 0.1f).coerceAtLeast(0.85f)) },
                        modifier = Modifier.testTag("font_decrease_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TextDecrease,
                            contentDescription = stringResource(R.string.font_smaller),
                        )
                    }
                    IconButton(
                        onClick = { onFontScaleChange((fontScale + 0.1f).coerceAtMost(1.45f)) },
                        modifier = Modifier.testTag("font_increase_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TextIncrease,
                            contentDescription = stringResource(R.string.font_larger),
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (post != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 3.dp,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { onToggleBookmark(post) },
                            modifier = Modifier.testTag("detail_bookmark_button"),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(
                                    if (isBookmarked) R.string.bookmark_remove else R.string.bookmark_add
                                ),
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TITLE, post.title)
                                    putExtra(Intent.EXTRA_TEXT, "${post.title}\n${post.link}")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, post.title))
                            },
                            modifier = Modifier.testTag("detail_share_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.share),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = {
                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(post.link))
                                context.startActivity(browserIntent)
                            },
                            modifier = Modifier.testTag("detail_browser_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.OpenInBrowser,
                                contentDescription = stringResource(R.string.open_in_browser),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (post == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "المحتوى غير متوفر حالياً",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Scaffold
        }

        val styledHtml = remember(post.contentHtml, bgHex, textHex, mutedHex, accentHex, surfaceHex, fontScale) {
            buildStyledRtlHtml(
                bodyHtml = post.contentHtml,
                bgHex = bgHex,
                textHex = textHex,
                mutedHex = mutedHex,
                accentHex = accentHex,
                surfaceHex = surfaceHex,
                fontSizePx = (16f * fontScale).toInt(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
            ) {
                PostImage(
                    imageUrl = post.imageUrl,
                    contentDescription = post.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(20.dp)),
                )

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    if (post.categories.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            post.categories.forEach { cat ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = post.authorName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (post.formattedDate.isNotBlank()) {
                            Text(
                                text = post.formattedDate,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(R.string.reading_time_format, post.readingMinutes),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    ArticleHtmlWebView(
                        html = styledHtml,
                        baseUrl = post.link,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageDetailScreen(
    page: BlogPage?,
    fontScale: Float,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgHex = MaterialTheme.colorScheme.background.toHex()
    val textHex = MaterialTheme.colorScheme.onBackground.toHex()
    val mutedHex = MaterialTheme.colorScheme.onSurfaceVariant.toHex()
    val accentHex = MaterialTheme.colorScheme.primary.toHex()
    val surfaceHex = MaterialTheme.colorScheme.surfaceContainer.toHex()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                title = {
                    Text(
                        text = page?.title ?: stringResource(R.string.pages_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (page == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "الصفحة غير متوفرة حالياً",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Scaffold
        }

        val styledHtml = remember(page.contentHtml, bgHex, textHex, mutedHex, accentHex, surfaceHex, fontScale) {
            buildStyledRtlHtml(
                bodyHtml = page.contentHtml,
                bgHex = bgHex,
                textHex = textHex,
                mutedHex = mutedHex,
                accentHex = accentHex,
                surfaceHex = surfaceHex,
                fontSizePx = (16f * fontScale).toInt(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                ArticleHtmlWebView(
                    html = styledHtml,
                    baseUrl = page.link,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ArticleHtmlWebView(
    html: String,
    baseUrl: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                settings.apply {
                    javaScriptEnabled = false
                    loadWithOverviewMode = true
                    useWideViewPort = false
                    cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                    builtInZoomControls = false
                    displayZoomControls = false
                    defaultTextEncodingName = "utf-8"
                }
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?,
                    ): Boolean {
                        val url = request?.url ?: return false
                        return try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, url))
                            true
                        } catch (_: Exception) {
                            false
                        }
                    }
                }
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null)
        },
    )
}

private fun Color.toHex(): String =
    String.format("#%06X", 0xFFFFFF and this.toArgb())

private fun buildStyledRtlHtml(
    bodyHtml: String,
    bgHex: String,
    textHex: String,
    mutedHex: String,
    accentHex: String,
    surfaceHex: String,
    fontSizePx: Int,
): String {
    return """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0" />
            <style>
                * {
                    box-sizing: border-box;
                    max-width: 100%;
                }
                html, body {
                    margin: 0;
                    padding: 0 0 24px 0;
                    background-color: $bgHex;
                    color: $textHex;
                    direction: rtl;
                    text-align: right;
                    font-family: -apple-system, 'Noto Sans Arabic', Roboto, sans-serif;
                    font-size: ${fontSizePx}px;
                    line-height: 1.85;
                    word-wrap: break-word;
                    overflow-wrap: break-word;
                }
                h1, h2, h3, h4 {
                    color: $textHex;
                    line-height: 1.45;
                    margin-top: 20px;
                    margin-bottom: 10px;
                }
                p {
                    margin: 0 0 14px 0;
                }
                a {
                    color: $accentHex;
                    text-decoration: underline;
                    font-weight: 600;
                }
                img {
                    display: block;
                    max-width: 100% !important;
                    height: auto !important;
                    border-radius: 14px;
                    margin: 14px auto;
                }
                blockquote {
                    margin: 14px 0;
                    padding: 12px 16px;
                    border-right: 4px solid $accentHex;
                    background-color: $surfaceHex;
                    border-radius: 10px;
                    color: $mutedHex;
                }
                pre, code {
                    direction: ltr;
                    text-align: left;
                    background-color: $surfaceHex;
                    border-radius: 8px;
                    padding: 2px 6px;
                    overflow-x: auto;
                }
                pre {
                    padding: 12px;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                    margin: 14px 0;
                    display: block;
                    overflow-x: auto;
                }
                th, td {
                    border: 1px solid $surfaceHex;
                    padding: 8px 10px;
                }
                iframe {
                    width: 100% !important;
                    min-height: 220px;
                    border-radius: 12px;
                    border: none;
                }
                .separator {
                    margin: 8px 0 !important;
                    text-align: center !important;
                }
            </style>
        </head>
        <body>
            $bodyHtml
        </body>
        </html>
    """.trimIndent()
}
