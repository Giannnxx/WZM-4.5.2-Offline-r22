package com.aistudio.wzmoffline.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.StatFs
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

class PackManager(private val context: Context) {

    val packDir: File
        get() = File(context.getExternalFilesDir(null) ?: context.filesDir, "wzm_datapack")

    val displayTargetPath: String
        get() = "Android/data/${context.packageName}/files/wzm_datapack/"

    suspend fun availableFreeBytes(): Long = withContext(Dispatchers.IO) {
        runCatching {
            val base = context.getExternalFilesDir(null) ?: context.filesDir
            StatFs(base.absolutePath).availableBytes
        }.getOrDefault(0L)
    }

    suspend fun scanLocalPack(): Pair<Long, Int> = withContext(Dispatchers.IO) {
        val dir = packDir
        if (!dir.exists()) return@withContext 0L to 0
        var total = 0L
        var count = 0
        dir.walkTopDown().filter { it.isFile }.forEach {
            total += it.length()
            count++
        }
        total to count
    }

    suspend fun importZip(uri: Uri, onProgress: (Int) -> Unit): Result<Pair<Long, Int>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetDir = packDir.apply { mkdirs() }
                val canonicalBase = targetDir.canonicalPath + File.separator
                var files = 0
                var bytes = 0L
                val buf = ByteArray(16 * 1024)
                context.contentResolver.openInputStream(uri)?.use { raw ->
                    ZipInputStream(raw).use { zis ->
                        while (true) {
                            val entry = zis.nextEntry ?: break
                            val outFile = File(targetDir, entry.name)
                            if (!outFile.canonicalPath.startsWith(canonicalBase)) {
                                error("Unsafe zip entry rejected: ${entry.name}")
                            }
                            if (entry.isDirectory) {
                                outFile.mkdirs()
                            } else {
                                outFile.parentFile?.mkdirs()
                                FileOutputStream(outFile).use { fos ->
                                    while (true) {
                                        val read = zis.read(buf)
                                        if (read <= 0) break
                                        fos.write(buf, 0, read)
                                        bytes += read
                                    }
                                }
                                files++
                                if (files % 5 == 0) onProgress(files)
                            }
                            zis.closeEntry()
                        }
                    }
                } ?: error("Could not open selected archive.")
                bytes to files
            }
        }

    suspend fun encodeImageBase64(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return@runCatching null
            val maxEdge = 1080
            val scale = minOf(1f, maxEdge.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
            val bmp = if (scale < 1f) {
                Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
            } else raw
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 78, out)
            "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun shareLogs(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "WZM Offline Diagnostics")
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Export logs").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun openUrl(url: String) {
        if (!url.startsWith("https://") && !url.startsWith("http://")) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
