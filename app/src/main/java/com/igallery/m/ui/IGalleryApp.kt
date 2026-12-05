package com.igallery.m.ui

import android.app.Activity
import android.Manifest
import android.content.Intent
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.igallery.m.DEVELOPER_CHANNEL_URL
import com.igallery.m.DEVELOPER_HANDLE
import com.igallery.m.MainActivity
import com.igallery.m.PRIVACY_POLICY_URL
import com.igallery.m.data.*
import com.igallery.m.editor.DrawPoint
import com.igallery.m.editor.DrawStroke
import com.igallery.m.editor.ImageEditor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val Accent = Color(0xFF5594FF)

private val translations = mapOf(
    "en" to mapOf(
        "tagline" to "Your photos, your way", "photos" to "Photos", "favorites" to "Favorites", "albums" to "Albums",
        "vault" to "Vault", "more" to "More", "hidden" to "Hidden", "trash" to "Recently deleted", "settings" to "Settings",
        "about" to "About iGallery", "search" to "Search by name, folder or type", "permission" to "Allow access to your photos",
        "allow" to "Grant access", "empty" to "Nothing here yet", "selected" to "selected", "favorite" to "Favorite",
        "hide" to "Hide", "trash_action" to "Move to trash", "restore" to "Restore", "edit" to "Edit",
        "create_album" to "New album", "album_name" to "Album name", "create" to "Create", "cancel" to "Cancel",
        "theme" to "Appearance", "system" to "System", "light" to "Light", "dark" to "Dark", "columns" to "Grid columns",
        "sort" to "Sort order", "newest" to "Newest", "oldest" to "Oldest", "name" to "Name", "size" to "Size",
        "language" to "Language", "vibration" to "Haptic feedback", "privacy" to "Privacy policy", "share" to "Share with friends",
        "developer" to "Developer", "channel" to "Developer channel", "info" to "Information", "slideshow" to "Slideshow",
        "wallpaper" to "Set wallpaper", "rotate" to "Rotate", "crop" to "Square crop", "brightness" to "Brightness",
        "contrast" to "Contrast", "saturation" to "Saturation", "text" to "Text overlay", "draw" to "Draw",
        "save_copy" to "Save edited copy", "before_after" to "Original / Preview", "import_vault" to "Import securely",
        "export" to "Export", "delete" to "Delete", "pin" to "PIN", "set_pin" to "Set vault PIN", "unlock" to "Unlock",
        "biometric" to "Use fingerprint / device unlock", "backup" to "Create local backup", "restore_backup" to "Restore backup",
        "add_to_album" to "Add to album", "done" to "Done", "date_any" to "Any date", "last7" to "Last 7 days",
        "last30" to "Last 30 days", "location_search" to "Location search uses embedded EXIF GPS only",
        "settings_title" to "Settings", "appearance" to "Appearance", "grid_layout" to "Grid layout", "sort_title" to "Sort photos",
        "haptics" to "Haptic feedback", "slide_duration" to "Slideshow duration", "hidden_items" to "Hidden items", "trash_items" to "Trash",
        "backup_local" to "Back up app data and encrypted vault", "restore_local" to "Restore local backup", "about_app" to "About this app",
        "vault_title" to "Private vault", "vault_description" to "Files are encrypted with AES-GCM and a key stored in Android Keystore",
        "no_pin" to "No vault PIN has been set.", "create_pin" to "Create PIN", "import_encrypted" to "Import encrypted",
        "vault_empty" to "The vault is empty", "encrypted_file" to "Encrypted file", "close" to "Close", "rename" to "Rename",
        "create_new" to "Create new", "add" to "Add", "move" to "Move", "remove_album" to "Remove from album",
        "move_up" to "Move up", "move_down" to "Move down", "delete_permanently" to "Delete permanently with Android approval",
        "delete_question" to "Permanently delete from device?", "delete_explain" to "Android will ask you to approve deletion of the original media files. This is different from the iGallery trash.",
        "continue_delete" to "Continue to delete", "restore_photo" to "Restore photo", "editor_title" to "Photo editor",
        "original_preview" to "Original / preview", "draw_hint" to "Draw with your finger", "erase_drawing" to "Clear drawing",
        "square_crop" to "Square crop", "rotate_90" to "Rotate 90°", "add_text" to "Add text to image", "save_edited" to "Save edited copy",
        "cancel_action" to "Cancel", "saved" to "Saved", "share_action" to "Share", "photo_info" to "Photo information",
        "back" to "Back", "albums_mine" to "My albums", "create_album_title" to "Create album", "rename_album_title" to "Rename album",
        "add_selected_album" to "Add selected photos to an album", "create_album_first" to "Create an album first", "add" to "Add", "move" to "Move",
        "close" to "Close", "delete_question" to "Permanently delete from device?", "delete_explain" to "Android will ask you to approve deletion of the original files. This cannot be undone.",
        "pin_title" to "Create vault PIN", "pin_save" to "Save PIN", "pin_created" to "PIN created; vault unlocked", "pin_failed" to "Could not create PIN", "pin_wrong" to "Incorrect PIN",
        "gps_permission_denied" to "Permission to read embedded EXIF location was denied", "gps_search_on" to "Search embedded EXIF GPS coordinates", "gps_search_off" to "Stop EXIF GPS search",
        "delete_start_failed" to "Could not open Android delete confirmation", "batch_saved" to "Edited copies saved", "local_privacy_note" to "Photos and metadata stay on this device. The app does not request Internet access or include ads or analytics SDKs.",
        "vault_imported" to "Encrypted file imported", "vault_import_failed" to "Import failed",
        "vault_exported" to "File decrypted to the selected destination", "vault_export_failed" to "Export failed", "backup_created" to "Local backup created", "backup_failed" to "Backup failed",
        "restore_complete" to "Backup restored", "restore_failed" to "Restore failed", "deleted_approved" to "Files deleted with Android approval", "delete_not_confirmed" to "System deletion was not approved",
        "gps_hint" to "Local search matches GPS coordinates embedded in EXIF; it does not resolve place names or use the Internet.",
        "hidden_section" to "Hidden", "trash_section" to "Recently deleted", "album_section" to "Album", "permanent_delete" to "Permanently delete with Android approval",
        "continue_delete" to "Continue", "delete_version_limit" to "On Android 10 use the system gallery or file manager for permanent deletion. Android 11 and later can request system approval.",
        "selected_count" to "selected", "columns_label" to "columns", "language_title" to "Language", "privacy" to "Privacy policy", "share" to "Share with friends",
        "create_pin" to "Create PIN", "biometric" to "Fingerprint / device unlock", "lock" to "Lock", "vault_empty" to "The vault is empty",
        "pin_instructions" to "Choose 4 to 12 digits. The PIN cannot be recovered if forgotten.", "pin_confirm" to "Confirm PIN", "pin_mismatch" to "PINs do not match",
        "name_label" to "Name", "size_label" to "Size", "type_label" to "Type", "dimensions_label" to "Dimensions", "folder_label" to "Folder",
        "date_label" to "Date", "camera_label" to "Camera", "focal_label" to "Focal length", "aperture_label" to "Aperture", "shutter_label" to "Shutter speed", "gps_label" to "GPS", "unavailable" to "Unavailable", "loading_exif" to "Reading EXIF…",
        "about_description" to "On-device photo and media manager.", "version_label" to "Version", "developer_label" to "Developer", "my_album_empty" to "Create an album, select photos and add them here", "photo_count" to "photos",
        "draw_label" to "Draw", "brightness_label" to "Brightness", "contrast_label" to "Contrast", "saturation_label" to "Saturation", "create_label" to "Create", "save_label" to "Save", "cancel_label" to "Cancel", "ok_label" to "OK"
    ),
    "fr" to mapOf(
        "tagline" to "Vos photos, à votre façon", "photos" to "Photos", "favorites" to "Favoris", "albums" to "Albums",
        "vault" to "Coffre", "more" to "Plus", "hidden" to "Masquées", "trash" to "Corbeille", "settings" to "Paramètres",
        "about" to "À propos", "search" to "Rechercher par nom, dossier ou type", "permission" to "Autorisez l'accès aux photos",
        "allow" to "Autoriser", "empty" to "Aucun élément", "selected" to "sélectionné(s)", "favorite" to "Favori",
        "hide" to "Masquer", "trash_action" to "Mettre à la corbeille", "restore" to "Restaurer", "edit" to "Modifier",
        "create_album" to "Nouvel album", "album_name" to "Nom de l'album", "create" to "Créer", "cancel" to "Annuler",
        "theme" to "Apparence", "system" to "Système", "light" to "Clair", "dark" to "Sombre", "columns" to "Colonnes",
        "sort" to "Trier", "newest" to "Plus récent", "oldest" to "Plus ancien", "name" to "Nom", "size" to "Taille",
        "language" to "Langue", "vibration" to "Retour haptique", "privacy" to "Confidentialité", "share" to "Partager",
        "developer" to "Développeur", "channel" to "Chaîne développeur", "info" to "Informations", "slideshow" to "Diaporama",
        "wallpaper" to "Fond d'écran", "rotate" to "Rotation", "crop" to "Recadrage carré", "brightness" to "Luminosité",
        "contrast" to "Contraste", "saturation" to "Saturation", "text" to "Texte", "draw" to "Dessin",
        "save_copy" to "Enregistrer une copie", "before_after" to "Original / Aperçu", "import_vault" to "Importer en sécurité",
        "export" to "Exporter", "delete" to "Supprimer", "pin" to "Code PIN", "set_pin" to "Définir le PIN",
        "unlock" to "Déverrouiller", "biometric" to "Empreinte / déverrouillage", "backup" to "Sauvegarde locale",
        "restore_backup" to "Restaurer", "add_to_album" to "Ajouter à un album", "done" to "Terminé",
        "date_any" to "Toutes dates", "last7" to "7 derniers jours", "last30" to "30 derniers jours",
        "location_search" to "La recherche de lieu utilise uniquement les coordonnées EXIF",
        "settings_title" to "Paramètres", "appearance" to "Apparence", "grid_layout" to "Grille", "sort_title" to "Trier les photos",
        "haptics" to "Retour haptique", "slide_duration" to "Durée du diaporama", "hidden_items" to "Éléments masqués", "trash_items" to "Corbeille",
        "backup_local" to "Sauvegarder les données et le coffre chiffré", "restore_local" to "Restaurer une sauvegarde locale", "about_app" to "À propos de l'application",
        "vault_title" to "Coffre privé", "vault_description" to "Fichiers chiffrés avec AES-GCM et une clé Android Keystore",
        "no_pin" to "Aucun code PIN défini.", "create_pin" to "Créer un PIN", "import_encrypted" to "Importer chiffré",
        "vault_empty" to "Le coffre est vide", "encrypted_file" to "Fichier chiffré", "close" to "Fermer", "rename" to "Renommer",
        "create_new" to "Créer", "add" to "Ajouter", "move" to "Déplacer", "remove_album" to "Retirer de l'album",
        "move_up" to "Monter", "move_down" to "Descendre", "delete_permanently" to "Supprimer définitivement avec Android",
        "delete_question" to "Supprimer définitivement de l'appareil ?", "delete_explain" to "Android demandera votre accord pour supprimer les fichiers originaux. La corbeille iGallery est différente.",
        "continue_delete" to "Continuer", "restore_photo" to "Restaurer la photo", "editor_title" to "Éditeur photo",
        "original_preview" to "Original / aperçu", "draw_hint" to "Dessinez avec le doigt", "erase_drawing" to "Effacer le dessin",
        "square_crop" to "Recadrage carré", "rotate_90" to "Rotation 90°", "add_text" to "Ajouter du texte", "save_edited" to "Enregistrer une copie",
        "cancel_action" to "Annuler", "saved" to "Enregistré", "share_action" to "Partager", "photo_info" to "Informations sur la photo",
        "back" to "Retour", "albums_mine" to "Mes albums", "create_album_title" to "Créer un album", "rename_album_title" to "Renommer l'album",
        "add_selected_album" to "Ajouter les éléments sélectionnés à un album", "create_album_first" to "Créez d'abord un album", "add" to "Ajouter", "move" to "Déplacer",
        "close" to "Fermer", "delete_question" to "Supprimer définitivement de l'appareil ?", "delete_explain" to "Android demandera votre accord pour supprimer les fichiers originaux. Cette action est irréversible.",
        "pin_title" to "Créer le code PIN du coffre", "pin_save" to "Enregistrer le PIN", "pin_created" to "PIN créé ; coffre déverrouillé", "pin_failed" to "Impossible de créer le PIN", "pin_wrong" to "PIN incorrect",
        "gps_permission_denied" to "Autorisation de lire la localisation EXIF refusée", "gps_search_on" to "Rechercher les coordonnées GPS EXIF", "gps_search_off" to "Arrêter la recherche GPS EXIF",
        "delete_start_failed" to "Impossible d’ouvrir la confirmation de suppression Android", "batch_saved" to "Copies modifiées enregistrées", "local_privacy_note" to "Les photos et métadonnées restent sur cet appareil. L’application ne demande pas l’accès à Internet et n’intègre ni publicité ni SDK d’analyse.",
        "vault_imported" to "Fichier chiffré importé", "vault_import_failed" to "Échec de l'importation",
        "vault_exported" to "Fichier déchiffré vers la destination choisie", "vault_export_failed" to "Échec de l'exportation", "backup_created" to "Sauvegarde locale créée", "backup_failed" to "Échec de la sauvegarde",
        "restore_complete" to "Sauvegarde restaurée", "restore_failed" to "Échec de la restauration", "deleted_approved" to "Fichiers supprimés avec l'accord d'Android", "delete_not_confirmed" to "Suppression système non autorisée",
        "gps_hint" to "La recherche locale utilise les coordonnées GPS intégrées dans EXIF ; elle ne traduit pas les coordonnées en noms de lieux et n'utilise pas Internet.",
        "hidden_section" to "Masquées", "trash_section" to "Récemment supprimées", "album_section" to "Album", "permanent_delete" to "Supprimer définitivement avec l'accord d'Android",
        "continue_delete" to "Continuer", "delete_version_limit" to "Sur Android 10, utilisez la galerie ou le gestionnaire de fichiers du système. Android 11 et versions ultérieures permettent de demander l'accord du système.",
        "selected_count" to "sélectionné(s)", "columns_label" to "colonnes", "language_title" to "Langue", "privacy" to "Confidentialité", "share" to "Partager avec des amis",
        "create_pin" to "Créer un PIN", "biometric" to "Empreinte / déverrouillage", "lock" to "Verrouiller", "vault_empty" to "Le coffre est vide",
        "pin_instructions" to "Choisissez 4 à 12 chiffres. Le code ne peut pas être récupéré en cas d'oubli.", "pin_confirm" to "Confirmer le PIN", "pin_mismatch" to "Les PIN ne correspondent pas",
        "name_label" to "Nom", "size_label" to "Taille", "type_label" to "Type", "dimensions_label" to "Dimensions", "folder_label" to "Dossier",
        "date_label" to "Date", "camera_label" to "Appareil photo", "focal_label" to "Distance focale", "aperture_label" to "Ouverture", "shutter_label" to "Vitesse d'obturation", "gps_label" to "GPS", "unavailable" to "Indisponible", "loading_exif" to "Lecture EXIF…",
        "about_description" to "Gestionnaire local de photos et médias.", "version_label" to "Version", "developer_label" to "Développeur", "my_album_empty" to "Créez un album, sélectionnez des photos et ajoutez-les ici", "photo_count" to "photos",
        "draw_label" to "Dessiner", "brightness_label" to "Luminosité", "contrast_label" to "Contraste", "saturation_label" to "Saturation", "create_label" to "Créer", "save_label" to "Enregistrer", "cancel_label" to "Annuler", "ok_label" to "OK"
    )
)

