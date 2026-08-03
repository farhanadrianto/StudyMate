package com.studymate.app.storage

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.studymate.app.model.Task

object FirestoreTaskStorage {

    private val db = FirebaseFirestore.getInstance()

    private fun getUserTasksCollection() =
        db.collection("users")
            .document(FirebaseAuth.getInstance().currentUser!!.uid)
            .collection("tasks")

    fun saveTask(
        task: Task,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {

        getUserTasksCollection()
            .document(task.createdTime.toString())
            .set(task)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun loadTasks(
        onSuccess: (MutableList<Task>) -> Unit,
        onError: (Exception) -> Unit
    ) {

        getUserTasksCollection()
            .orderBy("createdTime", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->

                val tasks = mutableListOf<Task>()

                for (document in result) {

                    val task = document.toObject(Task::class.java)
                    tasks.add(task)
                }

                onSuccess(tasks)
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun deleteTask(
        task: Task,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {

        getUserTasksCollection()
            .document(task.createdTime.toString())
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun getTaskById(
        taskId: Long,
        onSuccess: (Task?) -> Unit,
        onError: (Exception) -> Unit
    ) {

        getUserTasksCollection()
            .document(taskId.toString())
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {
                    onSuccess(document.toObject(Task::class.java))
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener {
                onError(it)
            }
    }
}