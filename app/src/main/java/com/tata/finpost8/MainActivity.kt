package com.tata.finpost8

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.tata.finpost8.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var ref: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ref = FirebaseDatabase.getInstance().getReference("tasks")

        fetchTasks()

        binding.fabAddTask.setOnClickListener {
            TaskDialog(this, ref).show()
        }
    }

    private fun fetchTasks() {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val list = mutableListOf<Task>()
                for (item in snapshot.children) {
                    val task = item.getValue(Task::class.java)
                    if (task != null) list.add(task)
                }

                list.sortBy { it.done }

                if (list.isEmpty()) {
                    binding.emptyState.visibility = View.VISIBLE
                    binding.rvTasks.visibility = View.GONE
                } else {
                    binding.emptyState.visibility = View.GONE
                    binding.rvTasks.visibility = View.VISIBLE
                }

                binding.rvTasks.adapter = TaskAdapter(list, ref, this@MainActivity)
                binding.rvTasks.layoutManager = LinearLayoutManager(this@MainActivity)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
