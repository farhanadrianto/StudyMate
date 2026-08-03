package com.studymate.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.os.Handler
import android.os.Looper
import androidx.recyclerview.widget.RecyclerView
import com.studymate.app.databinding.ItemTaskBinding
import com.studymate.app.model.Task
import com.studymate.app.utils.DateUtils
import android.app.AlertDialog
import java.util.Timer
import kotlin.concurrent.timer

class TaskAdapter(
    private var list: MutableList<Task>,
    val onDelete: (Task) -> Unit,
    val onEdit: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    private var timerTask: Timer? = null
    private val handler = Handler(Looper.getMainLooper())

    inner class VH(val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = list[position]

        holder.b.judul.text = t.judul
        holder.b.desc.text = t.deskripsi
        holder.b.reminder.text = "Reminder : ${DateUtils.format(t.reminder)}"
        holder.b.deadline.text = "Deadline : ${DateUtils.format(t.deadline)}"

        // Update sisa waktu realtime
        updateSisaWaktu(holder, t.deadline)

        holder.b.btnDelete.setOnClickListener {
            AlertDialog.Builder(holder.itemView.context)
                .setMessage("Hapus \"${t.judul}\"?")
                .setPositiveButton("Ya") { _, _ -> onDelete(t) }
                .setNegativeButton("Tidak", null)
                .show()
        }
        holder.b.btnEdit.setOnClickListener { onEdit(t) }
    }

    private fun updateSisaWaktu(holder: VH, deadline: Long) {
        val sisa = deadline - System.currentTimeMillis()
        if (sisa <= 0) {
            holder.b.sisa.text = "Lewat!"
        } else {
            val jam = sisa / (1000 * 60 * 60)
            val menit = (sisa / (1000 * 60)) % 60
            val detik = (sisa / 1000) % 60
            holder.b.sisa.text = "Sisa: $jam jam $menit menit $detik detik"
        }
    }

    override fun getItemCount() = list.size

    fun update(newList: MutableList<Task>) {
        list = newList
        notifyDataSetChanged()
        startTimer()
    }

    private fun startTimer() {
        stopTimer()
        timerTask = timer(initialDelay = 1000, period = 1000) {
            handler.post {
                notifyDataSetChanged()
            }
        }
    }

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