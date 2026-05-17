package com.flashcards.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object VocabularyRepository {

    fun load(context: Context): List<Flashcard> {
        val json = context.assets.open("vocabulary.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<Flashcard>>() {}.type
        return Gson().fromJson(json, type)
    }
}
