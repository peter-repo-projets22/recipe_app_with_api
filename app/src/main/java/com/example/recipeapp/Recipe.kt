package com.example.recipeapp


// stores user input
data class Recipe(
    val recipeId: String? = "",
    val name: String? = "",
    val category: String? = "",
    val category1: String,
    val ingredients: List<String> = listOf()
)
