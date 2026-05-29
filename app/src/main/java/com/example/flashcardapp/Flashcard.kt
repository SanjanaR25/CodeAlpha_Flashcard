package com.example.flashcardapp

data class Flashcard (
    val id: Long = System.currentTimeMillis(),
    val question: String,
    val answer: String,
)