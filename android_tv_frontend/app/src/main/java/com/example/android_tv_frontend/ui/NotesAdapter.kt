package com.example.android_tv_frontend.ui

import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.android_tv_frontend.R
import com.example.android_tv_frontend.model.Note

/**
 * Adapter for displaying notes in a TV-friendly RecyclerView with focus states.
 */
class NotesAdapter(
    private var items: List<Note>,
    private val onClick: (Note) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteVH>() {

    fun submitList(newItems: List<Note>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_note_card, parent, false)
        return NoteVH(v)
    }

    override fun onBindViewHolder(holder: NoteVH, position: Int) {
        val note = items[position]
        holder.bind(note)
        holder.itemView.setOnClickListener { onClick(note) }
        holder.itemView.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN &&
                (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)
            ) {
                onClick(note)
                true
            } else {
                false
            }
        }
    }

    override fun getItemCount(): Int = items.size

    class NoteVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card: CardView = itemView.findViewById(R.id.note_card)
        private val title: TextView = itemView.findViewById(R.id.note_title)
        private val preview: TextView = itemView.findViewById(R.id.note_preview)

        fun bind(note: Note) {
            title.text = note.title.ifBlank { "(Untitled)" }
            val content = note.content.replace("\n", " ")
            preview.text = if (content.length > 120) content.substring(0, 120) + "…" else content
            // Focus handling visual style handled by selector background on card
            card.isFocusable = true
            card.isFocusableInTouchMode = true
        }
    }
}
