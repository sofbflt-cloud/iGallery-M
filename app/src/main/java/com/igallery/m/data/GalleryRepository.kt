package com.igallery.m.data

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import com.igallery.m.security.VaultSecurity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class GalleryRepository(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("igallery_metadata", Context.MODE_PRIVATE)
    val vault = VaultSecurity(app)

    fun loadPhotos(): List<PhotoItem> {
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT
        )
        val result = ArrayList<PhotoItem>()
        app.contentResolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val addedIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val takenIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
            val sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val mimeIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            val bucketIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val widthIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val heightIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIndex)
                result += PhotoItem(
                    id = id,
                    uri = ContentUris.withAppendedId(collection, id),
                    name = cursor.getString(nameIndex) ?: "Image",
                    dateAdded = cursor.getLong(addedIndex),
                    dateTaken = cursor.getLong(takenIndex),
                    size = cursor.getLong(sizeIndex),
                    mimeType = cursor.getString(mimeIndex) ?: "image/*",
                    bucketName = cursor.getString(bucketIndex) ?: "",
                    width = cursor.getInt(widthIndex),
                    height = cursor.getInt(heightIndex)
                )
            }
        }
        return result
    }

    fun favorites(): Set<Long> = readIdSet("favorites")
    fun hidden(): Set<Long> = readIdSet("hidden")
    fun trash(): Set<Long> = readIdSet("trash")

    private fun readIdSet(key: String): Set<Long> = prefs.getStringSet(key, emptySet())
        .orEmpty().mapNotNull { it.toLongOrNull() }.toSet()

    fun writeIdSet(key: String, value: Set<Long>) {
        prefs.edit().putStringSet(key, value.map(Long::toString).toSet()).apply()
    }

    fun toggleId(key: String, id: Long): Set<Long> {
        val next = readIdSet(key).let { if (id in it) it - id else it + id }
        writeIdSet(key, next)
        return next
    }

    fun albums(): List<GalleryAlbum> {
        val raw = prefs.getString("albums_json", "[]") ?: "[]"
        return runCatching {
            val array = org.json.JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val ids = item.getJSONArray("photoIds")
                    add(GalleryAlbum(item.getString("id"), item.getString("name"),
                        buildList { for (j in 0 until ids.length()) add(ids.getLong(j)) }))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveAlbums(albums: List<GalleryAlbum>) {
        val array = org.json.JSONArray()
        albums.forEach { album ->
            val ids = org.json.JSONArray().also { json -> album.photoIds.forEach { photoId -> json.put(photoId) } }
            array.put(org.json.JSONObject().put("id", album.id).put("name", album.name).put("photoIds", ids))
        }
        prefs.edit().putString("albums_json", array.toString()).apply()
    }

    fun settings(): Map<String, String> = mapOf(
        "theme" to (prefs.getString("theme", ThemeChoice.SYSTEM.name) ?: ThemeChoice.SYSTEM.name),
        "language" to (prefs.getString("language", "ar") ?: "ar"),
        "columns" to prefs.getInt("columns", 3).toString(),
        "sort" to (prefs.getString("sort", SortChoice.NEWEST.name) ?: SortChoice.NEWEST.name),
        "vibration" to prefs.getBoolean("vibration", true).toString(),
        "slideshowSeconds" to prefs.getInt("slideshow_seconds", 3).toString()
    )

    fun setSetting(key: String, value: String) {
        val edit = prefs.edit()
        when (key) {
            "columns", "slideshowSeconds" -> edit.putInt(if (key == "columns") "columns" else "slideshow_seconds", value.toIntOrNull() ?: 3)
            "vibration" -> edit.putBoolean(key, value.toBoolean())
            else -> edit.putString(key, value)
        }
        edit.apply()
    }

    fun exif(uri: Uri): ExifDetails {
        val exifUri = if (Build.VERSION.SDK_INT >= 29 &&
            app.checkSelfPermission(Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            MediaStore.setRequireOriginal(uri)
        } else uri
        val input = runCatching { app.contentResolver.openInputStream(exifUri) }
            .getOrElse { app.contentResolver.openInputStream(uri) }
        input.use { stream ->
            if (stream == null) return ExifDetails(null, null, null, null, null, null, null, null, null, null, null)
            val exif = ExifInterface(stream)
            val latLong = FloatArray(2)
            val hasGps = exif.getLatLong(latLong)
            return ExifDetails(
                width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, -1).takeIf { it >= 0 },
                height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, -1).takeIf { it >= 0 },
                dateTime = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) ?: exif.getAttribute(ExifInterface.TAG_DATETIME),
                cameraMake = exif.getAttribute(ExifInterface.TAG_MAKE),
                cameraModel = exif.getAttribute(ExifInterface.TAG_MODEL),
                focalLength = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH),
                aperture = exif.getAttribute(ExifInterface.TAG_F_NUMBER),
                iso = exif.getAttribute(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY) ?: exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS),
                exposureTime = exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME),
                latitude = if (hasGps) latLong[0].toDouble() else null,
                longitude = if (hasGps) latLong[1].toDouble() else null
            )
        }
    }

    fun saveEditedImage(photo: PhotoItem, bitmap: android.graphics.Bitmap): Uri {
        val name = "iGallery_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/iGallery")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            put(MediaStore.Images.Media.DESCRIPTION, "Edited copy of ${photo.name} by iGallery")
        }
        val resolver = app.contentResolver
        val target = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create edited image")
        try {
            resolver.openOutputStream(target, "w")?.use { output ->
                if (!bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 94, output)) error("JPEG encoding failed")
            } ?: error("Could not open output stream")
            if (Build.VERSION.SDK_INT >= 29) {
                resolver.update(target, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
            }
            return target
        } catch (error: Throwable) {
            resolver.delete(target, null, null)
            throw error
        }
    }

    fun exportBackup(outputUri: Uri) {
        val vaultFiles = File(app.filesDir, "private_vault")
        fun preferencesToJson(source: android.content.SharedPreferences): org.json.JSONObject = org.json.JSONObject().apply {
            source.all.forEach { (key, value) ->
                when (value) {
                    is String -> put(key, value)
                    is Boolean -> put(key, value)
                    is Int -> put(key, value)
                    is Long -> put(key, value)
                    is Float -> put(key, value)
                    is Set<*> -> put(key, org.json.JSONArray(value.toList()))
                }
            }
        }
        val settingsJson = preferencesToJson(prefs)
        val vaultJson = preferencesToJson(app.getSharedPreferences("igallery_vault", Context.MODE_PRIVATE))
        val output = app.contentResolver.openOutputStream(outputUri) ?: error("Unable to write backup")
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("metadata.json")); zip.write(settingsJson.toString().toByteArray()); zip.closeEntry()
            zip.putNextEntry(ZipEntry("vault_metadata.json")); zip.write(vaultJson.toString().toByteArray()); zip.closeEntry()
            vaultFiles.listFiles()?.filter { it.isFile && it.extension == "vault" }?.forEach { file ->
                zip.putNextEntry(ZipEntry("vault/${file.name}")); file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
            }
        }
    }

    fun restoreBackup(inputUri: Uri) {
        val vaultFiles = File(app.filesDir, "private_vault").apply { mkdirs() }
        val incomingSettings = mutableMapOf<String, Any>()
        val incomingVaultSettings = mutableMapOf<String, Any>()
        val input = app.contentResolver.openInputStream(inputUri) ?: error("Unable to read backup")
        ZipInputStream(input).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val path = entry.name
                require(!path.startsWith("/") && !path.contains("..") && !path.contains('\\')) { "Invalid backup path" }
                when {
                    path == "metadata.json" || path == "vault_metadata.json" -> {
                        val jsonText = zip.readBytes().toString(Charsets.UTF_8)
                        val obj = org.json.JSONObject(jsonText)
                        val target = if (path == "metadata.json") incomingSettings else incomingVaultSettings
                        obj.keys().forEach { key ->
                            val value = obj.get(key)
                            target[key] = if (value is org.json.JSONArray) {
                                buildSet { for (i in 0 until value.length()) add(value.getString(i)) }
                            } else value
                        }
                    }
                    path.startsWith("vault/") && path.endsWith(".vault") -> {
                        val target = File(vaultFiles, path.substringAfterLast('/'))
                        target.outputStream().use { zip.copyTo(it) }
                    }
                }
                zip.closeEntry()
            }
        }
        val edit = prefs.edit()
        incomingSettings.forEach { (key, value) ->
            when (value) {
                is String -> edit.putString(key, value)
                is Boolean -> edit.putBoolean(key, value)
                is Int -> edit.putInt(key, value)
                is Long -> edit.putLong(key, value)
                is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        edit.apply()
        val vaultPrefs = app.getSharedPreferences("igallery_vault", Context.MODE_PRIVATE).edit()
        incomingVaultSettings.forEach { (key, value) ->
            when (value) {
                is String -> vaultPrefs.putString(key, value)
                is Boolean -> vaultPrefs.putBoolean(key, value)
                is Int -> vaultPrefs.putInt(key, value)
                is Long -> vaultPrefs.putLong(key, value)
                is Float -> vaultPrefs.putFloat(key, value)
                is Set<*> -> vaultPrefs.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        vaultPrefs.apply()
    }

    fun formatDate(seconds: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(seconds * 1000L))

    fun imageDeleteRequest(photos: List<PhotoItem>): android.content.IntentSender? {
        if (Build.VERSION.SDK_INT < 30 || photos.isEmpty()) return null
        return MediaStore.createDeleteRequest(app.contentResolver, photos.map { it.uri }).intentSender
    }
}
