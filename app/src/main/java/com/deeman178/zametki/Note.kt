package com.deeman178.zametki

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Единица хранения — простая заметка с заголовком и текстом.
 */
data class Note(
    val id: String,
    val title: String,
    val text: String,
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * Локальное хранилище заметок в виде JSON в SharedPreferences.
 * Заметки всегда отсортированы по времени изменения (новые сверху).
 */
object NotesRepository {

    private const val PREFS_NAME = "notes"
    private const val KEY_NOTES = "notes_json"

    fun load(context: Context): MutableList<Note> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NOTES, null) ?: return mutableListOf()
        return try {
            val array = JSONArray(raw)
            (0 until array.length())
                .map { i ->
                    val obj = array.getJSONObject(i)
                    Note(
                        id = obj.getString("id"),
                        title = obj.optString("title"),
                        text = obj.optString("text"),
                        createdAt = obj.optLong("createdAt"),
                        updatedAt = obj.optLong("updatedAt")
                    )
                }
                .sortedByDescending { it.updatedAt }
                .toMutableList()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun save(context: Context, notes: List<Note>) {
        val array = JSONArray()
        notes.forEach { note ->
            array.put(
                JSONObject().apply {
                    put("id", note.id)
                    put("title", note.title)
                    put("text", note.text)
                    put("createdAt", note.createdAt)
                    put("updatedAt", note.updatedAt)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NOTES, array.toString())
            .apply()
    }

    fun newId(): String = UUID.randomUUID().toString()
}
