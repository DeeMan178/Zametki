package com.deeman178.zametki

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.deeman178.zametki.databinding.ActivityNoteEditBinding

class NoteEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NOTE_ID = "note_id"
    }

    private lateinit var binding: ActivityNoteEditBinding
    private var noteId: String? = null
    private var createdAt: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        noteId = intent.getStringExtra(EXTRA_NOTE_ID)
        val existing = noteId?.let { id ->
            NotesRepository.load(this).find { it.id == id }
        }

        if (existing != null) {
            binding.titleInput.setText(existing.title)
            binding.textInput.setText(existing.text)
            createdAt = existing.createdAt
            supportActionBar?.title = getString(R.string.edit_note)
        } else {
            createdAt = System.currentTimeMillis()
            supportActionBar?.title = getString(R.string.new_note)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_edit, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_save -> {
            saveNote()
            true
        }

        else -> super.onOptionsItemSelected(item)
    }

    private fun saveNote() {
        val title = binding.titleInput.text?.toString()?.trim().orEmpty()
        val text = binding.textInput.text?.toString()?.trim().orEmpty()

        // Пустая заметка не сохраняется
        if (title.isEmpty() && text.isEmpty()) {
            finish()
            return
        }

        val notes = NotesRepository.load(this)
        val id = noteId ?: NotesRepository.newId().also { noteId = it }
        val note = Note(
            id = id,
            title = title,
            text = text,
            createdAt = createdAt,
            updatedAt = System.currentTimeMillis()
        )
        val index = notes.indexOfFirst { it.id == id }
        if (index >= 0) {
            notes[index] = note
        } else {
            notes.add(note)
        }
        NotesRepository.save(this, notes)
        finish()
    }
}
