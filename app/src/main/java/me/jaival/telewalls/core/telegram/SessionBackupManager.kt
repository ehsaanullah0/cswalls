package me.jaival.telewalls.core.telegram

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class SessionBackupData(
    val apiId: Int,
    val apiHash: String,
    val phoneNumber: String?,
    val activeChannelId: Long?,
    val connectedChannelIds: Set<Long>
)

object SessionBackupManager {
    private const val MAGIC_HEADER = "CSWALLS_BACKUP_V1"
    private const val ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH = 16
    private const val IV_LENGTH = 12
    private const val TAG_LENGTH_BITS = 128

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val keyBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }

    private fun findTdLibDbDirs(context: Context): List<File> {
        val candidates = listOf(
            File(context.filesDir, "tdlib_db"),
            File(context.filesDir, "tdlib"),
            File(context.filesDir, "telegram_db"),
            File(context.filesDir, "td")
        )
        return candidates.filter { it.exists() && it.isDirectory }
    }

    suspend fun exportBackup(
        context: Context,
        destinationUri: Uri,
        password: String,
        data: SessionBackupData
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(password.length >= 4) { "Password must be at least 4 characters" }

            val root = JSONObject().apply {
                put("version", 1)
                put("apiId", data.apiId)
                put("apiHash", data.apiHash)
                put("phoneNumber", data.phoneNumber ?: "")
                put("activeChannelId", data.activeChannelId ?: 0L)
                put("connectedChannelIds", JSONArray(data.connectedChannelIds.toList()))
            }

            val filesObj = JSONObject()
            for (dir in findTdLibDbDirs(context)) {
                dir.walkTopDown().filter { it.isFile && it.length() < 15_000_000 }.forEach { file ->
                    val relPath = file.relativeTo(context.filesDir).path
                    val encoded = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                    filesObj.put(relPath, encoded)
                }
            }
            root.put("tdlibFiles", filesObj)

            val plainBytes = root.toString().toByteArray(Charsets.UTF_8)
            val random = SecureRandom()
            val salt = ByteArray(SALT_LENGTH).also { random.nextBytes(it) }
            val iv = ByteArray(IV_LENGTH).also { random.nextBytes(it) }
            val key = deriveKey(password, salt)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
            val encrypted = cipher.doFinal(plainBytes)

            val payload = JSONObject().apply {
                put("header", MAGIC_HEADER)
                put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
                put("data", Base64.encodeToString(encrypted, Base64.NO_WRAP))
            }

            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write(payload.toString().toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Could not open destination file")

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importBackup(
        context: Context,
        sourceUri: Uri,
        password: String
    ): Result<SessionBackupData> = withContext(Dispatchers.IO) {
        try {
            require(password.isNotBlank()) { "Please enter your backup password" }

            val raw = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                input.readBytes().toString(Charsets.UTF_8)
            } ?: error("Could not read backup file")

            if (raw.isBlank()) {
                error("Selected backup file is empty or unreadable")
            }

            val payload = try {
                JSONObject(raw)
            } catch (_: Exception) {
                error("Invalid .cswalls backup file format")
            }
            if (payload.optString("header") != MAGIC_HEADER) {
                error("Invalid .cswalls backup file")
            }

            val salt = Base64.decode(payload.getString("salt"), Base64.NO_WRAP)
            val iv = Base64.decode(payload.getString("iv"), Base64.NO_WRAP)
            val encrypted = Base64.decode(payload.getString("data"), Base64.NO_WRAP)
            val key = deriveKey(password, salt)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
            val plainBytes = cipher.doFinal(encrypted)
            val root = JSONObject(String(plainBytes, Charsets.UTF_8))

            val filesObj = root.optJSONObject("tdlibFiles")
            if (filesObj != null) {
                val keys = filesObj.keys()
                while (keys.hasNext()) {
                    val relPath = keys.next()
                    val target = File(context.filesDir, relPath)
                    target.parentFile?.mkdirs()
                    val bytes = Base64.decode(filesObj.getString(relPath), Base64.NO_WRAP)
                    target.writeBytes(bytes)
                }
            }

            val connectedIds = mutableSetOf<Long>()
            val arr = root.optJSONArray("connectedChannelIds")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    connectedIds.add(arr.getLong(i))
                }
            }
            val activeId = root.optLong("activeChannelId", 0L).takeIf { it != 0L }

            Result.success(
                SessionBackupData(
                    apiId = root.getInt("apiId"),
                    apiHash = root.getString("apiHash"),
                    phoneNumber = root.optString("phoneNumber").ifBlank { null },
                    activeChannelId = activeId,
                    connectedChannelIds = connectedIds
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
