package com.example.a2023cs183quiz2

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a2023cs183quiz2.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val database = FirebaseDatabase.getInstance().getReference("complaints")
    private lateinit var adapter: ComplaintAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        val startRegistration = {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }

        binding.fabAddComplaint.setOnClickListener { startRegistration() }
        binding.btnEmptyRegister.setOnClickListener { startRegistration() }

        fetchComplaints()
    }

    private fun setupRecyclerView() {
        adapter = ComplaintAdapter(emptyList()) { complaint ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra("student_name", complaint.studentName)
                putExtra("roll_number", complaint.rollNumber)
                putExtra("title", complaint.title)
                putExtra("category", complaint.category)
                putExtra("priority", complaint.priority)
                putExtra("description", complaint.description)
                putExtra("status", complaint.status)
                val date = complaint.createdAt?.let {
                    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(it))
                } ?: "N/A"
                putExtra("created_at", date)
            }
            startActivity(intent)
        }
        binding.rvComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvComplaints.adapter = adapter
    }

    private fun fetchComplaints() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val complaintList = mutableListOf<Complaint>()
                for (complaintSnapshot in snapshot.children) {
                    val complaint = complaintSnapshot.getValue(Complaint::class.java)
                    complaint?.let { complaintList.add(it) }
                }
                
                val sortedList = complaintList.sortedByDescending { it.createdAt }
                adapter.updateList(sortedList)

                if (sortedList.isEmpty()) {
                    binding.llEmptyState.visibility = View.VISIBLE
                    binding.rvComplaints.visibility = View.GONE
                } else {
                    binding.llEmptyState.visibility = View.GONE
                    binding.rvComplaints.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Could show a toast or snackbar here if desired
            }
        })
    }
}