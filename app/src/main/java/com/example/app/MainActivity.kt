package com.healthcoach.app

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var imageButton: ImageButton
    private lateinit var programBulking: LinearLayout
    private lateinit var programDivisitKalori: LinearLayout
    private lateinit var resepMakanan: LinearLayout
    private lateinit var welcomeTextView: TextView
    private lateinit var kalkulatorBMI: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Inisialisasi Firebase
        db = FirebaseFirestore.getInstance()
        firebaseAuth = FirebaseAuth.getInstance()

        // Inisialisasi View
        welcomeTextView = findViewById(R.id.welcomeTextView)
        imageButton = findViewById(R.id.imageButton)
        programBulking = findViewById(R.id.programBulking)
        programDivisitKalori = findViewById(R.id.programDivisitKalori)
        resepMakanan = findViewById(R.id.ResepMakanan)
        kalkulatorBMI = findViewById(R.id.KalkulatorBMI)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set listener untuk tombol
        programBulking.setOnClickListener {
            val intent = Intent(this, DataBulking::class.java)
            startActivity(intent)
        }

        kalkulatorBMI.setOnClickListener{
            val intent = Intent(this,KalkulatorActivity::class.java)
            startActivity(intent)
        }

        programDivisitKalori.setOnClickListener {
            val intent = Intent(this, DailyProgressActivity::class.java)
            startActivity(intent)
        }


        imageButton.setOnClickListener {
            val intent = Intent(this, ProfilUser::class.java)
            startActivity(intent)
        }

        resepMakanan.setOnClickListener {
            val intent = Intent(this, RecipeMenuActivity::class.java)
            startActivity(intent)
        }



        // Muat nama pengguna
        loadUserName()
    }

    private fun loadUserName() {
        val userId = firebaseAuth.currentUser?.uid
        if (userId != null) {
            db.collection("users").document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val username = document.getString("username") ?: "User"
                        welcomeTextView.text = "Hallo $username"
                    } else {
                        welcomeTextView.text = "Hallo"
                    }
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(this, "Gagal memuat nama pengguna: ${exception.message}", Toast.LENGTH_SHORT).show()
                    welcomeTextView.text = "Hallo"
                }
        } else {
            welcomeTextView.text = "Hallo"
        }
    }


}