private fun label(language: String, key: String, arabic: String): String =
    translations[language]?.get(key) ?: arabic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IGalleryApp(
    viewModel: GalleryViewModel,
    onSharePhoto: (Uri, String) -> Unit,
    onSetWallpaper: (Uri) -> Unit,
    onBiometricUnlock: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = viewModel.state.value
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) viewModel.lockVault()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val language = state.language
    val dark = when (state.theme) {
        ThemeChoice.DARK -> true
        ThemeChoice.LIGHT -> false
        ThemeChoice.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    val background = if (dark) Color(0xFF090C14) else Color(0xFFF1F4FA)
    val foreground = if (dark) Color(0xFFF4F6FB) else Color(0xFF161B26)
    val glass = if (dark) Color(0xD91B2435) else Color(0xDFFFFFFF)
    val snackbar = remember { SnackbarHostState() }

    val permissionList = remember {
        when {
            Build.VERSION.SDK_INT >= 34 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
            Build.VERSION.SDK_INT <= 28 -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }
    fun hasPhotoAccess(): Boolean = permissionList.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        viewModel.loadPhotos(hasPhotoAccess())
    }
    val gpsPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.setGpsSearch(true)
        else viewModel.notice(label(language, "gps_permission_denied", "لم يتم منح صلاحية قراءة بيانات الموقع المضمنة في EXIF"))
    }
    LaunchedEffect(Unit) { viewModel.loadPhotos(hasPhotoAccess()) }

    var showCreateAlbum by remember { mutableStateOf(false) }
    var albumName by remember { mutableStateOf("") }
    var albumToRename by remember { mutableStateOf<GalleryAlbum?>(null) }
    var albumDialogName by remember { mutableStateOf("") }
    var assignAlbumDialog by remember { mutableStateOf(false) }
    var activeViewer by remember { mutableStateOf<PhotoItem?>(null) }
    var editorPhoto by remember { mutableStateOf<PhotoItem?>(null) }
    var editorBatch by remember { mutableStateOf(false) }
    var showDateMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPinSetup by remember { mutableStateOf(false) }
    var exportVaultName by remember { mutableStateOf<String?>(null) }
    var infoExif by remember { mutableStateOf<ExifDetails?>(null) }
    var infoPhoto by remember { mutableStateOf<PhotoItem?>(null) }
    var pendingDeleteIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    val importVaultLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val displayName = queryDisplayName(context, uri) ?: "Vault photo"
            viewModel.importToVault(uri, displayName) { success, error ->
                viewModel.notice(if (success) label(language, "vault_imported", "تم تشفير الملف واستيراده إلى الخزنة") else "${label(language, "vault_import_failed", "فشل الاستيراد")}: $error")
            }
        }
    }
    val exportVaultLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val fileName = exportVaultName
        if (uri != null && fileName != null) viewModel.exportVaultItem(fileName, uri) { success, error ->
            viewModel.notice(if (success) label(language, "vault_exported", "تم تصدير الصورة وفك تشفيرها إلى الموقع المحدد") else "${label(language, "vault_export_failed", "فشل التصدير")}: $error")
        }
        exportVaultName = null
    }
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) viewModel.exportBackup(uri) { success, error -> viewModel.notice(if (success) label(language, "backup_created", "اكتمل إنشاء النسخة الاحتياطية المحلية") else "${label(language, "backup_failed", "فشل النسخ الاحتياطي")}: $error") }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.restoreBackup(uri) { success, error -> viewModel.notice(if (success) label(language, "restore_complete", "اكتملت الاستعادة المحلية") else "${label(language, "restore_failed", "فشلت الاستعادة")}: $error") }
    }
    val deleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.clearTrashMetadata(pendingDeleteIds)
            viewModel.loadPhotos(hasPhotoAccess())
            viewModel.notice(label(language, "deleted_approved", "تم حذف الملفات بموافقة Android"))
        } else viewModel.notice(label(language, "delete_not_confirmed", "لم يتم تأكيد الحذف من النظام"))
        pendingDeleteIds = emptySet()
    }

    CompositionLocalProvider(LocalLayoutDirection provides if (language == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr) {
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Accent) else lightColorScheme(primary = Accent)) {
        Scaffold(
            containerColor = background,
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    TopHeader(state, foreground, glass, language, onOpenSettings = { viewModel.setSection(GallerySection.SETTINGS) }, onToggleSelect = viewModel::toggleSelectionMode)
                    if (state.section !in listOf(GallerySection.SETTINGS, GallerySection.ABOUT, GallerySection.VAULT)) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = state.query,
                            onValueChange = viewModel::setQuery,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                            placeholder = { Text(label(language, "search", "ابحث بالاسم أو المجلد أو النوع")) },
                            leadingIcon = { Icon(Icons.Rounded.Search, null) },
                            trailingIcon = {
                                Box {
                                    IconButton(onClick = { showDateMenu = true }) { Icon(Icons.Rounded.FilterList, null) }
                                    DropdownMenu(expanded = showDateMenu, onDismissRequest = { showDateMenu = false }) {
                                        DropdownMenuItem(text = { Text(label(language,"date_any","كل التواريخ")) }, onClick = { viewModel.setDateFilter(DateFilter.ANY); showDateMenu = false })
                                        DropdownMenuItem(text = { Text(label(language,"last7","آخر 7 أيام")) }, onClick = { viewModel.setDateFilter(DateFilter.LAST_7_DAYS); showDateMenu = false })
                                        DropdownMenuItem(text = { Text(label(language,"last30","آخر 30 يومًا")) }, onClick = { viewModel.setDateFilter(DateFilter.LAST_30_DAYS); showDateMenu = false })
                                        DropdownMenuItem(text = { Text(label(language, if (state.gpsSearch) "gps_search_off" else "gps_search_on", if (state.gpsSearch) "إيقاف البحث داخل EXIF GPS" else "البحث في إحداثيات EXIF GPS")) }, onClick = {
                                            showDateMenu = false
                                            if (state.gpsSearch) viewModel.setGpsSearch(false)
                                            else if (Build.VERSION.SDK_INT >= 29 && ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_MEDIA_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                                gpsPermissionLauncher.launch(Manifest.permission.ACCESS_MEDIA_LOCATION)
                                            } else viewModel.setGpsSearch(true)
                                        })
                                    }
                                }
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                        AlbumQuickRail(state.albums, foreground, glass, state.activeAlbumId, viewModel::openAlbum, onCreate = { showCreateAlbum = true }, language = language)
                    }

                    when (state.section) {
                        GallerySection.SETTINGS -> SettingsScreen(
                            state = state, foreground = foreground, glass = glass,
                            onTheme = viewModel::setTheme, onColumns = viewModel::setColumns,
                            onSort = viewModel::setSort, onLanguage = viewModel::setLanguage,
                            onVibration = viewModel::setVibration, onSlideSeconds = viewModel::setSlideshowSeconds,
                            onAbout = { viewModel.setSection(GallerySection.ABOUT) },
                            onBack = { viewModel.setSection(GallerySection.PHOTOS) },
                            onPrivacy = { openExternal(context, PRIVACY_POLICY_URL) },
                            onShare = { shareApp(context, language) },
                            onHidden = { viewModel.setSection(GallerySection.HIDDEN) },
                            onTrash = { viewModel.setSection(GallerySection.TRASH) },
                            onBackup = { backupLauncher.launch("iGallery-local-backup.zip") },
                            onRestore = { restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream")) }
                        )
                        GallerySection.ABOUT -> AboutScreen(foreground, glass, language,
                            onBack = { viewModel.setSection(GallerySection.SETTINGS) },
                            onChannel = { openExternal(context, DEVELOPER_CHANNEL_URL) },
                            onPrivacy = { openExternal(context, PRIVACY_POLICY_URL) },
                            onShare = { shareApp(context, language) })
                        GallerySection.ALBUMS -> AlbumsScreen(
                            albums = state.albums, foreground = foreground, glass = glass, language = language,
                            onOpen = viewModel::openAlbum,
                            onCreate = { showCreateAlbum = true },
                            onRename = { albumToRename = it; albumDialogName = it.name },
                            onDelete = { viewModel.deleteAlbum(it.id) }
                        )
                        GallerySection.VAULT -> VaultScreen(
                            state = state, foreground = foreground, glass = glass,
                            hasPin = viewModel.hasVaultPin(),
                            onSetupPin = { showPinSetup = true },
                            onUnlockPin = { viewModel.unlockPin(it) { success -> if (!success) viewModel.notice(label(language, "pin_wrong", "رمز PIN غير صحيح")) } },
                            onBiometric = onBiometricUnlock,
                            onImport = { importVaultLauncher.launch(arrayOf("image/*")) },
                            onExport = { entry -> exportVaultName = entry.fileName; exportVaultLauncher.launch(entry.displayName) },
                            onDelete = viewModel::deleteVaultItem,
                            onLock = viewModel::lockVault
                        )
                        else -> {
                            val visiblePhotos = remember(state.photos, state.section, state.query, state.favorites, state.hidden,
                                state.trash, state.activeAlbumId, state.albums, state.sort, state.dateFilter, state.gpsSearch, state.gpsMatches) {
                                val base = state.photos.filter { photo ->
                                    val matchesSection = when (state.section) {
                                        GallerySection.FAVORITES -> photo.id in state.favorites && photo.id !in state.hidden && photo.id !in state.trash
                                        GallerySection.HIDDEN -> photo.id in state.hidden && photo.id !in state.trash
                                        GallerySection.TRASH -> photo.id in state.trash
                                        else -> photo.id !in state.hidden && photo.id !in state.trash
                                    }
                                    val albumIds = state.activeAlbumId?.let { id -> state.albums.firstOrNull { it.id == id }?.photoIds?.toSet() }
                                    val matchesGps = !state.gpsSearch || photo.id in state.gpsMatches
                                    matchesSection && matchesGps && GallerySearch.matches(photo, if (state.gpsSearch) "" else state.query, state.dateFilter,
                                        System.currentTimeMillis() / 1000L, albumIds)
                                }
                                val albumOrder = state.activeAlbumId?.let { id -> state.albums.firstOrNull { it.id == id }?.photoIds }
                                if (albumOrder != null) {
                                    val rank = albumOrder.withIndex().associate { it.value to it.index }
                                    base.sortedBy { rank[it.id] ?: Int.MAX_VALUE }
                                } else GallerySearch.sort(base, state.sort)
                            }
                            if (state.gpsSearch && state.query.isNotBlank()) Text(label(language, "gps_hint", "البحث المحلي يعتمد على إحداثيات GPS المضمنة في EXIF فقط، ولا يستخدم أسماء الأماكن أو الإنترنت."), color = foreground.copy(alpha = .6f), fontSize = 11.sp)
                            if (state.section == GallerySection.HIDDEN || state.section == GallerySection.TRASH) {
                                SectionTitle(if (state.section == GallerySection.HIDDEN) label(language, "hidden_section", "المخفية") else label(language, "trash_section", "سلة المحذوفات"), visiblePhotos.size, foreground)
                            } else if (state.activeAlbumId != null) {
                                SectionTitle(state.albums.firstOrNull { it.id == state.activeAlbumId }?.name ?: label(language, "album_section", "الألبوم"), visiblePhotos.size, foreground)
                            } else {
                                SectionTitle(sectionTitle(state.section, language), visiblePhotos.size, foreground)
                            }
                            if (state.selectionMode) {
                                SelectionToolbar(
                                    selectedCount = state.selectedIds.size, foreground = foreground, language = language,
                                    onFavorite = { viewModel.addToFavorites(state.selectedIds) },
                                    onHide = { viewModel.hide(state.selectedIds) },
                                    onTrash = { viewModel.moveToTrash(state.selectedIds) },
                                    onAlbum = { assignAlbumDialog = true },
                                    activeAlbum = state.activeAlbumId != null,
                                    onRemoveFromAlbum = viewModel::removeSelectedFromCurrentAlbum,
                                    onMoveUp = { viewModel.reorderSelectedInAlbum(-1) },
                                    onMoveDown = { viewModel.reorderSelectedInAlbum(1) },
                                    onEdit = { visiblePhotos.firstOrNull { it.id in state.selectedIds }?.let { editorPhoto = it; editorBatch = state.selectedIds.size > 1 } },
                                    onClear = viewModel::clearSelection
                                )
                            }
                            when {
                                !state.permissionGranted -> PermissionPanel(
                                    fg = foreground,
                                    glass = glass,
                                    title = label(language, "permission", "اسمح بالوصول إلى الصور"),
                                    button = label(language, "allow", "السماح بالوصول"),
                                    onRequest = { permissionLauncher.launch(permissionList) },
                                    modifier = Modifier.weight(1f)
                                )
                                state.isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                                visiblePhotos.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                    EmptyState(label(language, "empty", "لا توجد صور في هذا القسم"), foreground)
                                }
                                else -> LazyVerticalGrid(
                                    columns = GridCells.Fixed(state.columns),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(bottom = 104.dp, top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(visiblePhotos, key = { it.id }) { photo ->
                                        PhotoTile(photo, selected = photo.id in state.selectedIds,
                                            favorite = photo.id in state.favorites, foreground = foreground, hapticEnabled = state.vibration,
                                            onClick = {
                                                when {
                                                    state.selectionMode -> viewModel.toggleSelected(photo.id)
                                                    state.section == GallerySection.HIDDEN -> viewModel.unhide(photo.id)
                                                    state.section == GallerySection.TRASH -> viewModel.restoreFromTrash(photo.id)
                                                    else -> activeViewer = photo
                                                }
                                            },
                                            onLongClick = { if (state.section !in listOf(GallerySection.TRASH, GallerySection.HIDDEN)) {
                                                if (!state.selectionMode) viewModel.toggleSelectionMode()
                                                viewModel.toggleSelected(photo.id)
                                            } })
                                    }
                                }
                            }
                            if (state.section == GallerySection.TRASH && visiblePhotos.isNotEmpty()) {
                                FilledTonalButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Rounded.DeleteForever, null); Spacer(Modifier.width(8.dp)); Text(label(language, "permanent_delete", "حذف نهائي بموافقة Android"))
                                }
                            }
                        }
                    }
                }

                if (state.section !in listOf(GallerySection.SETTINGS, GallerySection.ABOUT)) {
                    BottomDock(
                        selected = state.section, glass = glass, foreground = foreground, language = language,
                        onSelect = viewModel::setSection,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
    }

    if (showCreateAlbum) {
        TextEntryDialog(label(language, "create_album_title", "إنشاء ألبوم"), albumName, { albumName = it }, onDismiss = { showCreateAlbum = false }, onConfirm = {
            viewModel.createAlbum(albumName); albumName = ""; showCreateAlbum = false
        }, language = language)
    }
    albumToRename?.let { album ->
        TextEntryDialog(label(language, "rename_album_title", "إعادة تسمية الألبوم"), albumDialogName, { albumDialogName = it }, onDismiss = { albumToRename = null }, onConfirm = {
            viewModel.renameAlbum(album.id, albumDialogName); albumToRename = null
        }, language = language)
    }
    if (assignAlbumDialog) {
        AlertDialog(onDismissRequest = { assignAlbumDialog = false }, title = { Text(label(language, "add_selected_album", "إضافة المحدد إلى ألبوم")) },
            text = {
                Column {
                    if (state.albums.isEmpty()) Text(label(language, "create_album_first", "أنشئ ألبومًا أولًا"))
                    state.albums.forEach { album ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(album.name, modifier = Modifier.weight(1f))
                            TextButton(onClick = { viewModel.addSelectedToAlbum(album.id); assignAlbumDialog = false }) { Text(label(language, "add", "إضافة")) }
                            TextButton(onClick = { viewModel.moveSelectedToAlbum(album.id); assignAlbumDialog = false }) { Text(label(language, "move", "نقل")) }
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { assignAlbumDialog = false }) { Text(label(language, "close", "إغلاق")) } })
    }
    if (showDeleteConfirm) {
        AlertDialog(onDismissRequest = { showDeleteConfirm = false },
            title = { Text(label(language, "delete_question", "حذف نهائي من الجهاز؟")) },
            text = { Text(label(language, "delete_explain", "سيطلب Android موافقتك لحذف الصور الأصلية من مساحة الوسائط. هذا الإجراء يختلف عن سلة iGallery، ولا يمكن استعادة الملفات بعد تأكيد الحذف.")) },
            confirmButton = { TextButton(onClick = {
                showDeleteConfirm = false
                val targets = state.photos.filter { it.id in state.trash }
                val sender = runCatching { viewModel.repository().imageDeleteRequest(targets) }.getOrNull()
                if (sender != null) {
                    pendingDeleteIds = targets.map { it.id }.toSet()
                    runCatching { deleteLauncher.launch(IntentSenderRequest.Builder(sender).build()) }
                        .onFailure { viewModel.notice("${label(language, "delete_start_failed", "تعذر بدء نافذة الحذف")}: ${it.message}") }
                } else viewModel.notice(label(language, "delete_version_limit", "الحذف بموافقة النظام يحتاج Android 11 أو أحدث. يمكنك إزالة العلامات من السلة أو إدارة الملفات من تطبيق النظام."))
            }) { Text(label(language, "continue_delete", "متابعة الحذف")) } },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(label(language, "cancel", "إلغاء")) } })
    }
    if (showPinSetup) {
        PinDialog(title = label(language, "pin_title", "إنشاء PIN للخزنة"), confirmLabel = label(language, "pin_save", "حفظ PIN"), onDismiss = { showPinSetup = false }, onConfirm = { pin ->
            viewModel.setPin(pin) { success, error ->
                if (success) viewModel.notice(label(language, "pin_created", "تم إنشاء PIN وفتح الخزنة")) else viewModel.notice("${label(language, "pin_failed", "تعذر إنشاء PIN")}: $error")
            }
            showPinSetup = false
        }, language = language)
    }
    activeViewer?.let { start ->
        val safeList = state.photos.filter { it.id !in state.hidden && it.id !in state.trash }
        PhotoViewerDialog(
            photos = safeList, start = start, favorites = state.favorites,
            slideSeconds = state.slideshowSeconds,
            onClose = { activeViewer = null },
            onFavorite = { viewModel.toggleFavorite(it.id) },
            onShare = { onSharePhoto(it.uri, it.mimeType) },
            onWallpaper = { onSetWallpaper(it.uri) },
            onEdit = { editorPhoto = it },
            onInfo = { photo ->
                infoPhoto = photo
                viewModel.exif(photo) { infoExif = it }
            },
            onHide = { viewModel.hide(setOf(it.id)); activeViewer = null },
            foreground = foreground
        )
    }
    editorPhoto?.let { photo ->
        ImageEditorDialog(photo = photo, language = language, onDismiss = { editorPhoto = null; editorBatch = false }, onSave = { edit, strokes ->
            if (editorBatch) {
                viewModel.applyEditToSelection(edit) { succeeded, total -> viewModel.notice("${label(language, "batch_saved", "تم حفظ النسخ المعدلة")}: $succeeded/$total") }
            } else {
                viewModel.saveEdit(photo, edit, strokes) { _, message -> viewModel.notice(message) }
            }
            editorPhoto = null
            editorBatch = false
        })
    }
    if (infoPhoto != null) InfoDialog(infoPhoto!!, infoExif, language, onDismiss = { infoPhoto = null; infoExif = null })
    state.notice?.let { message ->
        AlertDialog(onDismissRequest = viewModel::dismissNotice,
            confirmButton = { TextButton(onClick = viewModel::dismissNotice) { Text(label(language, "ok_label", "حسنًا")) } },
            text = { Text(message) })
    }
}

