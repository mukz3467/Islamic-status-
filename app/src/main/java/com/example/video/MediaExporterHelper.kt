package com.example.video

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

enum class ShareTarget(val label: String, val packageName: String?) {
    SYSTEM("More Apps", null),
    TIKTOK("TikTok", "com.zhiliaoapp.musically"),
    INSTAGRAM("Instagram", "com.instagram.android"),
    FACEBOOK("Facebook", "com.facebook.katana"),
    YOUTUBE("YouTube", "com.google.android.youtube")
}

object MediaExporterHelper {

    /**
     * Saves an exported MP4 file to the device Gallery under Movies/NoorVideo using
     * MediaStore (zero broad permissions required on Android 10+).
     */
    suspend fun saveToGallery(context: Context, filePath: String, title: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val srcFile = File(filePath)
                if (!srcFile.exists()) error("Exported video file not found.")

                val safeFileName = title
                    .replace(Regex("[^A-Za-z0-9_\\- ]"), "")
                    .trim()
                    .replace(" ", "_")
                    .take(36)
                    .ifBlank { "NoorVideo" } + "_${System.currentTimeMillis()}.mp4"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, safeFileName)
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/NoorVideo")
                        put(MediaStore.Video.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Could not create gallery entry.")
                    resolver.openOutputStream(uri)?.use { out ->
                        srcFile.inputStream().use { input -> input.copyTo(out, 64 * 1024) }
                    } ?: error("Could not write video to gallery.")
                    values.clear()
                    values.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    uri
                } else {
                    @Suppress("DEPRECATION")
                    val moviesDir = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                        "NoorVideo"
                    ).apply { mkdirs() }
                    val destFile = File(moviesDir, safeFileName)
                    srcFile.copyTo(destFile, overwrite = true)
                    MediaScannerConnection.scanFile(
                        context,
                        arrayOf(destFile.absolutePath),
                        arrayOf("video/mp4"),
                        null
                    )
                    Uri.fromFile(destFile)
                }
            }
        }

    fun shareVideo(
        context: Context,
        filePath: String,
        caption: String,
        target: ShareTarget = ShareTarget.SYSTEM
    ): Result<Unit> = runCatching {
        val file = File(filePath)
        if (!file.exists()) error("Video file no longer exists.")

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (target.packageName != null) {
                `package` = target.packageName
            }
        }

        val resolved = target.packageName == null ||
            shareIntent.resolveActivity(context.packageManager) != null

        val finalIntent = if (resolved && target.packageName != null) {
            shareIntent
        } else {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Intent.createChooser(fallback, "Share Islamic Video")
        }
        finalIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(finalIntent)
    }

    fun formatFileSize(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format("%.1f MB", mb)
        } else {
            "${(bytes / 1024L).coerceAtLeast(1)} KB"
        }
    }
}
