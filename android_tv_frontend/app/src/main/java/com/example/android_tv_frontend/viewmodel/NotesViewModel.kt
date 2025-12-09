package com.example.android_tv_frontend.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.android_tv_frontend.data.NotesRepository
import com.example.android_tv_frontend.model.Note

/**
 * ViewModel managing the Notes list and operations.
 */
class NotesViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = NotesRepository(app.applicationContext)

    private val _notes = MutableLiveData<List<Note>>(repo.getNotes())
    val notes: LiveData<List<Note>> = _notes

    // PUBLIC_INTERFACE
    fun refresh() {
        _notes.value = repo.getNotes()
    }

    // PUBLIC_INTERFACE
    fun add(title: String, content: String): Note {
        val n = repo.addNote(title, content)
        refresh()
        return n
    }

    // PUBLIC_INTERFACE
    fun update(id: String, title: String, content: String): Note? {
        val n = repo.updateNote(id, title, content)
        refresh()
        return n
    }

    // PUBLIC_INTERFACE
    fun remove(id: String): Boolean {
        val r = repo.deleteNote(id)
        refresh()
        return r
    }

    // PUBLIC_INTERFACE
    fun get(id: String): Note? = repo.getNote(id)
}
