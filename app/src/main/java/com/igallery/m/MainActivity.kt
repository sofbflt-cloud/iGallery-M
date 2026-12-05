package com.igallery.m

import android.app.WallpaperManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Build
import androidx.activity.compose.setContent
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import com.igallery.m.data.GalleryViewModel

const val PRIVACY_POLICY_URL = "https://igallery-m-privacy.mouhamed-support.workers.dev/"
const val DEVELOPER_CHANNEL_URL = "https://t.me/illctil"
const val DEVELOPER_HANDLE = "@mouhamed_ma"

class MainActivity : FragmentActivity() {
    private lateinit var galleryViewModel: GalleryViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        galleryViewModel = ViewModelProvider(this)[GalleryViewModel::class.java]
        setContent {
            com.igallery.m.ui.IGalleryApp(
                viewModel = galleryViewModel,
                onSharePhoto = ::sharePhoto,
                onSetWallpaper = ::setWallpaper,
                onBiometricUnlock = ::showBiometricPrompt
            )
        }
    }

    private fun sharePhoto(uri: Uri, mime: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mime.ifBlank { "image/*" }
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newUri(contentResolver, "iGallery photo", uri)
        }
        runCatching { startActivity(Intent.createChooser(send, getString(R.string.share_photo))) }
            .onFailure { galleryViewModel.notice(getString(R.string.share_unavailable)) }
    }

    private fun setWallpaper(uri: Uri) {
        runCatching {
            val stream = contentResolver.openInputStream(uri) ?: error("Unable to read image")
            stream.use { WallpaperManager.getInstance(this).setStream(it) }
            galleryViewModel.notice(getString(R.string.wallpaper_done))
        }.onFailure { galleryViewModel.notice(getString(R.string.wallpaper_failed, it.message ?: "")) }
    }

    private fun showBiometricPrompt() {
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                galleryViewModel.unlockBiometric()
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                    galleryViewModel.notice(errString.toString())
                }
            }
        })
        val promptBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.vault_biometric_title))
            .setSubtitle(getString(R.string.vault_biometric_subtitle))
        if (Build.VERSION.SDK_INT >= 30) {
            promptBuilder.setAllowedAuthenticators(
                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
        } else {
            promptBuilder.setAllowedAuthenticators(androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK)
            promptBuilder.setNegativeButtonText(getString(R.string.cancel_action))
        }
        prompt.authenticate(promptBuilder.build())
    }
}
