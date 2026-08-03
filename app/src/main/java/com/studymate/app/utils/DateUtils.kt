package com.studymate.app.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    fun format(time: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id"))
        return sdf.format(Date(time))
    }

    fun sisa(deadline: Long): String {
        val diff = deadline - System.currentTimeMillis()

        if (diff <= 0) return "Lewat!"

        val jam = diff / (1000 * 60 * 60)
        val menit = (diff % (1000 * 60 * 60)) / (1000 * 60)

        return "$jam jam $menit menit"
    }
}