@Composable
private fun TopHeader(state: GalleryUiState, fg: Color, glass: Color, language: String, onOpenSettings: () -> Unit, onToggleSelect: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("iGallery | م", fontSize = 25.sp, color = fg, fontWeight = FontWeight.Bold)
            Text(label(language, "tagline", "صورك، مرتبة بطريقتك"), fontSize = 12.sp, color = fg.copy(alpha = .62f))
        }
        IconButton(onClick = onToggleSelect, modifier = Modifier.size(42.dp).clip(CircleShape).background(glass)) {
            Icon(Icons.Rounded.Checklist, null, tint = fg)
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onOpenSettings, modifier = Modifier.size(42.dp).clip(CircleShape).background(glass)) {
            Icon(Icons.Rounded.Tune, null, tint = fg)
        }
    }
}

@Composable
private fun AlbumQuickRail(albums: List<GalleryAlbum>, fg: Color, glass: Color, active: String?, onOpen: (String) -> Unit, onCreate: () -> Unit, language: String) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        albums.forEach { album ->
            AssistChip(onClick = { onOpen(album.id) }, label = { Text(album.name, maxLines = 1) },
                leadingIcon = { Icon(Icons.Rounded.Folder, null) },
                colors = AssistChipDefaults.assistChipColors(containerColor = if (active == album.id) Accent.copy(alpha = .22f) else glass, labelColor = fg))
        }
        AssistChip(onClick = onCreate, label = { Text(label(language, "create_album", "ألبوم جديد")) }, leadingIcon = { Icon(Icons.Rounded.Add, null) },
            colors = AssistChipDefaults.assistChipColors(containerColor = glass, labelColor = fg))
    }
}

