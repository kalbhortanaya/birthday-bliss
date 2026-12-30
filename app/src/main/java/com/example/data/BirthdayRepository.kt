package com.example.data

import android.content.Context
import android.net.Uri
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class BirthdayRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(BirthdayConfig::class.java)
    private val configFile: File = File(context.filesDir, "birthday_config.json")
    private val memoriesDir: File = File(context.filesDir, "memories").apply { mkdirs() }

    suspend fun loadConfig(): BirthdayConfig = withContext(Dispatchers.IO) {
        if (!configFile.exists()) return@withContext BirthdayConfig()
        runCatching {
            val raw = configFile.readText(Charsets.UTF_8)
            val parsed = adapter.fromJson(raw)
            if (parsed != null) {
                val safeBalloons = if (parsed.balloonMessages.size == 6) {
                    parsed.balloonMessages
                } else {
                    BirthdayConfig.defaultBalloonMessages
                }
                val validMemories = parsed.memories.filter { mem ->
                    mem.bundledKey != null || (mem.localPath != null && File(mem.localPath).exists())
                }
                parsed.copy(
                    recipientName = parsed.recipientName.ifBlank { "Hritik" },
                    balloonMessages = safeBalloons,
                    memories = validMemories,
                )
            } else {
                BirthdayConfig()
            }
        }.getOrElse { BirthdayConfig() }
    }

    suspend fun saveConfig(config: BirthdayConfig) = withContext(Dispatchers.IO) {
        runCatching {
            val json = adapter.toJson(config)
            configFile.writeText(json, Charsets.UTF_8)
        }
    }

    suspend fun importPhotoToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            if (!memoriesDir.exists()) memoriesDir.mkdirs()
            val outFile = File(memoriesDir, "mem_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null
            if (outFile.length() > 0L) outFile.absolutePath else {
                outFile.delete()
                null
            }
        }.getOrNull()
    }

    suspend fun deleteLocalPhoto(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path)
            if (file.canonicalPath.startsWith(memoriesDir.canonicalPath) && file.exists()) {
                file.delete()
            }
        }
    }
}
