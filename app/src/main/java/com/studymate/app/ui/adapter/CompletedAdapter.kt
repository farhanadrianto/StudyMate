package com.studymate.app.ui.adapter

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.studymate.app.databinding.ItemCompletedBinding
import com.studymate.app.model.Task

class CompletedAdapter(
    private var list: MutableList<Task>
) : RecyclerView.Adapter<CompletedAdapter.VH>() {

    inner class VH(val b: ItemCompletedBinding)
        : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {

        val b = ItemCompletedBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return VH(b)
    }

    override fun onBindViewHolder(
        holder: VH,
        position: Int
    ) {

        val t = list[position]

        holder.b.tvTitle.text = t.judul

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

    override fun getItemCount() = list.size

    fun update(newList: MutableList<Task>) {
        list = newList
        notifyDataSetChanged()
    }
}