package com.studymate.app.ui

import android.os.Bundle
import com.google.firebase.auth.FirebaseAuth
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.widget.addTextChangedListener
import com.studymate.app.databinding.ActivityDeadlineBinding
import com.studymate.app.storage.FirestoreTaskStorage
import com.studymate.app.ui.adapter.DeadlineAdapter

class DeadlineActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDeadlineBinding
    private lateinit var adapter: DeadlineAdapter
    private var allTasks = listOf<com.studymate.app.model.Task>()
    private lateinit var username: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeadlineBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val currentUser = FirebaseAuth.getInstance().currentUser

        username = currentUser?.email ?: run {
            finish()
            return
        }

        adapter = DeadlineAdapter(mutableListOf())

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        FirestoreTaskStorage.loadTasks(
            onSuccess = { loadedTasks ->

                val activeTasks = loadedTasks.filter {
                    it.deadline > System.currentTimeMillis()
                }

                allTasks = activeTasks.sortedWith { task1, task2 ->
                    task1.deadline.compareTo(task2.deadline)
                }

                adapter.setAllTasks(allTasks)
                adapter.update(allTasks.toMutableList())

                adapter.setAllTasks(allTasks)
                adapter.update(allTasks.toMutableList())
            },
            onError = {
            }
        )

        binding.search.addTextChangedListener {
            val keyword = it.toString().lowercase()

            val filtered = if (keyword.isEmpty()) {
                allTasks
            } else {
                allTasks.filter { task ->
                    task.judul.lowercase().contains(keyword)
                }
            }

            adapter.update(filtered.toMutableList())
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}