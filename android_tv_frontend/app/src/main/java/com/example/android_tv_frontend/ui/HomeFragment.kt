package com.example.android_tv_frontend.ui

import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.android_tv_frontend.R
import com.example.android_tv_frontend.model.Note
import com.example.android_tv_frontend.viewmodel.NotesViewModel

/**
 * Home screen listing notes with TV-focused grid and an Add button.
 */
class HomeFragment : Fragment() {

    private val viewModel: NotesViewModel by activityViewModels()
    private lateinit var list: RecyclerView
    private lateinit var addButton: ImageButton
    private lateinit var adapter: NotesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        list = view.findViewById(R.id.notes_list)
        addButton = view.findViewById(R.id.add_button)

        adapter = NotesAdapter(emptyList()) { note ->
            openDetail(note)
        }

        // 4 columns to fit TV landscape, adjustable via dimens if needed
        list.layoutManager = GridLayoutManager(requireContext(), 4, RecyclerView.VERTICAL, false)
        list.adapter = adapter

        addButton.setOnClickListener { openEditor(null) }
        addButton.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN &&
                (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)
            ) {
                openEditor(null)
                true
            } else false
        }

        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.submitList(notes)
            if (notes.isEmpty()) {
                // no-op, seed data should exist
            }
        }

        // Request initial focus to the add button for a clear entry point
        addButton.requestFocus()
    }

    private fun openDetail(note: Note) {
        parentFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.fade_in, R.anim.fade_out,
                R.anim.fade_in, R.anim.fade_out
            )
            .replace(R.id.fragment_container, NoteDetailFragment.newInstance(note.id))
            .addToBackStack("detail")
            .commit()
    }

    private fun openEditor(noteId: String?) {
        parentFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.fade_in, R.anim.fade_out,
                R.anim.fade_in, R.anim.fade_out
            )
            .replace(R.id.fragment_container, NoteEditorFragment.newInstance(noteId))
            .addToBackStack("editor")
            .commit()
    }
}
