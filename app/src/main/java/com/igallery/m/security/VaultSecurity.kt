package com.igallery.m.security

import android.content.Context
import android.net.Uri
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.igallery.m.data.VaultEntry
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.CipherInputStream
import javax.crypto.CipherOutputStream
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

/** AES-256-GCM vault. Files are stored only in the app-private files directory. */
class VaultSecurity(private val context: Context) {
    private val prefs = context.getSharedPreferences("igallery_vault", Context.MODE_PRIVATE)
    private val vaultDir = File(context.filesDir, "private_vault").apply { mkdirs() }
    private val alias = "igallery_private_vault_aes_v1"
    private val random = SecureRandom()

    fun hasPin(): Boolean = prefs.contains("pin_hash") && prefs.contains("pin_salt")

    fun setPin(pin: CharArray) {
        try {
            require(pin.size in 4..12 && pin.all(Char::isDigit)) { "PIN must contain 4 to 12 digits" }
            val salt = ByteArray(16).also(random::nextBytes)
            val hash = derivePin(pin, salt)
            prefs.edit()
                .putString("pin_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString("pin_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
                .remove("pin_failed_attempts")
                .remove("pin_lockout_until")
                .apply()
            hash.fill(0)
        } finally {
            pin.fill('\u0000')
        }
    }

    fun verifyPin(pin: CharArray): Boolean {
        try {
            val lockoutUntil = prefs.getLong("pin_lockout_until", 0L)
            if (System.currentTimeMillis() < lockoutUntil) return false
            val saltText = prefs.getString("pin_salt", null) ?: return false
            val hashText = prefs.getString("pin_hash", null) ?: return false
            val expected = Base64.decode(hashText, Base64.NO_WRAP)
            val actual = derivePin(pin, Base64.decode(saltText, Base64.NO_WRAP))
            val valid = MessageDigest.isEqual(expected, actual)
            actual.fill(0)
            expected.fill(0)
            if (valid) {
                prefs.edit().remove("pin_failed_attempts").remove("pin_lockout_until").apply()
            } else {
                val attempts = prefs.getInt("pin_failed_attempts", 0) + 1
                val edit = prefs.edit().putInt("pin_failed_attempts", attempts)
                if (attempts >= 5) {
                    edit.putLong("pin_lockout_until", System.currentTimeMillis() + 30_000L)
                        .putInt("pin_failed_attempts", 0)
                }
                edit.apply()
            }
            return valid
        } finally {
            pin.fill('\u0000')
        }
    }

    private fun derivePin(pin: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin, salt, 160_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally { spec.clearPassword() }
    }

    private fun vaultKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    fun import(contextUri: Uri, displayName: String): VaultEntry {
        val key = vaultKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key)
        }
        val fileName = "${System.currentTimeMillis()}-${random.nextInt(1_000_000)}.vault"
        val target = File(vaultDir, fileName)
        try {
            val input = context.contentResolver.openInputStream(contextUri)
                ?: error("Unable to read selected file")
            input.use { source ->
                FileOutputStream(target).use { raw ->
                    raw.write(cipher.iv)
                    CipherOutputStream(raw, cipher).use { encrypted -> source.copyTo(encrypted) }
                }
            }
        } catch (error: Throwable) {
            target.delete()
            throw error
        }
        val cleanName = displayName.substringAfterLast('/').take(180).ifBlank { "image" }
        prefs.edit().putString("name.$fileName", cleanName).putLong("time.$fileName", System.currentTimeMillis()).apply()
        return VaultEntry(fileName, cleanName, System.currentTimeMillis())
    }

    fun entries(): List<VaultEntry> = vaultDir.listFiles()
        ?.filter { it.isFile && it.extension == "vault" }
        ?.map { file ->
            VaultEntry(file.name, prefs.getString("name.${file.name}", "Encrypted image") ?: "Encrypted image",
                prefs.getLong("time.${file.name}", file.lastModified()))
        }
        ?.sortedByDescending { it.importedAt }
        ?: emptyList()

    fun export(fileName: String, outputUri: Uri) {
        require(fileName.endsWith(".vault"))
        val source = File(vaultDir, fileName)
        require(source.isFile) { "Vault item does not exist" }
        val key = vaultKey()
        FileInputStream(source).use { input ->
            val iv = ByteArray(12)
            var offset = 0
            while (offset < iv.size) {
                val count = input.read(iv, offset, iv.size - offset)
                if (count <= 0) error("Invalid encrypted file")
                offset += count
            }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            }
            val output = context.contentResolver.openOutputStream(outputUri)
                ?: error("Unable to write destination")
            output.use { sink -> CipherInputStream(input, cipher).use { decrypted -> decrypted.copyTo(sink) } }
        }
    }

    fun delete(fileName: String) {
        require(fileName.endsWith(".vault"))
        File(vaultDir, fileName).delete()
        prefs.edit().remove("name.$fileName").remove("time.$fileName").apply()
    }

    fun encryptToFile(inputUri: Uri, target: File) {
        val key = vaultKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key) }
        val input = context.contentResolver.openInputStream(inputUri) ?: error("Unable to read source")
        input.use { source ->
            FileOutputStream(target).use { raw ->
                raw.write(cipher.iv)
                CipherOutputStream(raw, cipher).use { output -> source.copyTo(output) }
            }
        }
    }

    fun decryptFile(fileName: String, outputUri: Uri) = export(fileName, outputUri)
}
