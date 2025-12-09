package com.farhanainur.a026_postest8

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.farhanainur.a026_postest8.databinding.ActivityMainBinding
import com.farhanainur.a026_postest8.databinding.DialogAddTaskBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskAdapter: TaskAdapter

    // Inisialisasi Realtime Database
    private val database = FirebaseDatabase.getInstance()
    private val tasksRef = database.getReference("tasks")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeData()

        binding.fabAdd.setOnClickListener {
            showTaskDialog()
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onEditClick = { task -> showTaskDialog(task) },
            onDeleteClick = { task -> deleteTask(task) },
            onCheckClick = { task, isChecked -> updateTaskStatus(task, isChecked) }
        )

        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
    }

    // Mengambil data Realtime dari Firebase Realtime Database
    private fun observeData() {
        // Mengurutkan berdasarkan child "date"
        tasksRef.orderByChild("date").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val taskList = ArrayList<Task>()

                // Loop setiap child di dalam node "tasks"
                for (childSnapshot in snapshot.children) {
                    val task = childSnapshot.getValue(Task::class.java)
                    if (task != null) {
                        task.id = childSnapshot.key ?: "" // Simpan Key sebagai ID
                        taskList.add(task)
                    }
                }

                taskAdapter.setData(taskList)
                updateEmptyState(taskList.isEmpty())
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.rvTasks.visibility = View.GONE
        } else {
            binding.layoutEmpty.visibility = View.GONE
            binding.rvTasks.visibility = View.VISIBLE
        }
    }

    private fun showTaskDialog(task: Task? = null) {
        val dialogBinding = DialogAddTaskBinding.inflate(layoutInflater)
        val isEditMode = task != null

        val calendar = Calendar.getInstance()
        dialogBinding.etDate.setOnClickListener {
            DatePickerDialog(this, { _, year, month, day ->
                val selectedDate = "$day/${month + 1}/$year"
                dialogBinding.etDate.setText(selectedDate)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        if (isEditMode) {
            dialogBinding.tvDialogTitle.text = "Edit Tugas"
            dialogBinding.etTitle.setText(task!!.title)
            dialogBinding.etDesc.setText(task.description)
            dialogBinding.etDate.setText(task.date)
        }

        AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val title = dialogBinding.etTitle.text.toString()
                val desc = dialogBinding.etDesc.text.toString()
                val date = dialogBinding.etDate.text.toString()

                if (title.isNotEmpty() && date.isNotEmpty()) {
                    if (isEditMode) {
                        updateTaskData(task!!.id, title, desc, date)
                    } else {
                        addTask(title, desc, date)
                    }
                } else {
                    Toast.makeText(this, "Judul dan Tanggal harus diisi", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .create()
            .show()
    }

    // CRUD: CREATE (Realtime Database)
    private fun addTask(title: String, desc: String, date: String) {
        // Buat key unik baru
        val newKey = tasksRef.push().key

        if (newKey != null) {
            val newTask = Task(id = newKey, title = title, description = desc, date = date, isCompleted = false)

            tasksRef.child(newKey).setValue(newTask)
                .addOnSuccessListener {
                    Toast.makeText(this, "Berhasil! Tugas ditambah", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // CRUD: UPDATE Data (Realtime Database)
    private fun updateTaskData(taskId: String, title: String, desc: String, date: String) {
        val updates = mapOf<String, Any>(
            "title" to title,
            "description" to desc,
            "date" to date
        )

        tasksRef.child(taskId).updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
            }
    }

    // CRUD: UPDATE Checkbox (Realtime Database)
    private fun updateTaskStatus(task: Task, isCompleted: Boolean) {
        tasksRef.child(task.id).child("isCompleted").setValue(isCompleted)
    }

    // CRUD: DELETE (Realtime Database)
    private fun deleteTask(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Tugas")
            .setMessage("Yakin ingin menghapus ${task.title}?")
            .setPositiveButton("Ya") { _, _ ->
                tasksRef.child(task.id).removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}