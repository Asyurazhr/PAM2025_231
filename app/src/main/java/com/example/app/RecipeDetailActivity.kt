package com.healthcoach.app

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var backButton: ImageView
    private lateinit var imageView: ImageView
    private lateinit var ingredientsRecyclerView: RecyclerView
    private lateinit var stepsRecyclerView: RecyclerView

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_detail)

        // Initialize Views
        backButton = findViewById(R.id.backButton)
        imageView = findViewById(R.id.recipeImage)
        ingredientsRecyclerView = findViewById(R.id.ingredientsRecyclerView)
        stepsRecyclerView = findViewById(R.id.stepsRecyclerView)


        // Back Button
        backButton.setOnClickListener { finish() }

        // Set Nested Scrolling for RecyclerView
        ingredientsRecyclerView.isNestedScrollingEnabled = false
        stepsRecyclerView.isNestedScrollingEnabled = false

        // Fetch Recipe Details
        val recipeName = intent.getStringExtra("RECIPE_NAME")

        if (recipeName != null) {
            fetchRecipeDetails(recipeName)
        } else {
            Toast.makeText(this, "Recipe name is missing!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchRecipeDetails(recipeName: String) {
        db.collection("Menu")
            .document(recipeName)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    Toast.makeText(this, "Document not found", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                // Bahan (array)
                val ingredientsRaw = document.get("Bahan") as? List<*>
                val ingredients = ingredientsRaw?.mapNotNull { it as? String } ?: emptyList()

                ingredientsRecyclerView.layoutManager = LinearLayoutManager(this)
                ingredientsRecyclerView.adapter = TextListAdapter(ingredients)

                val stepsRaw =
                    (document.get("Langkah-langkah") as? List<*>)
                        ?: (document.get("Cara Membuat") as? List<*>)
                        ?: (document.get("Cara Memasak") as? List<*>)
                        ?: emptyList<Any>()

                val steps = stepsRaw.mapNotNull { it as? String }

                stepsRecyclerView.layoutManager = LinearLayoutManager(this)
                stepsRecyclerView.adapter = TextListAdapter(steps)

                if (steps.isEmpty()) {
                    Toast.makeText(this, "Langkah-langkah kosong / field tidak ditemukan.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Error: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
