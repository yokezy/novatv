package app.nova.tv.mobile

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.flyfishxu.kadb.Kadb
import com.flyfishxu.kadb.cert.KadbCert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Owns the real Android 11+ wireless ADB pairing and read-only inventory flow.
 * The ADB host identity is encrypted with an AES-GCM key held by Android Keystore.
 */
object WirelessAdbSession {
    private const val PREFS = "nova_adb_identity"
    private const val IDENTITY = "encrypted_identity"
    private const val KEY_ALIAS = "nova_adb_identity_aes_gcm"

    fun restoreIdentity(context: Context): Boolean {
        val encoded = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(IDENTITY, null) ?: return false
        return runCatching {
            val payload = Base64.decode(encoded, Base64.NO_WRAP)
            require(payload.size > 12) { "Повреждён файл ключа ADB." }
            val iv = payload.copyOfRange(0, 12)
            val ciphertext = payload.copyOfRange(12, payload.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            val plain = cipher.doFinal(ciphertext)
            DataInputStream(ByteArrayInputStream(plain)).use { input ->
                val certSize = input.readInt()
                require(certSize in 1..65536)
                val cert = ByteArray(certSize).also(input::readFully)
                val keySize = input.readInt()
                require(keySize in 1..65536)
                val privateKey = ByteArray(keySize).also(input::readFully)
                require(input.available() == 0)
                KadbCert.set(cert, privateKey)
            }
        }.isSuccess
    }

    suspend fun pair(context: Context, host: String, port: Int, code: String) {
        require(code.matches(Regex("\\d{6}"))) { "Код сопряжения должен состоять из шести цифр." }
        withContext(Dispatchers.IO) {
            Kadb.pair(host, port, code)
            saveIdentity(context)
        }
    }

    suspend fun readThirdPartyPackages(host: String, port: Int): List<RemotePackageInfo> =
        withContext(Dispatchers.IO) {
            Kadb.create(host, port, connectTimeout = 12_000, socketTimeout = 12_000).use { adb ->
                val packageResponse = adb.shell("pm list packages -3 -f")
                check(packageResponse.exitCode == 0) {
                    "Не удалось получить список приложений: ${packageResponse.allOutput.take(240)}"
                }
                val paths = RemotePackageParser.parsePackageList(packageResponse.allOutput)
                if (paths.isEmpty()) return@use emptyList()
                val dumpResponse = adb.shell("dumpsys package")
                check(dumpResponse.exitCode == 0) {
                    "Не удалось получить сведения о приложениях: ${dumpResponse.allOutput.take(240)}"
                }

                // Fixed, read-only probes. Unsupported firmware commands yield unknown roles.
                fun optionalProbe(command: String): String = runCatching {
                    adb.shell(command).let { response ->
                        if (response.exitCode == 0) response.allOutput else ""
                    }
                }.getOrDefault("")

                val roles = RemotePackageRoleParser.parse(
                    defaultInputMethod = optionalProbe("settings get secure default_input_method"),
                    enabledAccessibilityServices = optionalProbe("settings get secure enabled_accessibility_services"),
                    devicePolicyDump = optionalProbe("dumpsys device_policy"),
                    homeActivities = optionalProbe(
                        "cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME"
                    ),
                    leanbackActivities = optionalProbe(
                        "cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER"
                    ),
                    permissionControllerActivity = optionalProbe(
                        "cmd package resolve-activity --brief -a android.intent.action.MANAGE_PERMISSIONS"
                    )
                )
                RemotePackageParser.parseDumpsys(dumpResponse.allOutput, paths, roles)
            }
        }

    private fun saveIdentity(context: Context) {
        val (certificate, privateKey) = KadbCert.get()
        val plainBytes = ByteArrayOutputStream().use { bytes ->
            DataOutputStream(bytes).use { output ->
                output.writeInt(certificate.size)
                output.write(certificate)
                output.writeInt(privateKey.size)
                output.write(privateKey)
            }
            bytes.toByteArray()
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.iv + cipher.doFinal(plainBytes)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(IDENTITY, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .commit()
            .also { check(it) { "Не удалось сохранить ключ сопряжения." } }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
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
}
