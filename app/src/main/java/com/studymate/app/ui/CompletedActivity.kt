package com.studymate.app.ui

import android.os.Bundle
import com.google.firebase.auth.FirebaseAuth
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.widget.addTextChangedListener
import com.studymate.app.databinding.ActivityDeadlineBinding
import com.studymate.app.databinding.ActivityCompletedBinding
import com.studymate.app.model.Task
import com.studymate.app.storage.FirestoreTaskStorage
import com.studymate.app.ui.adapter.DeadlineAdapter
import com.studymate.app.ui.adapter.CompletedAdapter

class CompletedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCompletedBinding
    private lateinit var adapter: CompletedAdapter
    private var allTasks = listOf<Task>()
    private lateinit var username: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCompletedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val currentUser = FirebaseAuth.getInstance().currentUser

        username = currentUser?.email ?: run {
            finish()
            return
        }

        adapter = CompletedAdapter(mutableListOf())

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        FirestoreTaskStorage.loadTasks(
            onSuccess = { loadedTasks ->

                allTasks = loadedTasks
                    .filter { task ->
                        task.deadline < System.currentTimeMillis()
                    }
                    .sortedByDescending {
                        it.deadline
                    }

                adapter.update(allTasks.toMutableList())
                adapter.update(allTasks.toMutableList())

                if (allTasks.isEmpty()) {
                    binding.tvEmpty.visibility = android.view.View.VISIBLE
                    binding.recyclerView.visibility = android.view.View.GONE
                } else {
                    binding.tvEmpty.visibility = android.view.View.GONE
                    binding.recyclerView.visibility = android.view.View.VISIBLE
                }
            },
            onError = {
            }
        )



        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}