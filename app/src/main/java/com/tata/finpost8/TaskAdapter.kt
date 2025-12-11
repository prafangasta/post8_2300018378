package com.tata.finpost8

import android.content.Context
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.DatabaseReference
import com.tata.finpost8.databinding.ItemTaskBinding

class TaskAdapter(
    private val tasks: List<Task>,
    private val ref: DatabaseReference,
    private val context: Context
) : RecyclerView.Adapter<TaskAdapter.TaskVH>() {

    inner class TaskVH(val b: ItemTaskBinding): RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskVH {
        val bind = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskVH(bind)
    }

    override fun getItemCount() = tasks.size

    override fun onBindViewHolder(holder: TaskVH, position: Int) {
        val t = tasks[position]
        val b = holder.b

        b.tvTitle.text = t.title
        b.tvDesc.text = t.desc
        b.tvDeadline.text = "Deadline: ${t.deadline}"
        b.cbDone.isChecked = t.done

        if (t.done) {
            b.tvTitle.paintFlags = b.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            b.tvDesc.paintFlags = b.tvDesc.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            b.tvTitle.alpha = 0.5f
            b.tvDesc.alpha = 0.5f
        } else {
            b.tvTitle.paintFlags = b.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            b.tvDesc.paintFlags = b.tvDesc.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            b.tvTitle.alpha = 1f
            b.tvDesc.alpha = 1f
        }

        b.cbDone.setOnCheckedChangeListener { _, checked ->
            ref.child(t.id!!).child("done").setValue(checked)
        }

        b.tvTitle.setOnClickListener {
            TaskDialog(context, ref, t).show()
        }

        b.btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(context)
                .setTitle("Hapus Tugas?")
                .setMessage("Yakin ingin menghapus tugas ini?")
                .setPositiveButton("Hapus") { _, _ ->
                    ref.child(t.id!!).removeValue()
                    Snackbar.make(b.root, "Tugas dihapus", Snackbar.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
