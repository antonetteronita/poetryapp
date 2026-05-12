package com.example.poetryapp.Data

import android.content.Context
import com.example.poetryapp.Models.Poem
import com.example.poetryapp.Models.Poet
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*
import kotlin.random.Random

class PoemRepository(private val context: Context) {
    private val gson = Gson()

    fun getPoems(): List<Poem> {
        return try {
            val jsonString = context.assets.open("poems.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<Poem>>() {}.type
            gson.fromJson(jsonString, listType)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getPoemById(id: Int): Poem? {
        return getPoems().find { it.id == id }
    }

    fun getPoemOfTheDay(): Poem? {
        val poems = getPoems()
        if (poems.isEmpty()) return null
        
        val calendar = Calendar.getInstance()
        val seed = calendar.get(Calendar.YEAR) * 10000 + 
                   (calendar.get(Calendar.MONTH) + 1) * 100 + 
                   calendar.get(Calendar.DAY_OF_MONTH)
        
        val random = Random(seed.toLong())
        return poems[random.nextInt(poems.size)]
    }

    fun getPoets(): List<Poet> {
        return try {
            val jsonString = context.assets.open("poets.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<Poet>>() {}.type
            gson.fromJson(jsonString, listType)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getPoetByName(name: String): Poet? {
        return getPoets().find { it.name == name }
    }

    fun getPoemsByPoet(poetName: String): List<Poem> {
        return getPoems().filter { it.poet == poetName }
    }
}