@Composable
private fun SectionTitle(title: String, count: Int, fg: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = fg, modifier = Modifier.weight(1f))
        Text(count.toString(), color = fg.copy(alpha = .6f), fontSize = 12.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoTile(photo: PhotoItem, selected: Boolean, favorite: Boolean, foreground: Color, hapticEnabled: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(13.dp)).combinedClickable(
        onClick = onClick,
        onLongClick = { if (hapticEnabled) haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); onLongClick() }
    )) {
        AsyncImage(model = photo.uri, contentDescription = photo.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        if (favorite) Icon(Icons.Rounded.Favorite, null, tint = Color(0xFFFF527A), modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp).size(17.dp))
        if (selected) {
            Box(Modifier.fillMaxSize().background(Accent.copy(alpha = .28f)).border(2.dp, Accent, RoundedCornerShape(13.dp)))
            Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(7.dp))
        }
    }
}

@Composable
private fun SelectionToolbar(selectedCount: Int, foreground: Color, language: String, onFavorite: () -> Unit, onHide: () -> Unit,
    onTrash: () -> Unit, onAlbum: () -> Unit, activeAlbum: Boolean, onRemoveFromAlbum: () -> Unit,
    onMoveUp: () -> Unit, onMoveDown: () -> Unit, onEdit: () -> Unit, onClear: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(if (foreground == Color.White) Color(0xDD202A3A) else Color(0xEEFFFFFF))
        .padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        Text("$selectedCount ${label(language, "selected_count", "محدد")}", color = foreground, fontWeight = FontWeight.Bold)
        IconButton(onClick = onFavorite) { Icon(Icons.Rounded.Favorite, null, tint = Color(0xFFFF527A)) }
        IconButton(onClick = onAlbum) { Icon(Icons.Rounded.Folder, null, tint = foreground) }
        if (activeAlbum) {
            IconButton(onClick = onRemoveFromAlbum) { Icon(Icons.Rounded.RemoveCircleOutline, null, tint = foreground) }
            IconButton(onClick = onMoveUp) { Icon(Icons.Rounded.ArrowUpward, null, tint = foreground) }
            IconButton(onClick = onMoveDown) { Icon(Icons.Rounded.ArrowDownward, null, tint = foreground) }
        }
        IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, null, tint = foreground) }
        IconButton(onClick = onHide) { Icon(Icons.Rounded.VisibilityOff, null, tint = foreground) }
        IconButton(onClick = onTrash) { Icon(Icons.Rounded.DeleteOutline, null, tint = foreground) }
        IconButton(onClick = onClear) { Icon(Icons.Rounded.Close, null, tint = foreground) }
    }
}

