package com.example.flashcardapp

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class FlashcardManager(context: Context) {

    private val prefs = context.getSharedPreferences("flashcard_prefs", Context.MODE_PRIVATE)
    private val gson  = Gson()

    private val defaults = listOf(
        Flashcard(question = "What is the powerhouse of the cell?",
            answer   = "The Mitochondria"),
        Flashcard(question = "What does CPU stand for?",
            answer   = "Central Processing Unit"),
        Flashcard(question = "What is 2 + 2?",
            answer   = "4 — easy one to start!")
    )

    fun getAll(): MutableList<Flashcard> {
        val json = prefs.getString("cards", null)
            ?: return defaults.toMutableList()
        val type = object : TypeToken<MutableList<Flashcard>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun save(cards: List<Flashcard>) {
        prefs.edit().putString("cards", gson.toJson(cards)).apply()
    }

    fun add(cards: MutableList<Flashcard>, card: Flashcard): MutableList<Flashcard> {
        cards.add(card); save(cards); return cards
    }

    fun update(cards: MutableList<Flashcard>, index: Int, updated: Flashcard): MutableList<Flashcard> {
        cards[index] = updated; save(cards); return cards
    }

    fun delete(cards: MutableList<Flashcard>, index: Int): MutableList<Flashcard> {
        cards.removeAt(index); save(cards); return cards
    }
}