package com.example.flashcardapp

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import android.widget.*

class AddEditDialog(
    context: Context,
    private val existingCard: Flashcard? = null,
    private val onSave: (question: String, answer: String) -> Unit
) : Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_add_edit)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.90).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val tvTitle = findViewById<TextView>(R.id.tvDialogTitle)
        val etQuestion = findViewById<EditText>(R.id.etQuestion)
        val etAnswer = findViewById<EditText>(R.id.etAnswer)
        val btnSave = findViewById<Button>(R.id.btnDialogSave)
        val btnCancel = findViewById<Button>(R.id.btnDialogCancel)

        existingCard?.let {
            tvTitle.text = "Edit Card"
            etQuestion.setText(it.question)
            etAnswer.setText(it.answer)
            btnSave.text = "Update"
        }

        btnSave.setOnClickListener {
            val q = etQuestion.text.toString().trim()
            val a = etAnswer.text.toString().trim()
            when {
                q.isEmpty() -> etQuestion.error = "Please enter a question"
                a.isEmpty() -> etAnswer.error = "Please enter an answer"
                else -> {
                    onSave(q, a); dismiss()
                }
            }
        }
        btnCancel.setOnClickListener { dismiss() }
    }
}