package com.example.recipeapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var adapter: MealAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.mealRecyclerView)
        searchView = findViewById(R.id.searchView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        fetchMealsByCategory("Seafood")

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) {
                    searchMeals(query)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }
        })
    }

    private fun fetchMealsByCategory(category: String) {
        ApiClient.mealApi.getMealsByCategory(category).enqueue(object : Callback<MealResponse> {
            override fun onResponse(call: Call<MealResponse>, response: Response<MealResponse>) {
                if (response.isSuccessful) {
                    val meals = response.body()?.meals ?: emptyList()
                    adapter = MealAdapter(meals) { selectedMeal ->
                        navigateToMealDetail(selectedMeal)
                    }
                    recyclerView.adapter = adapter
                }
            }

            override fun onFailure(call: Call<MealResponse>, t: Throwable) {
                Log.e("MealAPI", "Error: ${t.localizedMessage}")
            }
        })
    }

    private fun searchMeals(query: String) {
        ApiClient.mealApi.searchMeals(query).enqueue(object : Callback<MealResponse> {
            override fun onResponse(call: Call<MealResponse>, response: Response<MealResponse>) {
                if (response.isSuccessful) {
                    val meals = response.body()?.meals ?: emptyList()
                    adapter = MealAdapter(meals) { selectedMeal ->
                        navigateToMealDetail(selectedMeal)
                    }
                    recyclerView.adapter = adapter
                }
            }

            override fun onFailure(call: Call<MealResponse>, t: Throwable) {
                Log.e("SearchMeals", "Search failed: ${t.localizedMessage}")
            }
        })
    }

    private fun navigateToMealDetail(meal: Meal) {
        val intent = Intent(this, MealDetailActivity::class.java)
        intent.putExtra("mealId", meal.idMeal)
        startActivity(intent)
    }
}
