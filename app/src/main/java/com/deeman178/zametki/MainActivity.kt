package com.deeman178.zametki

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.deeman178.zametki.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: NotesAdapter
    private var allNotes: MutableList<Note> = mutableListOf()
    private var query: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        adapter = NotesAdapter(
            onNoteClick = { note -> openEditor(note.id) },
            onDeleteClick = { note -> deleteNote(note) }
        )
        binding.list.layoutManager = LinearLayoutManager(this)
        binding.list.adapter = adapter

        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                applyFilter()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.fab.setOnClickListener { openEditor(noteId = null) }
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        allNotes = NotesRepository.load(this)
        applyFilter()
    }

    private fun applyFilter() {
        val filtered = if (query.isBlank()) {
            allNotes
        } else {
            allNotes.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.text.contains(query, ignoreCase = true)
            }
        }
        adapter.submitList(filtered)
        val isEmpty = filtered.isEmpty()
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.list.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun openEditor(noteId: String?) {
        val intent = Intent(this, NoteEditActivity::class.java)
        if (noteId != null) {
            intent.putExtra(NoteEditActivity.EXTRA_NOTE_ID, noteId)
        }
        startActivity(intent)
    }

    private fun deleteNote(note: Note) {
        val index = allNotes.indexOfFirst { it.id == note.id }
        allNotes.removeAll { it.id == note.id }
        NotesRepository.save(this, allNotes)
        applyFilter()

        Snackbar.make(binding.root, R.string.note_deleted, Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) {
                val position = index.coerceIn(0, allNotes.size)
                allNotes.add(position, note)
                NotesRepository.save(this, allNotes)
                applyFilter()
            }
            .show()
    }
}
