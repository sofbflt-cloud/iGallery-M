package com.igallery.m.data

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.igallery.m.editor.DrawStroke
import com.igallery.m.editor.ImageEditor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

 data class GalleryUiState(
    val photos: List<PhotoItem> = emptyList(),
    val favorites: Set<Long> = emptySet(),
    val hidden: Set<Long> = emptySet(),
    val trash: Set<Long> = emptySet(),
    val albums: List<GalleryAlbum> = emptyList(),
    val section: GallerySection = GallerySection.PHOTOS,
    val query: String = "",
    val dateFilter: DateFilter = DateFilter.ANY,
    val sort: SortChoice = SortChoice.NEWEST,
    val columns: Int = 3,
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val language: String = "ar",
    val vibration: Boolean = true,
    val slideshowSeconds: Int = 3,
    val activeAlbumId: String? = null,
    val selectedIds: Set<Long> = emptySet(),
    val selectionMode: Boolean = false,
    val isLoading: Boolean = false,
    val permissionGranted: Boolean = false,
    val vaultUnlocked: Boolean = false,
    val vaultEntries: List<VaultEntry> = emptyList(),
    val notice: String? = null,
    val gpsSearch: Boolean = false,
    val gpsMatches: Set<Long> = emptySet()
)

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GalleryRepository(application)
    var state = androidx.compose.runtime.mutableStateOf(initialState())
        private set
    private var gpsSearchJob: kotlinx.coroutines.Job? = null

    private fun initialState(): GalleryUiState {
        val settings = repository.settings()
        return GalleryUiState(
            favorites = repository.favorites(),
            hidden = repository.hidden(),
            trash = repository.trash(),
            albums = repository.albums(),
            theme = runCatching { ThemeChoice.valueOf(settings["theme"]!!) }.getOrDefault(ThemeChoice.SYSTEM),
            language = settings["language"] ?: "ar",
            columns = settings["columns"]?.toIntOrNull()?.coerceIn(2, 4) ?: 3,
            sort = runCatching { SortChoice.valueOf(settings["sort"]!!) }.getOrDefault(SortChoice.NEWEST),
            vibration = settings["vibration"]?.toBoolean() ?: true,
            slideshowSeconds = settings["slideshowSeconds"]?.toIntOrNull()?.coerceIn(2, 15) ?: 3
        )
    }

    fun loadPhotos(permissionGranted: Boolean) {
        if (!permissionGranted) {
            state.value = state.value.copy(permissionGranted = false, photos = emptyList())
            return
        }
        viewModelScope.launch {
            state.value = state.value.copy(isLoading = true, permissionGranted = true)
            runCatching { withContext(Dispatchers.IO) { repository.loadPhotos() } }
                .onSuccess { state.value = state.value.copy(photos = it, isLoading = false); if (state.value.gpsSearch) refreshGpsMatches(state.value.query) }
                .onFailure { state.value = state.value.copy(isLoading = false, notice = "تعذر قراءة الصور: ${it.message ?: "خطأ غير معروف"}") }
        }
    }

    fun refreshLocalState() {
        val settings = repository.settings()
        state.value = state.value.copy(
            favorites = repository.favorites(), hidden = repository.hidden(), trash = repository.trash(),
            albums = repository.albums(),
            theme = runCatching { ThemeChoice.valueOf(settings["theme"] ?: ThemeChoice.SYSTEM.name) }.getOrDefault(ThemeChoice.SYSTEM),
            language = settings["language"] ?: "ar",
            columns = settings["columns"]?.toIntOrNull()?.coerceIn(2, 4) ?: 3,
            sort = runCatching { SortChoice.valueOf(settings["sort"] ?: SortChoice.NEWEST.name) }.getOrDefault(SortChoice.NEWEST),
            vibration = settings["vibration"]?.toBoolean() ?: true,
            slideshowSeconds = settings["slideshowSeconds"]?.toIntOrNull()?.coerceIn(2, 15) ?: 3,
            vaultEntries = if (state.value.vaultUnlocked) repository.vault.entries() else emptyList()
        )
    }

    fun setSection(value: GallerySection) { state.value = state.value.copy(section = value, activeAlbumId = null, selectedIds = emptySet(), selectionMode = false) }
    fun setQuery(value: String) {
        state.value = state.value.copy(query = value)
        if (state.value.gpsSearch) refreshGpsMatches(value)
    }
    fun setGpsSearch(enabled: Boolean) {
        state.value = state.value.copy(gpsSearch = enabled, gpsMatches = if (enabled && state.value.query.isBlank()) state.value.photos.map { it.id }.toSet() else emptySet())
        if (enabled) refreshGpsMatches(state.value.query)
    }
    private fun refreshGpsMatches(query: String) {
        gpsSearchJob?.cancel()
        gpsSearchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(350)
            if (query.isBlank()) {
                state.value = state.value.copy(gpsMatches = state.value.photos.map { it.id }.toSet())
                return@launch
            }
            val photos = state.value.photos
            val matches = withContext(Dispatchers.IO) {
                photos.mapNotNull { photo ->
                    runCatching { repository.exif(photo.uri) }.getOrNull()?.let { exif ->
                        val gps = if (exif.latitude != null && exif.longitude != null) "${exif.latitude}, ${exif.longitude}" else null
                        if (gps?.contains(query.trim(), ignoreCase = true) == true) photo.id else null
                    }
                }.toSet()
            }
            state.value = state.value.copy(gpsMatches = matches)
        }
    }
    fun setDateFilter(value: DateFilter) { state.value = state.value.copy(dateFilter = value) }
    fun setSort(value: SortChoice) { state.value = state.value.copy(sort = value); repository.setSetting("sort", value.name) }
    fun setColumns(value: Int) { val n = value.coerceIn(2, 4); state.value = state.value.copy(columns = n); repository.setSetting("columns", n.toString()) }
    fun setTheme(value: ThemeChoice) { state.value = state.value.copy(theme = value); repository.setSetting("theme", value.name) }
    fun setLanguage(value: String) { state.value = state.value.copy(language = value); repository.setSetting("language", value) }
    fun setVibration(value: Boolean) { state.value = state.value.copy(vibration = value); repository.setSetting("vibration", value.toString()) }
    fun setSlideshowSeconds(value: Int) { val n = value.coerceIn(2, 15); state.value = state.value.copy(slideshowSeconds = n); repository.setSetting("slideshowSeconds", n.toString()) }

    fun toggleSelectionMode() = state.value.let { state.value = it.copy(selectionMode = !it.selectionMode, selectedIds = emptySet()) }
    fun toggleSelected(id: Long) {
        val current = state.value.selectedIds
        state.value = state.value.copy(selectedIds = if (id in current) current - id else current + id)
    }
    fun selectAll(ids: List<Long>) { state.value = state.value.copy(selectedIds = ids.toSet(), selectionMode = true) }
    fun clearSelection() { state.value = state.value.copy(selectedIds = emptySet(), selectionMode = false) }

    fun toggleFavorite(id: Long) { state.value = state.value.copy(favorites = repository.toggleId("favorites", id)) }
    fun addToFavorites(ids: Set<Long>) { val next = state.value.favorites + ids; repository.writeIdSet("favorites", next); state.value = state.value.copy(favorites = next) }
    fun hide(ids: Set<Long>) { val next = state.value.hidden + ids; repository.writeIdSet("hidden", next); state.value = state.value.copy(hidden = next); clearSelection() }
    fun unhide(id: Long) { val next = state.value.hidden - id; repository.writeIdSet("hidden", next); state.value = state.value.copy(hidden = next) }
    fun moveToTrash(ids: Set<Long>) { val next = state.value.trash + ids; repository.writeIdSet("trash", next); state.value = state.value.copy(trash = next); clearSelection() }
    fun restoreFromTrash(id: Long) { val next = state.value.trash - id; repository.writeIdSet("trash", next); state.value = state.value.copy(trash = next) }
    fun clearTrashMetadata(ids: Set<Long>) { val next = state.value.trash - ids; repository.writeIdSet("trash", next); state.value = state.value.copy(trash = next) }

    fun createAlbum(name: String) {
        val clean = name.trim()
        if (clean.isBlank()) return
        if (state.value.albums.any { it.name.equals(clean, ignoreCase = true) }) { notice("يوجد ألبوم بهذا الاسم بالفعل"); return }
        val next = state.value.albums + GalleryAlbum(UUID.randomUUID().toString(), clean, emptyList())
        repository.saveAlbums(next); state.value = state.value.copy(albums = next)
    }
    fun renameAlbum(id: String, name: String) {
        val clean = name.trim(); if (clean.isBlank()) return
        val next = state.value.albums.map { if (it.id == id) it.copy(name = clean) else it }
        repository.saveAlbums(next); state.value = state.value.copy(albums = next)
    }
    fun deleteAlbum(id: String) {
        val next = state.value.albums.filterNot { it.id == id }
        repository.saveAlbums(next); state.value = state.value.copy(albums = next, activeAlbumId = null)
    }
    fun addSelectedToAlbum(id: String) {
        val next = state.value.albums.map { if (it.id == id) it.copy(photoIds = (it.photoIds + state.value.selectedIds).distinct()) else it }
        repository.saveAlbums(next); state.value = state.value.copy(albums = next); clearSelection()
    }
    fun moveSelectedToAlbum(id: String) {
        val selected = state.value.selectedIds
        val next = state.value.albums.map { album ->
            when {
                album.id == id -> album.copy(photoIds = (album.photoIds + selected).distinct())
                else -> album.copy(photoIds = album.photoIds.filterNot { it in selected })
            }
        }
        repository.saveAlbums(next); state.value = state.value.copy(albums = next); clearSelection()
    }
    fun removeSelectedFromCurrentAlbum() {
        val albumId = state.value.activeAlbumId ?: return
        val selected = state.value.selectedIds
        val next = state.value.albums.map { album -> if (album.id == albumId) album.copy(photoIds = album.photoIds.filterNot { it in selected }) else album }
        repository.saveAlbums(next); state.value = state.value.copy(albums = next); clearSelection()
    }
    fun reorderSelectedInAlbum(delta: Int) {
        val albumId = state.value.activeAlbumId ?: return
        val selectedId = state.value.selectedIds.firstOrNull() ?: return
        val next = state.value.albums.map { album ->
            if (album.id != albumId) album else {
                val list = album.photoIds.toMutableList()
                val from = list.indexOf(selectedId)
                val to = (from + delta).coerceIn(0, (list.size - 1).coerceAtLeast(0))
                if (from >= 0 && from != to) { val value = list.removeAt(from); list.add(to, value) }
                album.copy(photoIds = list)
            }
        }
        repository.saveAlbums(next); state.value = state.value.copy(albums = next)
    }
    fun removeFromAlbum(albumId: String, photoId: Long) {
        val next = state.value.albums.map { if (it.id == albumId) it.copy(photoIds = it.photoIds - photoId) else it }
        repository.saveAlbums(next); state.value = state.value.copy(albums = next)
    }
    fun openAlbum(id: String) { state.value = state.value.copy(section = GallerySection.PHOTOS, activeAlbumId = id, selectionMode = false, selectedIds = emptySet()) }

    fun exif(photo: PhotoItem, callback: (ExifDetails?) -> Unit) {
        viewModelScope.launch { callback(runCatching { withContext(Dispatchers.IO) { repository.exif(photo.uri) } }.getOrNull()) }
    }

    fun saveEdit(photo: PhotoItem, settings: EditSettings, strokes: List<DrawStroke>, callback: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val bitmap = ImageEditor.render(getApplication(), photo, settings, strokes)
                    try { repository.saveEditedImage(photo, bitmap) } finally { bitmap.recycle() }
                }
            }
            result.onSuccess { loadPhotos(state.value.permissionGranted); callback(true, "تم حفظ نسخة معدّلة في مجلد Pictures/iGallery") }
                .onFailure { callback(false, "فشل حفظ الصورة: ${it.message}") }
        }
    }

    fun applyEditToSelection(settings: EditSettings, callback: (Int, Int) -> Unit) {
        val selected = state.value.photos.filter { it.id in state.value.selectedIds }
        if (selected.isEmpty()) { callback(0, 0); return }
        viewModelScope.launch(Dispatchers.IO) {
            var succeeded = 0
            selected.forEach { photo ->
                runCatching {
                    val bitmap = ImageEditor.render(getApplication(), photo, settings)
                    try { repository.saveEditedImage(photo, bitmap) } finally { bitmap.recycle() }
                }.onSuccess { succeeded++ }
            }
            withContext(Dispatchers.Main) {
                clearSelection(); loadPhotos(state.value.permissionGranted); callback(succeeded, selected.size)
            }
        }
    }

    fun setPin(pin: CharArray, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { repository.vault.setPin(pin); repository.vault.entries() }
            withContext(Dispatchers.Main) {
                result.onSuccess { state.value = state.value.copy(vaultUnlocked = true, vaultEntries = it); callback(true, null) }
                    .onFailure { callback(false, it.message) }
            }
        }
    }
    fun unlockPin(pin: CharArray, callback: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val valid = runCatching { repository.vault.verifyPin(pin) }.getOrDefault(false)
            withContext(Dispatchers.Main) {
                state.value = state.value.copy(vaultUnlocked = valid, vaultEntries = if (valid) repository.vault.entries() else emptyList())
                callback(valid)
            }
        }
    }
    fun unlockBiometric() {
        state.value = state.value.copy(vaultUnlocked = true, vaultEntries = repository.vault.entries())
    }
    fun lockVault() { state.value = state.value.copy(vaultUnlocked = false, vaultEntries = emptyList()) }
    fun importToVault(uri: Uri, displayName: String, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { repository.vault.import(uri, displayName); repository.vault.entries() }
            withContext(Dispatchers.Main) {
                result.onSuccess { state.value = state.value.copy(vaultEntries = it); callback(true, null) }
                    .onFailure { callback(false, it.message) }
            }
        }
    }
    fun exportVaultItem(fileName: String, uri: Uri, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { repository.vault.export(fileName, uri) }
            withContext(Dispatchers.Main) { callback(result.isSuccess, result.exceptionOrNull()?.message) }
        }
    }
    fun deleteVaultItem(fileName: String) {
        viewModelScope.launch(Dispatchers.IO) { runCatching { repository.vault.delete(fileName) }; withContext(Dispatchers.Main) { refreshLocalState() } }
    }
    fun hasVaultPin(): Boolean = repository.vault.hasPin()
    fun exportBackup(uri: Uri, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { repository.exportBackup(uri) }
            withContext(Dispatchers.Main) { callback(result.isSuccess, result.exceptionOrNull()?.message) }
        }
    }
    fun restoreBackup(uri: Uri, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching { repository.restoreBackup(uri) }
            withContext(Dispatchers.Main) {
                refreshLocalState(); callback(result.isSuccess, result.exceptionOrNull()?.message)
            }
        }
    }

    fun notice(message: String) { state.value = state.value.copy(notice = message) }
    fun dismissNotice() { state.value = state.value.copy(notice = null) }
    fun repository() = repository
}
