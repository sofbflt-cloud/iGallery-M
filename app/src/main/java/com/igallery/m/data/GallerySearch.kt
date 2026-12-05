package com.igallery.m.data

/** Pure search/filter helpers, kept independent from Android for unit testing. */
object GallerySearch {
    fun matches(
        photo: PhotoItem,
        query: String,
        dateFilter: DateFilter,
        nowSeconds: Long,
        albumIds: Set<Long>? = null,
        locationText: String? = null
    ): Boolean {
        val normalized = query.trim().lowercase()
        val textMatch = normalized.isBlank() ||
            photo.name.lowercase().contains(normalized) ||
            photo.mimeType.lowercase().contains(normalized) ||
            photo.bucketName.lowercase().contains(normalized)
        if (!textMatch) return false
        if (albumIds != null && photo.id !in albumIds) return false
        val timestamp = if (photo.dateTaken > 0L) photo.dateTaken / 1000L else photo.dateAdded
        val dateMatch = when (dateFilter) {
            DateFilter.ANY -> true
            DateFilter.LAST_7_DAYS -> timestamp >= nowSeconds - 7L * 86400L
            DateFilter.LAST_30_DAYS -> timestamp >= nowSeconds - 30L * 86400L
        }
        if (!dateMatch) return false
        // Location is supplied by the EXIF cache by the caller; do not pretend MediaStore's
        // folder name is a GPS location.
        return locationText.isNullOrBlank() || locationText.contains(normalized, ignoreCase = true)
    }

    fun sort(items: List<PhotoItem>, sort: SortChoice): List<PhotoItem> = when (sort) {
        SortChoice.NEWEST -> items.sortedByDescending { if (it.dateTaken > 0L) it.dateTaken else it.dateAdded * 1000L }
        SortChoice.OLDEST -> items.sortedBy { if (it.dateTaken > 0L) it.dateTaken else it.dateAdded * 1000L }
        SortChoice.NAME -> items.sortedBy { it.name.lowercase() }
        SortChoice.SIZE -> items.sortedByDescending { it.size }
    }
}
