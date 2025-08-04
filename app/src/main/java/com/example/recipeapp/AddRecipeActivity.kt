package com.example.recipeapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.recipeapp.databinding.ActivityAddRecipeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class AddRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddRecipeBinding
    private lateinit var dbRef: DatabaseReference
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbRef = FirebaseDatabase.getInstance().getReference("recipes")

        binding.btnSave.setOnClickListener {
            saveRecipe()
        }
    }

    private fun saveRecipe() {
        val name = binding.etRecipeName.text.toString().trim()
        val category = binding.etCategory.text.toString().trim()
        val ingredientsText = binding.etIngredients.text.toString().trim()

        if (name.isEmpty() || category.isEmpty() || ingredientsText.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Convert comma-separated ingredients into a list
        val ingredientsList = ingredientsText.split(",").map { it.trim() }

        val recipeId = dbRef.push().key!!
        val userId = auth.currentUser?.uid ?: return

        val recipe = Recipe(recipeId, userId, name, category, ingredientsList)

        dbRef.child(userId).child(recipeId).setValue(recipe)
            .addOnSuccessListener {
                Toast.makeText(this, "Recipe saved!", Toast.LENGTH_SHORT).show()
                binding.etRecipeName.text.clear()
                binding.etCategory.text.clear()
                binding.etIngredients.text.clear()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show()
            }
    }
}