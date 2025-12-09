package com.example.android_tv_frontend.data

import android.content.Context
import android.content.SharedPreferences
import com.example.android_tv_frontend.model.Note

/**
 * Repository for managing Note entities with simple SharedPreferences persistence.
 * Stores the entire collection as a JSON-like string for simplicity.
 */
class NotesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var cache: MutableList<Note> = loadNotes().toMutableList()

    // PUBLIC_INTERFACE
    fun getNotes(): List<Note> {
        return cache.sortedByDescending { it.updatedAt }
    }

    // PUBLIC_INTERFACE
    fun getNote(id: String): Note? = cache.firstOrNull { it.id == id }

    // PUBLIC_INTERFACE
    fun addNote(title: String, content: String): Note {
        val note = Note(title = title, content = content)
        cache.add(0, note)
        persist()
        return note
    }

    // PUBLIC_INTERFACE
    fun updateNote(id: String, title: String, content: String): Note? {
        val idx = cache.indexOfFirst { it.id == id }
        if (idx == -1) return null
        val n = cache[idx]
        n.title = title
        n.content = content
        n.updatedAt = System.currentTimeMillis()
        cache[idx] = n
        persist()
        return n
    }

    // PUBLIC_INTERFACE
    fun deleteNote(id: String): Boolean {
        val removed = cache.removeAll { it.id == id }
        if (removed) persist()
        return removed
    }

    private fun persist() {
        val encoded = JsonUtil.encodeNotes(cache)
        prefs.edit().putString(KEY_NOTES, encoded).apply()
    }

    private fun loadNotes(): List<Note> {
        val stored = prefs.getString(KEY_NOTES, null)
        if (!stored.isNullOrBlank()) {
            return try {
                JsonUtil.decodeNotes(stored)
            } catch (_: Exception) {
                emptyList()
            }
        }
        // Seed data for first launch to make UI testable
        val seed = listOf(
            Note(title = "Welcome to Ocean Notes", content = "Use the + button to add a new note.\nSelect a note to view, then press the menu to edit or delete."),
            Note(title = "TV Navigation", content = "Use the D-pad to move focus. Press OK to select. Press Back to return."),
            Note(title = "Tips", content = "Titles should be concise.\nContent supports multiple lines.")
        )
        prefs.edit().putString(KEY_NOTES, JsonUtil.encodeNotes(seed)).apply()
        return seed
    }

    companion object {
        private const val PREFS_NAME = "notes_prefs"
        private const val KEY_NOTES = "notes_json"
    }
}
