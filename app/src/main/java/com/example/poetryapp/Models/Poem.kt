package com.example.poetryapp.Models

/**
 * Enhanced model for literary works including poems, stories, and articles.
 */
data class Poem(
    val id: Int,
    val type: String,      // Poem, Story, Literature, Writing
    val category: String,  // Patriotic, Nature, Devotional, Social
    val title: String,
    val titleKn: String,
    val content: String,
    val contentKn: String,
    val englishTranslation: String,
    val poet: String,      // Author/Poet name
    val poetKn: String,
    val era: String = "",
    val bhavartha: String, // Essence / Moral
    val bhavarthaKn: String,
    val description: String = "",
    val descriptionKn: String = "",
    val simplifiedKn: String = "", // Simplified Kannada meaning
    val audioFileName: String = "",
    val imageUrl: String = "",
    val wordMeanings: Map<String, String> = emptyMap()
)

/**
 * Detailed information about a poet or author.
 */
data class Poet(
    val name: String,
    val nameKn: String,
    val biography: String,
    val biographyKn: String,
    val famousWorks: List<String>,      // List of notable works
    val contributions: String = "",     // Literary contributions
    val achievements: String = "",      // Awards and achievements
    val imageResName: String = ""       // Placeholder for poet's image
)
