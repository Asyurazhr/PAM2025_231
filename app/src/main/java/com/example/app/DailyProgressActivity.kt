package com.healthcoach.app

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.ListenerRegistration
import java.time.LocalDate

class DailyProgressActivity : AppCompatActivity() {

    private lateinit var rv: RecyclerView
    private lateinit var cardAdd: CardView
    private lateinit var backButton: ImageView

    private val repo = FirestoreDailyProgressRepository()
    private lateinit var adapter: ProgressAdapter
    private var listener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daily_progress)

        // 🔹 Back button (INI YANG SEBELUMNYA BIKIN GA BISA DIKLIK)
        backButton = findViewById(R.id.back_button)
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
            // atau: finish()
        }

        // 🔹 RecyclerView
        rv = findViewById(R.id.rv_progress_list)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = ProgressAdapter(
            onEdit = { showAddEditDialog(existing = it) },
            onDelete = { confirmDelete(it) }
        )
        rv.adapter = adapter

        // 🔹 Add card
        cardAdd = findViewById(R.id.card_add)
        cardAdd.setOnClickListener {
            showAddEditDialog(existing = null)
        }
    }

    override fun onStart() {
        super.onStart()
        listener = repo.listenAll(
            onUpdate = { list ->
                adapter.submitList(list)
            },
            onError = { e ->
                Toast.makeText(this, "Load gagal: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
        listener = null
    }

    // ================== DIALOG ADD / EDIT ==================
    private fun showAddEditDialog(existing: DailyProgressModel?) {
        val view = layoutInflater.inflate(R.layout.dialog_add_progress, null)

        val tvTitle = view.findViewById<TextView>(R.id.tv_dialog_title)
        val etWeight = view.findViewById<EditText>(R.id.et_weight)
        val etFood = view.findViewById<EditText>(R.id.et_food)
        val etActivity = view.findViewById<EditText>(R.id.et_activity)

        val dateKey = existing?.dateKey ?: LocalDate.now().toString()

        tvTitle.text =
            if (existing == null) "Tambah Progress ($dateKey)"
            else "Edit Progress ($dateKey)"

        if (existing != null) {
            etWeight.setText(existing.weightKg?.toString() ?: "")
            etFood.setText(existing.foodNote)
            etActivity.setText(existing.activityNote)
        }

        AlertDialog.Builder(this)
            .setView(view)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val weight = etWeight.text.toString().trim().toDoubleOrNull()
                val food = etFood.text.toString().trim()
                val activity = etActivity.text.toString().trim()

                repo.upsert(
                    dateKey = dateKey,
                    weightKg = weight,
                    foodNote = food,
                    activityNote = activity,
                    onSuccess = {
                        Toast.makeText(this, "Tersimpan ✅", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        Toast.makeText(this, "Gagal simpan: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .show()
    }

    // ================== DELETE ==================
    private fun confirmDelete(item: DailyProgressModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus catatan?")
            .setMessage("Catatan tanggal ${item.dateKey} akan dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                repo.delete(
                    dateKey = item.dateKey,
                    onSuccess = {
                        Toast.makeText(this, "Terhapus ✅", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        Toast.makeText(this, "Gagal hapus: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .show()
    }
}
