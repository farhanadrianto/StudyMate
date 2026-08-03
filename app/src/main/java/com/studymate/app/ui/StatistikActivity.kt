package com.studymate.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.studymate.app.databinding.ActivityStatBinding
import com.studymate.app.storage.FirestoreTaskStorage

class StatistikActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val username = FirebaseAuth.getInstance().currentUser?.email ?: run {
            finish()
            return
        }

        FirestoreTaskStorage.loadTasks(
            onSuccess = { tasks ->

                val total = tasks.size
                val now = System.currentTimeMillis()

                val selesai = tasks.count { it.deadline < now }
                val belum = total - selesai
                val progress = if (total > 0) (selesai * 100 / total) else 0

                binding.tvTotal.text = total.toString()
                binding.tvSelesai.text = selesai.toString()
                binding.tvBelum.text = belum.toString()
                binding.tvProgress.text = "$progress%"
            },
            onError = {
            }
        )

        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}