@Composable
private fun PermissionPanel(
    fg: Color,
    glass: Color,
    title: String,
    button: String,
    onRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        GlassPanel(glass, Modifier.fillMaxWidth().padding(18.dp)) {
            Icon(Icons.Rounded.PhotoLibrary, null, tint = Accent, modifier = Modifier.size(52.dp))
            Text(title, color = fg, fontWeight = FontWeight.Medium)
            Button(onClick = onRequest) { Text(button) }
        }
    }
}

@Composable
private fun EmptyState(text: String, fg: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(Icons.Rounded.PhotoLibrary, null, tint = fg.copy(alpha = .4f), modifier = Modifier.size(54.dp))
        Text(text, color = fg.copy(alpha = .62f))
    }
}

@Composable
private fun GlassPanel(color: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(color).border(1.dp, Color.White.copy(alpha = .25f), RoundedCornerShape(22.dp))
        .shadow(8.dp, RoundedCornerShape(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
private fun BottomDock(selected: GallerySection, glass: Color, foreground: Color, language: String, onSelect: (GallerySection) -> Unit, modifier: Modifier = Modifier) {
    val entries = listOf(
        Triple(GallerySection.PHOTOS, Icons.Rounded.PhotoLibrary, label(language,"photos","الصور")),
        Triple(GallerySection.FAVORITES, Icons.Rounded.Favorite, label(language,"favorites","المفضلة")),
        Triple(GallerySection.ALBUMS, Icons.Rounded.Collections, label(language,"albums","الألبومات")),
        Triple(GallerySection.VAULT, Icons.Rounded.Lock, label(language,"vault","الخزنة")),
        Triple(GallerySection.SETTINGS, Icons.Rounded.MoreHoriz, label(language,"more","المزيد"))
    )
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(glass).border(1.dp, Color.White.copy(alpha = .3f), RoundedCornerShape(28.dp))
        .padding(vertical = 9.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        entries.forEach { (section, icon, text) ->
            Column(Modifier.clickable { onSelect(section) }.padding(horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, null, tint = if (selected == section) Accent else foreground.copy(alpha = .72f), modifier = Modifier.size(22.dp))
                Text(text, color = if (selected == section) Accent else foreground, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: GalleryUiState, foreground: Color, glass: Color,
    onTheme: (ThemeChoice) -> Unit, onColumns: (Int) -> Unit, onSort: (SortChoice) -> Unit,
    onLanguage: (String) -> Unit, onVibration: (Boolean) -> Unit, onSlideSeconds: (Int) -> Unit,
    onAbout: () -> Unit, onBack: () -> Unit, onPrivacy: () -> Unit, onShare: () -> Unit,
    onHidden: () -> Unit, onTrash: () -> Unit, onBackup: () -> Unit, onRestore: () -> Unit
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null, tint = foreground) }; Text(label(state.language, "settings_title", "الإعدادات"), color = foreground, fontSize = 23.sp, fontWeight = FontWeight.Bold) } }
        item {
            GlassPanel(glass) {
                Text(label(state.language, "appearance", "المظهر"), color = foreground, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf(ThemeChoice.SYSTEM to label(state.language, "system", "النظام"), ThemeChoice.LIGHT to label(state.language, "light", "فاتح"), ThemeChoice.DARK to label(state.language, "dark", "داكن")).forEach { (v, text) ->
                        FilterChip(state.theme == v, { onTheme(v) }, label = { Text(text) })
                    }
                }
            }
        }
        item {
            GlassPanel(glass) {
                Text(label(state.language, "grid_layout", "تخطيط الشبكة"), color = foreground)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(2, 3, 4).forEach { n -> FilterChip(state.columns == n, { onColumns(n) }, label = { Text("$n ${label(state.language, "columns_label", "أعمدة")}") }) } }
                Text(label(state.language, "sort_title", "ترتيب الصور"), color = foreground)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf(SortChoice.NEWEST to label(state.language, "newest", "الأحدث"), SortChoice.OLDEST to label(state.language, "oldest", "الأقدم"), SortChoice.NAME to label(state.language, "name", "الاسم"), SortChoice.SIZE to label(state.language, "size", "الحجم")).forEach { (v, text) ->
                        FilterChip(state.sort == v, { onSort(v) }, label = { Text(text) })
                    }
                }
            }
        }
        item {
            GlassPanel(glass) {
                Text(label(state.language, "language_title", "اللغة"), color = foreground)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ar" to "العربية", "en" to "English", "fr" to "Français").forEach { (code, text) ->
                        FilterChip(state.language == code, { onLanguage(code) }, label = { Text(text) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label(state.language, "haptics", "الاهتزاز اللمسي"), color = foreground, modifier = Modifier.weight(1f))
                    Switch(state.vibration, onVibration)
                }
                Text("${label(state.language, "slide_duration", "مدة عرض الشرائح")}: ${state.slideshowSeconds}s", color = foreground)
                Slider(state.slideshowSeconds.toFloat(), { onSlideSeconds(it.toInt()) }, valueRange = 2f..15f, steps = 12)
            }
        }
        item {
            GlassPanel(glass) {
                SettingsButton(label(state.language, "hidden_items", "العناصر المخفية"), Icons.Rounded.VisibilityOff, foreground, onHidden)
                SettingsButton(label(state.language, "trash_items", "سلة المحذوفات"), Icons.Rounded.DeleteOutline, foreground, onTrash)
                SettingsButton(label(state.language, "backup_local", "نسخ احتياطي محلي مشفر لمحتويات الخزنة"), Icons.Rounded.Backup, foreground, onBackup)
                SettingsButton(label(state.language, "restore_local", "استعادة نسخة احتياطية"), Icons.Rounded.Restore, foreground, onRestore)
                SettingsButton(label(state.language, "about_app", "حول التطبيق"), Icons.Rounded.Info, foreground, onAbout)
                SettingsButton(label(state.language, "privacy", "سياسة الخصوصية"), Icons.Rounded.Security, foreground, onPrivacy)
                SettingsButton(label(state.language, "share", "شارك مع الأصدقاء"), Icons.Rounded.Share, foreground, onShare)
            }
        }
        item { Text(label(state.language, "local_privacy_note", "الصور والبيانات تبقى على الجهاز. لا يتضمن التطبيق إذن الإنترنت أو SDK للإعلانات أو التحليلات."), color = foreground.copy(alpha = .6f), fontSize = 12.sp) }
    }
}

