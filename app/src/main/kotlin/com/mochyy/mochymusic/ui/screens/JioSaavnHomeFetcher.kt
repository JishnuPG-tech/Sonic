package com.mochyy.mochymusic.ui.screens

import com.mochyy.mochymusic.module.catalog.AlbumItem
import com.mochyy.mochymusic.module.catalog.CatalogArtistRef
import com.mochyy.mochymusic.module.catalog.CatalogItem
import com.mochyy.mochymusic.module.catalog.HomePage
import com.mochyy.mochymusic.module.catalog.PlaylistItem
import com.mochyy.mochymusic.module.catalog.SongItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val JIOSAAVN_LAUNCH_URL =
    "https://www.jiosaavn.com/api.php?__call=webapi.getLaunchData&api_version=4&_format=json&_marker=0&ctx=web6dot0"

internal suspend fun fetchJioSaavnHomeSections(): List<HomePage.Section> = withContext(Dispatchers.IO) {
    val raw = runCatching {
        val conn = (URL(JIOSAAVN_LAUNCH_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android) Mochyx")
            setRequestProperty("Accept", "application/json")
        }
        try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }.getOrNull() ?: return@withContext emptyList()

    runCatching {
        val root = JSONObject(raw)
        val sections = mutableListOf<HomePage.Section>()

        parseItems(root.optJSONArray("new_trending")).takeIf { it.isNotEmpty() }?.let { items ->
            sections.add(HomePage.Section(title = "Trending Now", items = items))
        }
        parseItems(root.optJSONArray("charts")).takeIf { it.isNotEmpty() }?.let { items ->
            sections.add(HomePage.Section(title = "Top Charts", items = items))
        }
        parseItems(root.optJSONArray("new_albums")).takeIf { it.isNotEmpty() }?.let { items ->
            sections.add(HomePage.Section(title = "New Releases", items = items))
        }
        parseItems(root.optJSONArray("top_playlists")).takeIf { it.isNotEmpty() }?.let { items ->
            sections.add(HomePage.Section(title = "Top Playlists", items = items))
        }
        sections
    }.getOrDefault(emptyList())
}

private fun parseItems(array: JSONArray?): List<CatalogItem> {
    if (array == null) return emptyList()
    val out = mutableListOf<CatalogItem>()
    for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
        val title = unescapeHtml(obj.optString("title")).takeIf { it.isNotBlank() } ?: continue
        val subtitle = unescapeHtml(obj.optString("subtitle"))
        val image = obj.optString("image").replace("150x150", "500x500").takeIf { it.startsWith("http") }
        val type = obj.optString("type").lowercase()

        when (type) {
            "song" -> {
                val more = obj.optJSONObject("more_info")
                val duration = more?.optString("duration")?.toIntOrNull()
                out.add(
                    SongItem(
                        id = "saavn_$id",
                        title = title,
                        artists = if (subtitle.isNotBlank()) listOf(CatalogArtistRef(name = subtitle, id = null)) else emptyList(),
                        duration = duration,
                        thumbnail = image.orEmpty(),
                    ),
                )
            }
            "album" -> {
                out.add(
                    AlbumItem(
                        browseId = "saavn_album_$id",
                        playlistId = "saavn_album_$id",
                        title = title,
                        artists = if (subtitle.isNotBlank()) listOf(CatalogArtistRef(name = subtitle, id = null)) else emptyList(),
                        thumbnail = image.orEmpty(),
                    ),
                )
            }
            else -> {
                out.add(
                    PlaylistItem(
                        id = "saavn_pl_$id",
                        title = title,
                        author = if (subtitle.isNotBlank()) CatalogArtistRef(name = subtitle, id = null) else null,
                        songCountText = null,
                        thumbnail = image,
                        playEndpoint = null,
                        shuffleEndpoint = null,
                        radioEndpoint = null,
                    ),
                )
            }
        }
    }
    return out
}

private fun unescapeHtml(text: String): String = text
    .replace("&quot;", "\"")
    .replace("&#039;", "'")
    .replace("&apos;", "'")
    .replace("&lt;", "<")
    .replace("&gt;", ">")
    .replace("&amp;", "&")
    .trim()
