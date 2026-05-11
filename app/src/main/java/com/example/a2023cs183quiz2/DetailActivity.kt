package com.example.a2023cs183quiz2

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.a2023cs183quiz2.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val studentName = intent.getStringExtra("student_name")
        val rollNumber = intent.getStringExtra("roll_number")
        val title = intent.getStringExtra("title")
        val category = intent.getStringExtra("category")
        val priority = intent.getStringExtra("priority")
        val description = intent.getStringExtra("description")
        val status = intent.getStringExtra("status")
        val createdAt = intent.getStringExtra("created_at")

        binding.apply {
            tvDetailTitle.text = title
            tvDetailStatus.text = status?.uppercase()
            tvDetailName.text = "Name: $studentName"
            tvDetailRoll.text = "Roll Number: $rollNumber"
            tvDetailCategory.text = "Category: $category"
            tvDetailPriority.text = priority?.uppercase()
            tvDetailDate.text = "Date: $createdAt"
            tvDetailDescription.text = description

            // Color status tag
            val statusDrawable = tvDetailStatus.background as GradientDrawable
            statusDrawable.setColor(ContextCompat.getColor(this@DetailActivity, R.color.secondary))

            // Color priority tag
            val priorityColor = when (priority?.lowercase()) {
                "low" -> ContextCompat.getColor(this@DetailActivity, R.color.priority_low)
                "medium" -> ContextCompat.getColor(this@DetailActivity, R.color.priority_medium)
                "high" -> ContextCompat.getColor(this@DetailActivity, R.color.priority_high)
                "urgent" -> ContextCompat.getColor(this@DetailActivity, R.color.priority_urgent)
                else -> ContextCompat.getColor(this@DetailActivity, R.color.primary)
            }
            val priorityDrawable = tvDetailPriority.background as GradientDrawable
            priorityDrawable.setColor(priorityColor)

            btnBack.setOnClickListener {
                finish()
            }
        }
    }
}