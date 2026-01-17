package com.healthcoach.app

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.round

class KalkulatorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_kalkulator)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.KalkulatorBMI)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etHeight = findViewById<EditText>(R.id.etHeight)
        val etWeight = findViewById<EditText>(R.id.etWeight)
        val etAge = findViewById<EditText>(R.id.etAge)
        val rgGender = findViewById<RadioGroup>(R.id.rgGender)
        val btnCalculate = findViewById<Button>(R.id.btnCalculate)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val backButton = findViewById<ImageView>(R.id.backButton)

        backButton.setOnClickListener { finish() }

        btnCalculate.setOnClickListener {
            val heightText = etHeight.text.toString().trim()
            val weightText = etWeight.text.toString().trim()
            val ageText = etAge.text.toString().trim()
            val selectedGenderId = rgGender.checkedRadioButtonId

            // Validasi input
            if (heightText.isEmpty() || weightText.isEmpty() || ageText.isEmpty() || selectedGenderId == -1) {
                tvResult.text = "Mohon isi semua field dan pilih gender."
                return@setOnClickListener
            }

            val heightCm = heightText.toDoubleOrNull()
            val weightKg = weightText.toDoubleOrNull()
            val age = ageText.toIntOrNull()

            if (heightCm == null || weightKg == null || age == null) {
                tvResult.text = "Input tidak valid."
                return@setOnClickListener
            }
            if (heightCm <= 0 || weightKg <= 0 || age <= 0) {
                tvResult.text = "Nilai harus lebih dari 0."
                return@setOnClickListener
            }

            val gender = when (selectedGenderId) {
                R.id.rbMale -> "Laki-Laki"
                R.id.rbFemale -> "Perempuan"
                else -> "Tidak diketahui"
            }

            val heightM = heightCm / 100.0
            val bmi = weightKg / (heightM * heightM)
            val bmiRounded = round(bmi * 100) / 100

            val category = when {
                bmi < 18.5 -> "Kurus"
                bmi < 25.0 -> "Normal"
                bmi < 30.0 -> "Berlebih"
                else -> "Obesitas"
            }

            val warningText = when (category) {
                "Kurus" -> "Berat badan kurang"
                "Normal" -> "Berat badan normal"
                "Berlebih" -> "Berat badan berlebih"
                else -> "Obesitas"
            }

            tvResult.text =
                "BMI: $bmiRounded\nGender: $gender\nUsia: $age tahun\nKategori: $category\nKeterangan: $warningText"
        }
    }
}
