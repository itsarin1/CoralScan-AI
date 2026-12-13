package com.coralscan.ai.data.repository

import android.content.Context
import android.net.Uri
import com.coralscan.ai.data.model.ClassificationResult
import com.coralscan.ai.data.model.CoralClass
import com.coralscan.ai.data.model.HistoryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID

/**
 * Menyimpan riwayat sebagai file JSON di penyimpanan internal app.
 * Foto disalin ke folder history_photos supaya tidak hilang
 * walaupun foto asli di galeri atau kamera dihapus.
 */
class HistoryRepository(context: Context) {

    private val appContext = context.applicationContext
    private val indexFile = File(appContext.filesDir, "history.json")
    private val photoDir = File(appContext.filesDir, "history_photos")
    private val mutex = Mutex()

    /** Riwayat terbaru di urutan paling atas. */
    suspend fun getAll(): List<HistoryEntry> = withContext(Dispatchers.IO) {
        mutex.withLock { readAll() }
    }

    suspend fun save(photo: Uri, result: ClassificationResult): HistoryEntry =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                photoDir.mkdirs()
                val entries = readAll()
                val id = UUID.randomUUID().toString()
                val target = File(photoDir, "$id.jpg")

                try {
                    val input = appContext.contentResolver.openInputStream(photo)
                        ?: throw IOException("Foto tidak dapat dibaca")
                    input.use { src ->
                        target.outputStream().use { out -> src.copyTo(out) }
                    }
                } catch (e: Exception) {
                    target.delete()
                    throw e
                }

                val entry = HistoryEntry(
                    id = id,
                    fileName = nextFileName(entries),
                    photoPath = target.absolutePath,
                    result = result,
                    timestamp = System.currentTimeMillis()
                )
                writeAll(listOf(entry) + entries)
                entry
            }
        }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val entries = readAll()
            entries.firstOrNull { it.id == id }?.let { File(it.photoPath).delete() }
            writeAll(entries.filterNot { it.id == id })
        }
    }

    // ---------- internal ----------

    private fun nextFileName(entries: List<HistoryEntry>): String {
        val regex = Regex("""karang_(\d+)\.jpg""")
        val max = entries.mapNotNull {
            regex.matchEntire(it.fileName)?.groupValues?.get(1)?.toIntOrNull()
        }.maxOrNull() ?: 0
        return "karang_%03d.jpg".format(max + 1)
    }

    private fun readAll(): List<HistoryEntry> {
        if (!indexFile.exists()) return emptyList()
        return try {
            val array = JSONArray(indexFile.readText())
            (0 until array.length()).map { fromJson(array.getJSONObject(it)) }
        } catch (e: JSONException) {
            emptyList()
        }
    }

    private fun writeAll(entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.forEach { array.put(toJson(it)) }
        val tmp = File(appContext.filesDir, "history.json.tmp")
        tmp.writeText(array.toString())
        if (!tmp.renameTo(indexFile)) {
            indexFile.writeText(array.toString())
            tmp.delete()
        }
    }

    private fun toJson(e: HistoryEntry): JSONObject {
        val scores = JSONObject()
        e.result.scores.forEach { (cls, value) -> scores.put(cls.name, value.toDouble()) }
        return JSONObject()
            .put("id", e.id)
            .put("fileName", e.fileName)
            .put("photoPath", e.photoPath)
            .put("timestamp", e.timestamp)
            .put("label", e.result.label.name)
            .put("scores", scores)
    }

    private fun fromJson(o: JSONObject): HistoryEntry {
        val scoresJson = o.getJSONObject("scores")
        val scores = CoralClass.entries
            .filter { scoresJson.has(it.name) }
            .associateWith { scoresJson.getDouble(it.name).toFloat() }
        return HistoryEntry(
            id = o.getString("id"),
            fileName = o.getString("fileName"),
            photoPath = o.getString("photoPath"),
            result = ClassificationResult(CoralClass.valueOf(o.getString("label")), scores),
            timestamp = o.getLong("timestamp")
        )
    }
}