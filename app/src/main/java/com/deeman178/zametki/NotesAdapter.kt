package com.deeman178.zametki

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.deeman178.zametki.databinding.ItemNoteBinding
import java.text.DateFormat
import java.util.Date

class NotesAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : ListAdapter<Note, NotesAdapter.Holder>(DiffCallback) {

    object DiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean =
            oldItem == newItem
    }

    class Holder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val note = getItem(position)
        val context = holder.binding.root.context

        holder.binding.title.text = note.title.ifBlank { context.getString(R.string.untitled) }
        holder.binding.preview.text = note.text.ifBlank { context.getString(R.string.empty_note) }
        holder.binding.date.text = DateFormat
            .getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(note.updatedAt))

        holder.binding.root.setOnClickListener { onNoteClick(note) }
        holder.binding.deleteButton.setOnClickListener { onDeleteClick(note) }
    }
}
