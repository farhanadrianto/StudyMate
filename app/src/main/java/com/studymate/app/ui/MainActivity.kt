package com.studymate.app.ui

import android.content.Intent
import com.google.firebase.auth.FirebaseAuth
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.widget.addTextChangedListener
import com.studymate.app.model.Task
import com.studymate.app.databinding.ActivityMainBinding
import com.studymate.app.ui.adapter.TaskAdapter
import android.os.Build
import com.studymate.app.storage.FirestoreTaskStorage


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter
    private var tasks = mutableListOf<Task>()
    private var allTasks = mutableListOf<Task>()  // Untuk search
    private lateinit var username: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Di onCreate, tambahkan:
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        // ✅ BARU: Ambil username dari SharedPreferences
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val email = currentUser.email ?: ""
        val username = email.substringBefore("@")

        binding.tvWelcome.text = "👋 Halo, $username"



        // SORTING: aktif di atas, lewat di bawah
        tasks.sortWith { task1, task2 ->
            val isOverdue1 = task1.deadline < System.currentTimeMillis()
            val isOverdue2 = task2.deadline < System.currentTimeMillis()
            when {
                !isOverdue1 && isOverdue2 -> -1  // aktif di atas, lewat di bawah
                isOverdue1 && !isOverdue2 -> 1
                !isOverdue1 && !isOverdue2 -> task2.createdTime.compareTo(task1.createdTime)  // aktif: baru di atas
                else -> task1.deadline.compareTo(task2.deadline)  // lewat: urutkan deadline
            }
        }

        adapter = TaskAdapter(tasks,
            onDelete = { task ->

                FirestoreTaskStorage.deleteTask(
                    task,
                    onSuccess = {

                        tasks.remove(task)
                        allTasks.remove(task)

                        runOnUiThread {
                            adapter.update(tasks)

                            Toast.makeText(
                                this,
                                "Task berhasil dihapus",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onError = { e ->

                        runOnUiThread {
                            Toast.makeText(
                                this,
                                "Gagal hapus: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
            },
            onEdit = { task ->
                val i = Intent(this, AddEditActivity::class.java)
                i.putExtra("TASK_ID", task.createdTime) // Kirim ID unik (createdTime)
                startActivity(i)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        FirestoreTaskStorage.loadTasks(
            onSuccess = { loadedTasks ->

                android.util.Log.d(
                    "FIRESTORE_DEBUG",
                    "Jumlah task firestore = ${loadedTasks.size}"
                )

                tasks.clear()
                tasks.addAll(loadedTasks)

                allTasks = tasks.toMutableList()

                adapter.update(tasks)
            },
            onError = { e ->

                android.util.Log.e(
                    "FIRESTORE_DEBUG",
                    "Load gagal: ${e.message}"
                )
            }
        )

        // Panggil timer
        adapter.update(tasks)

        // --- SEARCH FUNCTIONALITY ---
        binding.search.addTextChangedListener {
            val keyword = it.toString().lowercase()
            val filtered = allTasks.filter { task ->
                task.judul.lowercase().contains(keyword)
            }.toMutableList()

            // Kirim hasil filter ke adapter
            adapter.update(filtered)
        }
        // ---------------------------

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }

        binding.btnDeadline.setOnClickListener {
            startActivity(Intent(this, DeadlineActivity::class.java))
        }

        binding.btnStat.setOnClickListener {
            startActivity(Intent(this, StatistikActivity::class.java))
        }

        binding.btnSelesai.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    CompletedActivity::class.java
                )
            )
        }

        // ✅ BARU: Click listener untuk button logout
        binding.btnLogout.setOnClickListener {
            logout()
        }
    }

    override fun onResume() {
        super.onResume()

        FirestoreTaskStorage.loadTasks(
            onSuccess = { loadedTasks ->

                tasks.clear()
                tasks.addAll(loadedTasks)

                allTasks = tasks.toMutableList()

                adapter.update(tasks)
            },
            onError = { e ->

                android.util.Log.e(
                    "FIRESTORE_DEBUG",
                    "Load gagal: ${e.message}"
                )
            }
        )
    }

    // ✅ BARU: Method logout
    private fun logout() {
        FirebaseAuth.getInstance().signOut()

        Toast.makeText(this, "Logout berhasil", Toast.LENGTH_SHORT).show()

        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}