@Composable
private fun SettingsButton(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, fg: Color, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = action).padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Accent)
        Spacer(Modifier.width(10.dp))
        Text(text, color = fg, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, null, tint = fg.copy(alpha = .5f))
    }
}

@Composable
private fun AlbumsScreen(albums: List<GalleryAlbum>, foreground: Color, glass: Color, language: String, onOpen: (String) -> Unit,
    onCreate: () -> Unit, onRename: (GalleryAlbum) -> Unit, onDelete: (GalleryAlbum) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label(language, "albums_mine", "ألبوماتي"), color = foreground, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            FilledTonalButton(onClick = onCreate) { Icon(Icons.Rounded.Add, null); Text(label(language, "create_label", "إنشاء")) }
        }
        Spacer(Modifier.height(10.dp))
        if (albums.isEmpty()) EmptyState(label(language, "my_album_empty", "أنشئ ألبومًا ثم حدّد صورًا وأضفها إليه"), foreground)
        else LazyColumn(contentPadding = PaddingValues(bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(albums, key = { it.id }) { album ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(glass).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Folder, null, tint = Accent, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f).clickable { onOpen(album.id) }) {
                        Text(album.name, color = foreground, fontWeight = FontWeight.SemiBold)
                        Text("${album.photoIds.size} ${label(language, "photo_count", "صورة")}", color = foreground.copy(alpha = .58f), fontSize = 12.sp)
                    }
                    IconButton(onClick = { onRename(album) }) { Icon(Icons.Rounded.Edit, null, tint = foreground) }
                    IconButton(onClick = { onDelete(album) }) { Icon(Icons.Rounded.DeleteOutline, null, tint = foreground) }
                }
            }
        }
    }
}

@Composable
private fun AboutScreen(foreground: Color, glass: Color, language: String, onBack: () -> Unit,
    onChannel: () -> Unit, onPrivacy: () -> Unit, onShare: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null); Text(label(language, "back", "رجوع")) }
        GlassPanel(glass, Modifier.fillMaxWidth()) {
            Text("iGallery | م", color = foreground, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("${label(language, "version_label", "إصدار")} 1.0.0", color = foreground.copy(alpha = .65f))
            Text(label(language, "about_description", "تطبيق محلي لإدارة الصور والوسائط."), color = foreground)
            Text("${label(language, "developer_label", "المطور")}: $DEVELOPER_HANDLE", color = foreground)
            SettingsButton("${label(language, "channel", "قناة المطور")}: illctil", Icons.Rounded.Send, foreground, onChannel)
            SettingsButton(label(language, "privacy", "سياسة الخصوصية"), Icons.Rounded.Security, foreground, onPrivacy)
            SettingsButton(label(language, "share", "شارك مع الأصدقاء"), Icons.Rounded.Share, foreground, onShare)
        }
    }
}

