package com.tata.finpost8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.DatabaseReference
import com.tata.finpost8.databinding.UploadTaskDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskDialog(
    private val context: Context,
    private val ref: DatabaseReference,
    private val task: Task? = null
) {

    fun show() {
        val bind = UploadTaskDialogBinding.inflate(LayoutInflater.from(context))

        if (task != null) {
            bind.etTitle.setText(task.title)
            bind.etDesc.setText(task.desc)
            bind.etDeadline.setText(task.deadline)
        }

        bind.deadlineLayout.setEndIconOnClickListener {
            bind.etDeadline.performClick()
        }

        bind.etDeadline.setOnClickListener {
            val c = Calendar.getInstance()

            val dialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    val cal = Calendar.getInstance()
                    cal.set(year, month, day)
                    val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    bind.etDeadline.setText(fmt.format(cal.time))
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            )

            dialog.datePicker.minDate = System.currentTimeMillis()
            dialog.show()
        }

        val titleDialog = if (task == null) "Tambah Tugas Baru" else "Edit Tugas"

        MaterialAlertDialogBuilder(context)
            .setTitle(titleDialog)
            .setView(bind.root)
            .setPositiveButton("Simpan") { _, _ ->
                val title = bind.etTitle.text.toString()
                val desc = bind.etDesc.text.toString()
                val deadline = bind.etDeadline.text.toString()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Judul & Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (task == null) save(bind, title, desc, deadline)
                else update(bind, title, desc, deadline)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun save(bind: UploadTaskDialogBinding, title: String, desc: String, deadline: String) {
        val id = ref.push().key!!
        val newTask = Task(id, title, desc, deadline, false)

        ref.child(id).setValue(newTask)
            .addOnSuccessListener {
                Snackbar.make(bind.root, "Tugas ditambah", Snackbar.LENGTH_SHORT).show()
            }
    }

    private fun update(bind: UploadTaskDialogBinding, title: String, desc: String, deadline: String) {
        val updateTask = Task(task!!.id, title, desc, deadline, task.done)

        ref.child(task.id!!).setValue(updateTask)
            .addOnSuccessListener {
                Snackbar.make(bind.root, "Tugas diperbarui", Snackbar.LENGTH_SHORT).show()
            }
    }
}
