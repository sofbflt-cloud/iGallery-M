package com.igallery.m.data

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GallerySearchTest {
    private val now = 2_000_000_000L
    private fun photo(id: Long, name: String, mime: String = "image/jpeg", date: Long, size: Long = 100L, bucket: String = "Camera") =
        PhotoItem(id, Uri.parse("content://media/external/images/media/$id"), name, date, 0L, size, mime, bucket, 1200, 900)

    @Test fun matchesNameMimeAndFolderWithoutCaseSensitivity() {
        val p = photo(1, "Vacation_2026.JPG", date = now - 10)
        assertTrue(GallerySearch.matches(p, "vacation", DateFilter.ANY, now))
        assertTrue(GallerySearch.matches(p, "IMAGE/JPEG", DateFilter.ANY, now))
        assertTrue(GallerySearch.matches(p, "camera", DateFilter.ANY, now))
        assertFalse(GallerySearch.matches(p, "screenshot", DateFilter.ANY, now))
    }

    @Test fun dateFiltersUseAddedTimestampWhenDateTakenIsMissing() {
        val fresh = photo(1, "new.jpg", date = now - 2 * 86400)
        val old = photo(2, "old.jpg", date = now - 20 * 86400)
        assertTrue(GallerySearch.matches(fresh, "", DateFilter.LAST_7_DAYS, now))
        assertFalse(GallerySearch.matches(old, "", DateFilter.LAST_7_DAYS, now))
        assertTrue(GallerySearch.matches(old, "", DateFilter.LAST_30_DAYS, now))
    }

    @Test fun albumFilterOnlyIncludesMemberIds() {
        val p = photo(4, "album.jpg", date = now)
        assertTrue(GallerySearch.matches(p, "", DateFilter.ANY, now, setOf(4L)))
        assertFalse(GallerySearch.matches(p, "", DateFilter.ANY, now, setOf(5L)))
    }

    @Test fun sortingIsDeterministic() {
        val first = photo(1, "z.jpg", date = now - 30, size = 300)
        val second = photo(2, "a.jpg", date = now - 10, size = 100)
        val items = listOf(first, second)
        assertEquals(listOf(2L, 1L), GallerySearch.sort(items, SortChoice.NEWEST).map { it.id })
        assertEquals(listOf(2L, 1L), GallerySearch.sort(items, SortChoice.NAME).map { it.id })
        assertEquals(listOf(1L, 2L), GallerySearch.sort(items, SortChoice.SIZE).map { it.id })
    }
}