@Composable
private fun VaultScreen(
    state: GalleryUiState, foreground: Color, glass: Color, hasPin: Boolean,
    onSetupPin: () -> Unit, onUnlockPin: (CharArray) -> Unit, onBiometric: () -> Unit,
    onImport: () -> Unit, onExport: (VaultEntry) -> Unit, onDelete: (String) -> Unit, onLock: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label(state.language, "vault_title", "الخزنة الخاصة"), color = foreground, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (state.vaultUnlocked) IconButton(onClick = onLock) { Icon(Icons.Rounded.Lock, null, tint = foreground) }
        }
        Text(label(state.language, "vault_description", "تُشفّر الملفات فعليًا باستخدام AES-GCM ومفتاح محفوظ في Android Keystore"), color = foreground.copy(alpha = .62f), fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        if (!state.vaultUnlocked) {
            GlassPanel(glass, Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Security, null, tint = Accent, modifier = Modifier.size(45.dp))
                if (!hasPin) {
                    Text(label(state.language, "no_pin", "لا يوجد PIN للخزنة حتى الآن."), color = foreground)
                    Button(onClick = onSetupPin, modifier = Modifier.fillMaxWidth()) { Text(label(state.language, "create_pin", "إنشاء PIN")) }
                } else {
                    OutlinedTextField(pin, { if (it.length <= 12 && it.all(Char::isDigit)) pin = it },
                        modifier = Modifier.fillMaxWidth(), label = { Text("PIN") }, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true)
                    Button(onClick = { onUnlockPin(pin.toCharArray()); pin = "" }, modifier = Modifier.fillMaxWidth(), enabled = pin.length >= 4) { Text(label(state.language, "unlock", "فتح الخزنة")) }
                    OutlinedButton(onClick = onBiometric, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.Fingerprint, null); Spacer(Modifier.width(8.dp)); Text(label(state.language, "biometric", "البصمة / قفل الجهاز")) }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onImport, modifier = Modifier.weight(1f)) { Icon(Icons.Rounded.Add, null); Text(label(state.language, "import_encrypted", "استيراد مشفر")) }
                OutlinedButton(onClick = onLock) { Text(label(state.language, "lock", "قفل")) }
            }
            Spacer(Modifier.height(10.dp))
            if (state.vaultEntries.isEmpty()) EmptyState(label(state.language, "vault_empty", "الخزنة فارغة"), foreground)
            else LazyColumn(contentPadding = PaddingValues(bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.vaultEntries, key = { it.fileName }) { entry ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(glass).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, null, tint = Accent, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(entry.displayName, color = foreground, maxLines = 1)
                            Text(label(state.language, "encrypted_file", "ملف مشفر"), color = foreground.copy(alpha = .6f), fontSize = 11.sp)
                        }
                        IconButton(onClick = { onExport(entry) }) { Icon(Icons.Rounded.FileDownload, null, tint = foreground) }
                        IconButton(onClick = { onDelete(entry.fileName) }) { Icon(Icons.Rounded.DeleteOutline, null, tint = foreground) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TextEntryDialog(title: String, value: String, onValue: (String) -> Unit, onDismiss: () -> Unit, onConfirm: () -> Unit, language: String) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        OutlinedTextField(value, onValue, label = { Text(label(language, "name_label", "الاسم")) }, singleLine = true)
    }, confirmButton = { TextButton(onClick = onConfirm, enabled = value.isNotBlank()) { Text(label(language, "save_label", "حفظ")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(label(language, "cancel_label", "إلغاء")) } })
}

@Composable
private fun PinDialog(title: String, confirmLabel: String, onDismiss: () -> Unit, onConfirm: (CharArray) -> Unit, language: String) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label(language, "pin_instructions", "اختر رمزًا من 4 إلى 12 رقمًا. لا يمكن استرجاعه إذا نسيته."), fontSize = 12.sp)
            OutlinedTextField(pin, { if (it.length <= 12 && it.all(Char::isDigit)) pin = it }, label = { Text("PIN") },
                visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
            OutlinedTextField(confirm, { if (it.length <= 12 && it.all(Char::isDigit)) confirm = it }, label = { Text(label(language, "pin_confirm", "تأكيد PIN")) },
                visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
            if (confirm.isNotEmpty() && pin != confirm) Text(label(language, "pin_mismatch", "الرمزان غير متطابقين"), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
    }, confirmButton = { TextButton(onClick = { onConfirm(pin.toCharArray()) }, enabled = pin.length >= 4 && pin == confirm) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(label(language, "cancel_label", "إلغاء")) } })
}

