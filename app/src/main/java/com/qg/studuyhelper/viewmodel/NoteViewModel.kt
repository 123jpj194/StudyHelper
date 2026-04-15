package com.qg.studuyhelper.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qg.studuyhelper.data.AppDatabase
import com.qg.studuyhelper.data.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * 笔记ViewModel
 */
class NoteViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val noteDao = database.noteDao()
    
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    
    fun insertNote(note: Note, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                noteDao.insertNote(note)
                callback(true)
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
    
    fun updateNote(note: Note, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val updatedNote = note.copy(updatedAt = System.currentTimeMillis())
                noteDao.updateNote(updatedNote)
                callback(true)
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
    
    fun deleteNote(note: Note, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                noteDao.deleteNote(note)
                callback(true)
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
    
    fun deleteNotesByIds(ids: List<Int>, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                noteDao.deleteNotesByIds(ids)
                callback(true)
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
    
    suspend fun getNoteById(id: Int): Note? {
        return try {
            noteDao.getNoteById(id)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
