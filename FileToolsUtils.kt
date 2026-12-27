package com.nelo.files.utils

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object FileToolsUtils {

    /**
     * Căutare full-text locală instantanee în fișiere text / cod.
     */
    fun searchFullText(root: File, query: String): List<File> {
        if (query.isBlank()) return emptyList()
        val textExtensions = setOf("txt", "md", "json", "xml", "kt", "java", "py", "html", "css", "js", "csv", "log")
        val results = mutableListOf<File>()
        root.walkTopDown().maxDepth(4).forEach { file ->
            if (file.isFile) {
                if (file.name.contains(query, ignoreCase = true)) {
                    results.add(file)
                } else if (file.extension.lowercase() in textExtensions && file.length() < 2_000_000) {
                    val content = runCatching { file.readText() }.getOrNull()
                    if (content != null && content.contains(query, ignoreCase = true)) {
                        results.add(file)
                    }
                }
            }
        }
        return results
    }

    /**
     * Redenumire în masă (Batch Rename).
     */
    fun batchRename(files: List<File>, prefix: String, replaceFrom: String, replaceTo: String, addNumber: Boolean): Int {
        var count = 0
        files.forEachIndexed { index, file ->
            val base = file.nameWithoutExtension
                .let { if (replaceFrom.isNotEmpty()) it.replace(replaceFrom, replaceTo) else it }
            val ext = if (file.extension.isNotEmpty()) ".${file.extension}" else ""
            val suffix = if (addNumber) "_${index + 1}" else ""
            val newName = "${prefix}${base}${suffix}${ext}"
            val target = File(file.parentFile, newName)
            if (file.renameTo(target)) count++
        }
        return count
    }

    /**
     * Sistem local de etichete (Tagging) salvat într-un fișier .json ascuns.
     */
    fun saveTags(context: Context, tagsMap: Map<String, List<String>>) {
        val json = JSONObject()
        tagsMap.forEach { (path, tags) ->
            json.put(path, JSONArray(tags))
        }
        File(context.filesDir, ".nelo_tags.json").writeText(json.toString())
    }

    fun loadTags(context: Context): MutableMap<String, List<String>> {
        val file = File(context.filesDir, ".nelo_tags.json")
        if (!file.exists()) return mutableMapOf()
        val result = mutableMapOf<String, List<String>>()
        runCatching {
            val json = JSONObject(file.readText())
            json.keys().forEach { key ->
                val arr = json.getJSONArray(key)
                result[key] = List(arr.length()) { arr.getString(it) }
            }
        }
        return result
    }

    /**
     * Sortare inteligentă a folderului Downloads în subfoldere pe categorii.
     */
    fun smartSortDownloads(downloadsDir: File): Int {
        if (!downloadsDir.exists()) return 0
        val categories = mapOf(
            "Imagini" to setOf("jpg", "jpeg", "png", "webp", "gif", "heic"),
            "Documente" to setOf("pdf", "doc", "docx", "txt", "xlsx", "pptx"),
            "Arhive" to setOf("zip", "7z", "rar", "tar", "gz"),
            "Muzică" to setOf("mp3", "wav", "flac", "m4a", "ogg"),
            "Video" to setOf("mp4", "mkv", "avi", "mov"),
            "APK-uri" to setOf("apk")
        )
        var moved = 0
        downloadsDir.listFiles()?.forEach { file ->
            if (file.isFile) {
                val ext = file.extension.lowercase()
                val category = categories.entries.firstOrNull { ext in it.value }?.key ?: return@forEach
                val targetDir = File(downloadsDir, category).apply { mkdirs() }
                val dest = File(targetDir, file.name)
                if (file.renameTo(dest)) moved++
            }
        }
        return moved
    }

    /**
     * Compresie ZIP offline.
     */
    fun zipFiles(files: List<File>, outputZip: File) {
        ZipOutputStream(FileOutputStream(outputZip)).use { zos ->
            files.forEach { file ->
                if (file.isFile) {
                    zos.putNextEntry(ZipEntry(file.name))
                    file.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }
    }

    /**
     * Dezarhivare ZIP offline.
     */
    fun unzipFile(zipFile: File, targetDir: File) {
        targetDir.mkdirs()
        ZipInputStream(zipFile.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(targetDir, entry.name)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { zis.copyTo(it) }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }

    /**
     * Curățare Cache & Thumbnails.
     */
    fun clearCache(context: Context): Long {
        val sizeBefore = context.cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        context.cacheDir.deleteRecursively()
        context.cacheDir.mkdirs()
        return sizeBefore
    }
}
