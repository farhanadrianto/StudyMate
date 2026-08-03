package com.studymate.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.os.Handler
import android.os.Looper
import androidx.recyclerview.widget.RecyclerView
import com.studymate.app.databinding.ItemDeadlineBinding
import com.studymate.app.model.Task
import com.studymate.app.utils.DateUtils
import java.util.Timer
import kotlin.concurrent.timer
import android.app.AlertDialog

class DeadlineAdapter(private var list: MutableList<Task>, private var allTasks: List<Task> = listOf()) :
    RecyclerView.Adapter<DeadlineAdapter.VH>() {

    private var timerTask: Timer? = null
    private val handler = Handler(Looper.getMainLooper())

    inner class VH(val b: ItemDeadlineBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemDeadlineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = list[position]

        holder.b.judul.text = t.judul
        val sdf = java.text.SimpleDateFormat(
            "dd MMM yy",
            java.util.Locale("id", "ID")
        )

        holder.b.deadline.text = sdf.format(java.util.Date(t.deadline))

        // Update sisa waktu realtime
        updateSisaWaktu(holder, t.deadline)

        holder.b.btnDetail.setOnClickListener {

            AlertDialog.Builder(holder.itemView.context)
                .setTitle(t.judul)
                .setMessage(
                    if (t.deskripsi.isBlank())
                        "Tidak ada deskripsi"
                    else
                        t.deskripsi
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun updateSisaWaktu(holder: VH, deadline: Long) {
        val sisa = deadline - System.currentTimeMillis()

        if (sisa <= 0) {
            holder.b.sisa.text = "Lewat!"
        } else {
            val jam = sisa / (1000 * 60 * 60)
            val menit = (sisa / (1000 * 60)) % 60
            val detik = (sisa / 1000) % 60
            holder.b.sisa.text = "$jam jam $menit menit $detik detik"
        }
    }

    override fun getItemCount() = list.size

    fun update(newList: MutableList<Task>) {
        list = newList
        notifyDataSetChanged()
        startTimer()
    }

    fun setAllTasks(tasks: List<Task>) {
        allTasks = tasks
    }

    // Mulai timer update setiap 1 detik
    private fun startTimer() {
        stopTimer()  // stop timer lama dulu
        timerTask = timer(initialDelay = 1000, period = 1000) {
            handler.post {
                notifyDataSetChanged()  // refresh setiap detik
            }
        }
    }

    // Stop timer saat adapter di-destroy
    private fun stopTimer() {
        timerTask?.cancel()
        timerTask = null
    }

    override fun onViewDetachedFromWindow(holder: VH) {
        super.onViewDetachedFromWindow(holder)
        if (getItemCount() == 0) {
            stopTimer()
        }
    }
}