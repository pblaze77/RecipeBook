package hr.algebra.recipebook.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import hr.algebra.recipebook.R

private const val ARG_INSTRUCTIONS = "instructions_text"

class InstructionsFragment : Fragment() {
    private var instructionsText: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            instructionsText = it.getString(ARG_INSTRUCTIONS)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_instructions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val textView: TextView = view.findViewById(R.id.textViewInstructionsContent)
        textView.text = instructionsText
    }

    companion object {
        @JvmStatic
        fun newInstance(instructions: String) =
            InstructionsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_INSTRUCTIONS, instructions)
                }
            }
    }
}