@Composable
private fun PhotoViewerDialog(
    photos: List<PhotoItem>, start: PhotoItem, favorites: Set<Long>, slideSeconds: Int,
    onClose: () -> Unit, onFavorite: (PhotoItem) -> Unit, onShare: (PhotoItem) -> Unit,
    onWallpaper: (PhotoItem) -> Unit, onEdit: (PhotoItem) -> Unit, onInfo: (PhotoItem) -> Unit,
    onHide: (PhotoItem) -> Unit, foreground: Color
) {
    val initial = photos.indexOfFirst { it.id == start.id }.coerceAtLeast(0)
    var index by remember(start.id) { mutableIntStateOf(initial) }
    var controls by remember { mutableStateOf(true) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var slideshow by remember { mutableStateOf(false) }
    val current = photos.getOrNull(index) ?: start
    val transformState = rememberTransformableState { zoom, pan, _ ->
        scale = (scale * zoom).coerceIn(1f, 5f)
        offset += pan
    }
    LaunchedEffect(slideshow) {
        while (slideshow && photos.isNotEmpty()) {
            delay(slideSeconds * 1000L)
            index = (index + 1) % photos.size
            scale = 1f; offset = Offset.Zero
        }
    }
    LaunchedEffect(controls) {
        if (controls) {
            delay(3500)
            controls = false
        }
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(index) {
            detectHorizontalDragGestures(onHorizontalDrag = { _, drag ->
                if (scale <= 1.05f) {
                    if (drag < -32 && index < photos.lastIndex) { index++; scale = 1f; offset = Offset.Zero }
                    if (drag > 32 && index > 0) { index--; scale = 1f; offset = Offset.Zero }
                }
            })
        }) {
            AsyncImage(model = current.uri, contentDescription = current.name,
                modifier = Modifier.fillMaxSize().transformable(transformState).clickable { controls = !controls }
                    .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y),
                contentScale = ContentScale.Fit)
            AnimatedVisibility(controls, Modifier.align(Alignment.TopCenter)) {
                Row(Modifier.fillMaxWidth().background(Color(0x99000000)).padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, null, tint = Color.White) }
                    Text(current.name, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f), fontSize = 12.sp)
                    IconButton(onClick = { onFavorite(current) }) { Icon(if (current.id in favorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null,
                        tint = if (current.id in favorites) Color(0xFFFF527A) else Color.White) }
                    IconButton(onClick = { onInfo(current) }) { Icon(Icons.Rounded.Info, null, tint = Color.White) }
                    IconButton(onClick = { onShare(current) }) { Icon(Icons.Rounded.Share, null, tint = Color.White) }
                }
            }
            AnimatedVisibility(controls, Modifier.align(Alignment.BottomCenter)) {
                Column(Modifier.fillMaxWidth().background(Color(0x99000000)).padding(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onWallpaper(current) }) { Icon(Icons.Rounded.Wallpaper, null, tint = Color.White) }
                        IconButton(onClick = { onEdit(current) }) { Icon(Icons.Rounded.Edit, null, tint = Color.White) }
                        IconButton(onClick = { onHide(current) }) { Icon(Icons.Rounded.VisibilityOff, null, tint = Color.White) }
                        IconButton(onClick = { slideshow = !slideshow }) { Icon(if (slideshow) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.White) }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        IconButton(onClick = { if (index > 0) { index--; scale = 1f; offset = Offset.Zero } }) { Icon(Icons.Rounded.ChevronLeft, null, tint = Color.White) }
                        Text("${index + 1} / ${photos.size}", color = Color.White)
                        IconButton(onClick = { if (index < photos.lastIndex) { index++; scale = 1f; offset = Offset.Zero } }) { Icon(Icons.Rounded.ChevronRight, null, tint = Color.White) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageEditorDialog(photo: PhotoItem, language: String, onDismiss: () -> Unit, onSave: (EditSettings, List<DrawStroke>) -> Unit) {
    var settings by remember(photo.id) { mutableStateOf(EditSettings()) }
    var strokes by remember(photo.id) { mutableStateOf(emptyList<DrawStroke>()) }
    var currentPoints by remember { mutableStateOf(emptyList<DrawPoint>()) }
    var drawing by remember { mutableStateOf(false) }
    var originalPreview by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val preview by produceState<android.graphics.Bitmap?>(initialValue = null, key1 = settings, key2 = strokes, key3 = originalPreview) {
        value = if (originalPreview) null else withContext(Dispatchers.IO) {
            runCatching { ImageEditor.render(context, photo, settings, strokes, maxDimension = 1100) }.getOrNull()
        }
    }
    androidx.compose.runtime.DisposableEffect(preview) {
        onDispose { preview?.takeIf { !it.isRecycled }?.recycle() }
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.96f).padding(10.dp).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surface)
            .padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label(language, "editor_title", "محرر الصور"), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, null) }
            }
            Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(16.dp)).background(Color.Black)
                .pointerInput(drawing) {
                    if (drawing) detectDragGestures(
                        onDragStart = { start -> currentPoints = listOf(DrawPoint(start.x / size.width, start.y / size.height)) },
                        onDrag = { change, _ ->
                            currentPoints = currentPoints + DrawPoint(change.position.x / size.width, change.position.y / size.height)
                            change.consume()
                        },
                        onDragEnd = { if (currentPoints.size > 1) strokes = strokes + DrawStroke(currentPoints); currentPoints = emptyList() }
                    )
                }) {
                if (originalPreview) AsyncImage(model = photo.uri, contentDescription = "Original", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                else preview?.let { Image(bitmap = it.asImageBitmap(), contentDescription = "Edited preview", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
                    ?: AsyncImage(model = photo.uri, contentDescription = "Preview", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                Canvas(Modifier.fillMaxSize()) {
                    (strokes + listOfNotNull(if (currentPoints.isNotEmpty()) DrawStroke(currentPoints) else null)).forEach { stroke ->
                        if (stroke.points.size >= 2) {
                            val path = Path().apply {
                                moveTo(stroke.points.first().x * size.width, stroke.points.first().y * size.height)
                                stroke.points.drop(1).forEach { lineTo(it.x * size.width, it.y * size.height) }
                            }
                            drawPath(path, Color.Red, style = Stroke(width = 4.dp.toPx()))
                        }
                    }
                }
                if (drawing) Text(label(language, "draw_hint", "ارسم بإصبعك"), color = Color.White, modifier = Modifier.align(Alignment.TopCenter).padding(6.dp))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(label(language, "original_preview", "الأصل / المعاينة"), modifier = Modifier.weight(1f))
                Switch(originalPreview, { originalPreview = it })
                TextButton(onClick = { drawing = !drawing }) { Icon(Icons.Rounded.Brush, null); Text(label(language, "draw_label", "رسم")) }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                EditorSlider(label(language, "brightness_label", "السطوع"), settings.brightness, -1f..1f) { settings = settings.copy(brightness = it) }
                EditorSlider(label(language, "contrast_label", "التباين"), settings.contrast, .1f..3f) { settings = settings.copy(contrast = it) }
                EditorSlider(label(language, "saturation_label", "التشبع"), settings.saturation, 0f..3f) { settings = settings.copy(saturation = it) }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    FilterChip(settings.cropSquare, { settings = settings.copy(cropSquare = !settings.cropSquare) }, label = { Text(label(language, "square_crop", "قص مربع")) })
                    FilterChip(false, { settings = settings.copy(rotation = (settings.rotation + 90f) % 360f) }, label = { Text(label(language, "rotate_90", "تدوير 90°")) })
                    FilterChip(false, { strokes = emptyList() }, label = { Text(label(language, "erase_drawing", "مسح الرسم")) })
                }
                OutlinedTextField(settings.overlayText, { settings = settings.copy(overlayText = it) }, modifier = Modifier.fillMaxWidth(),
                    label = { Text(label(language, "add_text", "إضافة نص على الصورة")) }, singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text(label(language, "cancel_action", "إلغاء")) }
                Button(onClick = { onSave(settings, strokes) }, modifier = Modifier.weight(1f)) { Icon(Icons.Rounded.Save, null); Text(label(language, "save_edited", "حفظ نسخة")) }
            }
        }
    }
}

@Composable
private fun EditorSlider(title: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Text("$title: ${"%.2f".format(value)}", fontSize = 12.sp)
        Slider(value, onChange, valueRange = range)
    }
}

@Composable
private fun InfoDialog(photo: PhotoItem, exif: ExifDetails?, language: String, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(label(language, "photo_info", "معلومات الصورة")) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            InfoRow(label(language, "name_label", "الاسم"), photo.name)
            InfoRow(label(language, "size_label", "الحجم"), "${photo.size / 1024} KB")
            InfoRow(label(language, "type_label", "النوع"), photo.mimeType)
            InfoRow(label(language, "dimensions_label", "الأبعاد"), "${photo.width} × ${photo.height}")
            InfoRow(label(language, "folder_label", "المجلد"), photo.bucketName)
            if (exif == null) Text(label(language, "loading_exif", "جارٍ قراءة EXIF…")) else {
                InfoRow(label(language, "date_label", "التاريخ"), exif.dateTime ?: label(language, "unavailable", "غير متوفر"))
                InfoRow(label(language, "camera_label", "الكاميرا"), listOfNotNull(exif.cameraMake, exif.cameraModel).joinToString(" ").ifBlank { label(language, "unavailable", "غير متوفر") })
                InfoRow(label(language, "focal_label", "البعد البؤري"), exif.focalLength ?: label(language, "unavailable", "غير متوفر"))
                InfoRow(label(language, "aperture_label", "فتحة العدسة"), exif.aperture ?: label(language, "unavailable", "غير متوفر"))
                InfoRow("ISO", exif.iso ?: label(language, "unavailable", "غير متوفر"))
                InfoRow(label(language, "shutter_label", "سرعة الغالق"), exif.exposureTime ?: label(language, "unavailable", "غير متوفر"))
                InfoRow(label(language, "gps_label", "GPS"), if (exif.latitude != null && exif.longitude != null) "${exif.latitude}, ${exif.longitude}" else label(language, "unavailable", "غير متوفر"))
            }
        }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text(label(language, "close", "إغلاق")) } })
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun sectionTitle(section: GallerySection, language: String): String = when (section) {
    GallerySection.PHOTOS -> label(language, "photos", "المكتبة")
    GallerySection.FAVORITES -> label(language, "favorites", "المفضلة")
    GallerySection.HIDDEN -> label(language, "hidden", "المخفية")
    GallerySection.TRASH -> label(language, "trash", "سلة المحذوفات")
    else -> label(language, "photos", "المكتبة")
}

private fun openExternal(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun shareApp(context: Context, language: String) {
    val developer = label(language, "developer_label", "المطور")
    val channel = label(language, "channel", "قناة المطور")
    val privacy = label(language, "privacy", "سياسة الخصوصية")
    val text = "iGallery | م\n$developer: $DEVELOPER_HANDLE\n$channel: $DEVELOPER_CHANNEL_URL\n$privacy: $PRIVACY_POLICY_URL"
    runCatching { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, "iGallery | م"); putExtra(Intent.EXTRA_TEXT, text)
    }, label(language, "share", "شارك مع الأصدقاء"))) }
        .onFailure { android.widget.Toast.makeText(context, label(language, "share_unavailable", "لا يتوفر تطبيق للمشاركة"), android.widget.Toast.LENGTH_SHORT).show() }
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
}
