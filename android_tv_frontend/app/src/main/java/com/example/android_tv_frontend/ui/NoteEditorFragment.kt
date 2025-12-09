package com.example.android_tv_frontend.ui

import android.os.Bundle
import android.text.InputType
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.android_tv_frontend.R
import com.example.android_tv_frontend.viewmodel.NotesViewModel

/**
 * Editor fragment for adding or editing a note.
 */
class NoteEditorFragment : Fragment() {

    private val viewModel: NotesViewModel by activityViewModels()
    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        noteId = arguments?.getString(ARG_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_note_editor, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val title: EditText = view.findViewById(R.id.editor_title)
        val content: EditText = view.findViewById(R.id.editor_content)
        val save: Button = view.findViewById(R.id.editor_save)
        val cancel: Button = view.findViewById(R.id.editor_cancel)

        // TV-friendly IME/action configuration
        title.imeOptions = EditorInfo.IME_ACTION_NEXT
        title.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        content.imeOptions = EditorInfo.IME_ACTION_DONE
        content.inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                InputType.TYPE_TEXT_FLAG_MULTI_LINE

        noteId?.let { id ->
            val n = viewModel.get(id)
            title.setText(n?.title ?: "")
            content.setText(n?.content ?: "")
        }

        fun performSave() {
            val t = title.text?.toString()?.trim().orEmpty()
            val c = content.text?.toString()?.trim().orEmpty()
            if (noteId == null) {
                viewModel.add(t, c)
            } else {
                viewModel.update(noteId!!, t, c)
            }
            parentFragmentManager.popBackStack()
        }

        save.setOnClickListener { performSave() }
        save.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN &&
                (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)
            ) { performSave(); true } else false
        }

        cancel.setOnClickListener { parentFragmentManager.popBackStack() }
        cancel.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN &&
                (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)
            ) { parentFragmentManager.popBackStack(); true } else false
        }

        title.requestFocus()
    }

    companion object {
        private const val ARG_ID = "id"

        // PUBLIC_INTERFACE
        fun newInstance(id: String?): NoteEditorFragment {
            val f = NoteEditorFragment()
            val b = Bundle()
            if (id != null) b.putString(ARG_ID, id)
            f.arguments = b
            return f
        }
    }
}
