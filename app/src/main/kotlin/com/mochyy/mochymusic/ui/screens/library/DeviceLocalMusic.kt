package com.mochyy.mochymusic.ui.screens.library

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.mochyy.mochymusic.db.entities.ArtistEntity
import com.mochyy.mochymusic.db.entities.Song
import com.mochyy.mochymusic.db.entities.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

internal fun requiredAudioPermission(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

internal fun hasAudioPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, requiredAudioPermission()) == PackageManager.PERMISSION_GRANTED

internal suspend fun loadDeviceAudioSongs(context: Context): List<Song> = withContext(Dispatchers.IO) {
    if (!hasAudioPermission(context)) return@withContext emptyList()

    val result = mutableListOf<Song>()
    val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    }
    val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.ALBUM,
        MediaStore.Audio.Media.ALBUM_ID,
        MediaStore.Audio.Media.DURATION,
        MediaStore.Audio.Media.DATE_MODIFIED,
    )
    val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
    val sortOrder = "${MediaStore.Audio.Media.DATE_MODIFIED} DESC"

    runCatching {
        context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val modifiedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)

            while (cursor.moveToNext()) {
                val mediaId = cursor.getLong(idCol)
                val title = cursor.getString(titleCol).orEmpty().ifBlank { "Unknown" }
                val artistName = cursor.getString(artistCol).orEmpty().takeUnless { it == "<unknown>" }.orEmpty()
                val albumName = cursor.getString(albumCol).orEmpty().takeUnless { it == "<unknown>" }.orEmpty()
                val albumId = cursor.getLong(albumIdCol)
                val durationMs = cursor.getLong(durationCol)
                val modifiedSec = cursor.getLong(modifiedCol)

                val contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, mediaId).toString()
                val albumArtUri = if (albumId > 0L) {
                    "content://media/external/audio/albumart/$albumId"
                } else null

                val modifiedDateTime = if (modifiedSec > 0L) {
                    LocalDateTime.ofInstant(Instant.ofEpochSecond(modifiedSec), ZoneId.systemDefault())
                } else {
                    LocalDateTime.now()
                }

                val songEntity = SongEntity(
                    id = "device_local_$mediaId",
                    title = title,
                    duration = (durationMs / 1000L).toInt().coerceAtLeast(0),
                    thumbnailUrl = albumArtUri,
                    albumName = albumName.ifBlank { null },
                    isLocal = true,
                    localUri = contentUri,
                    inLibrary = modifiedDateTime,
                )
                val artists = if (artistName.isNotBlank()) {
                    listOf(ArtistEntity(id = "device_artist_$artistName", name = artistName))
                } else {
                    emptyList()
                }
                result.add(Song(song = songEntity, unorderedArtists = artists))
            }
        }
    }
    result
}
