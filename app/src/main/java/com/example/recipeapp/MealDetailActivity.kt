package com.example.recipeapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.recipeapp.databinding.ActivityMealDetailBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MealDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMealDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMealDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mealId = intent.getStringExtra("meal_Id") ?: return

        ApiClient.mealApi.getMealById(mealId).enqueue(object : Callback<MealResponse> {
            override fun onResponse(call: Call<MealResponse>, response: Response<MealResponse>) {
                val meal = response.body()?.meals?.firstOrNull()
                if (meal != null) {
                    binding.tvMealName.text = meal.strMeal
                    binding.tvInstructions.text = meal.strInstructions
                    Glide.with(this@MealDetailActivity)
                        .load(meal.strMealThumb)
                        .into(binding.ivMealImage)
                }
            }

            override fun onFailure(call: Call<MealResponse>, t: Throwable) {
                Toast.makeText(this@MealDetailActivity, "Error loading meal details", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
