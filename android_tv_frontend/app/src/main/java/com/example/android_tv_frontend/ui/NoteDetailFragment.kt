package com.example.android_tv_frontend.ui

import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.android_tv_frontend.R
import com.example.android_tv_frontend.viewmodel.NotesViewModel

/**
 * Displays a single note with Edit/Delete options.
 */
class NoteDetailFragment : Fragment() {

    private val viewModel: NotesViewModel by activityViewModels()

    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        noteId = arguments?.getString(ARG_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_note_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val title: TextView = view.findViewById(R.id.detail_title)
        val content: TextView = view.findViewById(R.id.detail_content)
        val edit: ImageButton = view.findViewById(R.id.detail_edit)
        val delete: ImageButton = view.findViewById(R.id.detail_delete)

        val n = noteId?.let { viewModel.get(it) }
        title.text = n?.title ?: getString(R.string.untitled)
        content.text = n?.content ?: ""

        edit.setOnClickListener {
            openEditor()
        }
        edit.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN &&
                (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)
            ) {
                openEditor(); true
            } else false
        }

        delete.setOnClickListener {
            n?.id?.let { id ->
                viewModel.remove(id)
                parentFragmentManager.popBackStack()
            }
        }
        delete.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN &&
                (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)
            ) {
                n?.id?.let { id ->
                    viewModel.remove(id)
                    parentFragmentManager.popBackStack()
                }
                true
            } else false
        }

        // default focus on edit
        edit.requestFocus()
    }

    private fun openEditor() {
        parentFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.fade_in, R.anim.fade_out,
                R.anim.fade_in, R.anim.fade_out
            )
            .replace(R.id.fragment_container, NoteEditorFragment.newInstance(noteId))
            .addToBackStack("editor")
            .commit()
    }

    companion object {
        private const val ARG_ID = "id"

        // PUBLIC_INTERFACE
        fun newInstance(id: String): NoteDetailFragment {
            val f = NoteDetailFragment()
            val b = Bundle()
            b.putString(ARG_ID, id)
            f.arguments = b
            return f
        }
    }
}
