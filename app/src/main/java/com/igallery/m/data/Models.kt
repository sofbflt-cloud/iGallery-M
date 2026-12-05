package com.igallery.m.data

import android.net.Uri

/** A read-only reference to an item owned by Android MediaStore. */
data class PhotoItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val dateAdded: Long,
    val dateTaken: Long,
    val size: Long,
    val mimeType: String,
    val bucketName: String,
    val width: Int,
    val height: Int
)

data class GalleryAlbum(val id: String, val name: String, val photoIds: List<Long>)

data class VaultEntry(val fileName: String, val displayName: String, val importedAt: Long)

data class ExifDetails(
    val width: Int?,
    val height: Int?,
    val dateTime: String?,
    val cameraMake: String?,
    val cameraModel: String?,
    val focalLength: String?,
    val aperture: String?,
    val iso: String?,
    val exposureTime: String?,
    val latitude: Double?,
    val longitude: Double?
)

data class EditSettings(
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val rotation: Float = 0f,
    val cropSquare: Boolean = false,
    val overlayText: String = ""
)

enum class GallerySection { PHOTOS, FAVORITES, ALBUMS, HIDDEN, TRASH, VAULT, SETTINGS, ABOUT }
enum class ThemeChoice { SYSTEM, LIGHT, DARK }
enum class SortChoice { NEWEST, OLDEST, NAME, SIZE }
enum class DateFilter { ANY, LAST_7_DAYS, LAST_30_DAYS }
