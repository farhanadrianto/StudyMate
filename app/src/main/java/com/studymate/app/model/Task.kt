package com.studymate.app.model

data class Task(
    var judul: String = "",
    var deskripsi: String = "",
    var reminder: Long = 0L,
    var deadline: Long = 0L,
    var createdTime: Long = 0L,
    var isCompleted: Boolean = false
)