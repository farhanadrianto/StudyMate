package com.studymate.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.studymate.app.databinding.ActivityAddBinding
import com.studymate.app.model.Task
import com.studymate.app.storage.FirestoreTaskStorage
import java.text.SimpleDateFormat
import java.util.*

class AddEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddBinding

    private var taskToEdit: Task? = null
    private var targetTaskId: Long = -1L

    private var reminderTime: Long = -1L
    private var deadlineTime: Long = -1L

    private val dateFormat =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    private lateinit var username: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val currentUser = FirebaseAuth.getInstance().currentUser

        username = currentUser?.email ?: run {
            finish()
            return
        }

        targetTaskId = intent.getLongExtra("TASK_ID", -1L)

        // MODE EDIT
        if (targetTaskId != -1L) {

            FirestoreTaskStorage.getTaskById(
                targetTaskId,
                onSuccess = { task ->

                    taskToEdit = task

                    if (task != null) {

                        binding.judulPage.text = "Edit Tugas"
                        binding.btnSimpan.text = "Update"

                        binding.judul.setText(task.judul)
                        binding.deskripsi.setText(task.deskripsi)

                        reminderTime = task.reminder
                        deadlineTime = task.deadline

                        updateReminderDisplay()
                        updateDeadlineDisplay()
                    }
                },
                onError = { e ->

                    android.util.Log.e(
                        "FIRESTORE_DEBUG",
                        "Gagal load task: ${e.message}"
                    )
                }
            )
        }

        binding.tvReminder.setOnClickListener {
            pickDateTime {
                reminderTime = it
                updateReminderDisplay()
            }
        }

        binding.tvDeadline.setOnClickListener {
            pickDateTime {
                deadlineTime = it
                updateDeadlineDisplay()
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSimpan.setOnClickListener {

            val judul =
                binding.judul.text.toString().trim()

            val deskripsi =
                binding.deskripsi.text.toString().trim()

            if (
                judul.isEmpty() ||
                reminderTime == -1L ||
                deadlineTime == -1L
            ) {
                Toast.makeText(
                    this,
                    "Lengkapi semua data!",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val finalCreatedTime =
                taskToEdit?.createdTime
                    ?: System.currentTimeMillis()

            val newTask = Task(
                judul = judul,
                deskripsi = deskripsi,
                reminder = reminderTime,
                deadline = deadlineTime,
                createdTime = finalCreatedTime
            )

            FirestoreTaskStorage.saveTask(
                newTask,
                onSuccess = {

                    android.util.Log.d(
                        "FIRESTORE_DEBUG",
                        "Task berhasil disimpan"
                    )

                    val taskId =
                        (finalCreatedTime % Int.MAX_VALUE).toInt()

                    ReminderHelper.setReminder(
                        this,
                        taskId,
                        judul,
                        deskripsi,
                        reminderTime
                    )

                    Toast.makeText(
                        this,
                        "Berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                },
                onError = { e ->

                    Toast.makeText(
                        this,
                        "Gagal simpan: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }
    }

    private fun pickDateTime(
        callback: (Long) -> Unit
    ) {

        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->

                val dateCalendar =
                    Calendar.getInstance()

                dateCalendar.set(
                    year,
                    month,
                    dayOfMonth
                )

                TimePickerDialog(
                    this,
                    { _, hour, minute ->

                        dateCalendar.set(
                            Calendar.HOUR_OF_DAY,
                            hour
                        )

                        dateCalendar.set(
                            Calendar.MINUTE,
                            minute
                        )

                        dateCalendar.set(
                            Calendar.SECOND,
                            0
                        )

                        dateCalendar.set(
                            Calendar.MILLISECOND,
                            0
                        )

                        callback(
                            dateCalendar.timeInMillis
                        )
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateReminderDisplay() {
        if (reminderTime != -1L) {
            binding.tvReminder.setText(
                dateFormat.format(
                    Date(reminderTime)
                )
            )
        }
    }

    private fun updateDeadlineDisplay() {
        if (deadlineTime != -1L) {
            binding.tvDeadline.setText(
                dateFormat.format(
                    Date(deadlineTime)
                )
            )
        }
    }
}