package com.example.coursework

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.coursework.database.Note
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteAdapter(
    private var notes: List<Note>,
    private val onNoteClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    // Keeps track of selected notes
    private val selectedNotes = mutableSetOf<Note>()

    inner class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleView: TextView = itemView.findViewById(R.id.textTitle)
        private val contentView: TextView = itemView.findViewById(R.id.textContent)
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
        private val timestampView: TextView? = itemView.findViewById(R.id.textTimestamp)

        fun bind(note: Note) {
            titleView.text = note.title
            contentView.text = note.content

            // Parādam datumu/laiku no note.timestamp
            timestampView?.let {
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                it.text = sdf.format(Date(note.timestamp))
            }

            // Atlases stāvoklis
            checkBox.setOnCheckedChangeListener(null)
            checkBox.isChecked = selectedNotes.contains(note)

            // Klikšķis uz kartiņas
            itemView.setOnClickListener { onNoteClick(note) }

            // Atlase caur checkbox
            checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) selectedNotes.add(note) else selectedNotes.remove(note)
            }

            // Ilgais spiediens — ātrai atlasei
            itemView.setOnLongClickListener {
                val nowChecked = !selectedNotes.contains(note)
                if (nowChecked) selectedNotes.add(note) else selectedNotes.remove(note)
                checkBox.isChecked = nowChecked
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(notes[position])
    }

    override fun getItemCount(): Int = notes.size

    fun updateNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }

    fun getSelectedNotes(): List<Note> = selectedNotes.toList()
}