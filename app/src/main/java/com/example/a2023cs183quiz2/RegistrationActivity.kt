package com.example.a2023cs183quiz2

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.example.a2023cs183quiz2.databinding.ActivityRegistrationBinding
import com.google.firebase.database.FirebaseDatabase

class RegistrationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrationBinding
    private val database = FirebaseDatabase.getInstance().getReference("complaints")

    private val categories = arrayOf("IT", "Library", "Transport", "Hostel", "Accounts", "Examination", "Cafeteria", "Administration")
    private val priorities = arrayOf("Low", "Medium", "High", "Urgent")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        setupTextWatchers()

        binding.btnSubmit.setOnClickListener {
            submitComplaint()
        }
    }

    private fun setupSpinners() {
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = categoryAdapter

        val priorityAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = priorityAdapter
    }

    private fun setupTextWatchers() {
        binding.etStudentName.addTextChangedListener { binding.tilStudentName.error = null }
        binding.etRollNumber.addTextChangedListener { binding.tilRollNumber.error = null }
        binding.etComplaintTitle.addTextChangedListener { binding.tilComplaintTitle.error = null }
        binding.etDescription.addTextChangedListener { binding.tilDescription.error = null }
    }

    private fun submitComplaint() {
        val name = binding.etStudentName.text.toString().trim()
        val rollNumber = binding.etRollNumber.text.toString().trim()
        val title = binding.etComplaintTitle.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val priority = binding.spinnerPriority.selectedItem.toString()
        val description = binding.etDescription.text.toString().trim()

        var isValid = true

        if (name.isEmpty()) {
            binding.tilStudentName.error = "Name is required"
            isValid = false
        }
        if (rollNumber.isEmpty()) {
            binding.tilRollNumber.error = "Roll number is required"
            isValid = false
        }
        if (title.isEmpty()) {
            binding.tilComplaintTitle.error = "Title is required"
            isValid = false
        }
        if (description.isEmpty()) {
            binding.tilDescription.error = "Description is required"
            isValid = false
        }

        if (!isValid) return

        setLoading(true)

        val complaintId = database.push().key ?: run {
            setLoading(false)
            return
        }
        
        val complaint = Complaint(
            id = complaintId,
            studentName = name,
            rollNumber = rollNumber,
            title = title,
            category = category,
            priority = priority,
            description = description,
            status = "Pending",
            createdAt = System.currentTimeMillis()
        )

        database.child(complaintId).setValue(complaint)
            .addOnSuccessListener {
                setLoading(false)
                Toast.makeText(this, "Complaint submitted successfully", Toast.LENGTH_SHORT).show()
                clearFields()
                finish()
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.btnSubmit.isEnabled = false
            binding.btnSubmit.text = ""
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.btnSubmit.isEnabled = true
            binding.btnSubmit.text = "Submit Complaint"
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun clearFields() {
        binding.etStudentName.text?.clear()
        binding.etRollNumber.text?.clear()
        binding.etComplaintTitle.text?.clear()
        binding.etDescription.text?.clear()
        binding.spinnerCategory.setSelection(0)
        binding.spinnerPriority.setSelection(0)
    }
}