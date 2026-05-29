package com.example.flashcardapp

import android.animation.AnimatorInflater
import android.animation.AnimatorSet
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class MainActivity : AppCompatActivity() {

    private lateinit var cardFront     : CardView
    private lateinit var cardBack      : CardView
    private lateinit var tvQuestion    : TextView
    private lateinit var tvAnswer      : TextView
    private lateinit var tvCounter     : TextView
    private lateinit var progressBar   : ProgressBar
    private lateinit var btnShowAnswer : Button
    private lateinit var btnPrev       : Button
    private lateinit var btnNext       : Button
    private lateinit var btnAdd        : Button
    private lateinit var btnEdit       : Button
    private lateinit var btnDelete     : Button

    private lateinit var manager       : FlashcardManager
    private var cards                  = mutableListOf<Flashcard>()
    private var currentIndex           = 0
    private var isFrontVisible         = true

    private lateinit var frontOutAnim  : AnimatorSet
    private lateinit var backInAnim    : AnimatorSet
    private lateinit var backOutAnim   : AnimatorSet
    private lateinit var frontInAnim   : AnimatorSet

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindViews()
        setupAnimations()
        manager = FlashcardManager(this)
        cards   = manager.getAll()
        setupClickListeners()
        renderCard()
    }

    private fun bindViews() {
        cardFront     = findViewById(R.id.cardFront)
        cardBack      = findViewById(R.id.cardBack)
        tvQuestion    = findViewById(R.id.tvQuestion)
        tvAnswer      = findViewById(R.id.tvAnswer)
        tvCounter     = findViewById(R.id.tvCounter)
        progressBar   = findViewById(R.id.progressBar)
        btnShowAnswer = findViewById(R.id.btnShowAnswer)
        btnPrev       = findViewById(R.id.btnPrev)
        btnNext       = findViewById(R.id.btnNext)
        btnAdd        = findViewById(R.id.btnAdd)
        btnEdit       = findViewById(R.id.btnEdit)
        btnDelete     = findViewById(R.id.btnDelete)
    }

    private fun setupAnimations() {
        val scale = applicationContext.resources.displayMetrics.density
        cardFront.cameraDistance = 8000 * scale
        cardBack.cameraDistance  = 8000 * scale
        frontOutAnim = AnimatorInflater.loadAnimator(this, R.anim.front_out) as AnimatorSet
        backInAnim   = AnimatorInflater.loadAnimator(this, R.anim.back_in)   as AnimatorSet
        backOutAnim  = AnimatorInflater.loadAnimator(this, R.anim.back_out)  as AnimatorSet
        frontInAnim  = AnimatorInflater.loadAnimator(this, R.anim.front_in)  as AnimatorSet
    }

    private fun setupClickListeners() {
        cardFront.setOnClickListener { flipCard() }
        cardBack.setOnClickListener  { flipCard() }
        btnShowAnswer.setOnClickListener { flipCard() }

        btnPrev.setOnClickListener {
            if (currentIndex > 0) { currentIndex--; renderCard() }
        }
        btnNext.setOnClickListener {
            if (currentIndex < cards.lastIndex) { currentIndex++; renderCard() }
        }

        btnAdd.setOnClickListener {
            AddEditDialog(this) { q, a ->
                cards = manager.add(cards, Flashcard(question = q, answer = a))
                currentIndex = cards.lastIndex
                renderCard()
                Toast.makeText(this, "Card added! 🎉", Toast.LENGTH_SHORT).show()
            }.show()
        }

        btnEdit.setOnClickListener {
            if (cards.isEmpty()) return@setOnClickListener
            AddEditDialog(this, cards[currentIndex]) { q, a ->
                cards = manager.update(cards, currentIndex,
                    cards[currentIndex].copy(question = q, answer = a))
                renderCard()
                Toast.makeText(this, "Card updated!", Toast.LENGTH_SHORT).show()
            }.show()
        }

        btnDelete.setOnClickListener {
            if (cards.isEmpty()) return@setOnClickListener
            AlertDialog.Builder(this)
                .setTitle("Delete Card")
                .setMessage("Are you sure you want to delete this card?")
                .setPositiveButton("Delete") { _, _ ->
                    cards = manager.delete(cards, currentIndex)
                    if (currentIndex >= cards.size) currentIndex = maxOf(0, cards.lastIndex)
                    renderCard()
                    Toast.makeText(this, "Card deleted", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null).show()
        }
    }

    private fun renderCard() {
        if (cards.isEmpty()) {
            tvQuestion.text = "No cards yet. Tap ➕ Add!"
            tvAnswer.text   = ""
            tvCounter.text  = "0 / 0"
            progressBar.progress = 0
            return
        }
        showFront()
        val card = cards[currentIndex]
        val pos  = currentIndex + 1
        tvQuestion.text      = card.question
        tvAnswer.text        = card.answer
        tvCounter.text       = "$pos / ${cards.size}"
        progressBar.max      = cards.size
        progressBar.progress = pos
        btnPrev.alpha = if (currentIndex == 0) 0.4f else 1f
        btnNext.alpha = if (currentIndex == cards.lastIndex) 0.4f else 1f
    }

    private fun flipCard() {
        if (isFrontVisible) {
            frontOutAnim.setTarget(cardFront); backInAnim.setTarget(cardBack)
            frontOutAnim.start(); backInAnim.start()
            cardFront.visibility = View.GONE; cardBack.visibility = View.VISIBLE
            btnShowAnswer.text   = "Show Question"; isFrontVisible = false
        } else {
            backOutAnim.setTarget(cardBack); frontInAnim.setTarget(cardFront)
            backOutAnim.start(); frontInAnim.start()
            cardBack.visibility  = View.GONE; cardFront.visibility = View.VISIBLE
            btnShowAnswer.text   = "Show Answer"; isFrontVisible = true
        }
    }

    private fun showFront() {
        cardFront.visibility = View.VISIBLE; cardBack.visibility = View.GONE
        cardFront.rotationY  = 0f; cardBack.rotationY = 0f
        btnShowAnswer.text   = "Show Answer"; isFrontVisible = true
    }
}