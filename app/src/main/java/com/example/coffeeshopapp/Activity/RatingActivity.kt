package com.example.coffeeshopapp.Activity

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Adapter.ReviewAdapter
import com.example.coffeeshopapp.Helper.Reviews
import com.example.coffeeshopapp.Helper.SharedPreferencesHelper
import com.example.coffeeshopapp.R
import com.example.coffeeshopapp.databinding.ActivityRatingBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import java.util.*
import com.google.firebase.database.ValueEventListener

class RatingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRatingBinding
    private lateinit var reviewAdapter: ReviewAdapter
    private val reviewList = mutableListOf<Reviews>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRatingBinding.inflate(layoutInflater)
        setContentView(binding.root)



        val recyclerView = binding.recyclerViewRate
        recyclerView.layoutManager = LinearLayoutManager(this)

        reviewAdapter = ReviewAdapter(reviewList)
        recyclerView.adapter = reviewAdapter


        loadReviewsFromFirebase()
        initBackButton()
        initSubmitButton()
    }

    private fun submitReview() {
        val rating = binding.ratingBar.rating.toInt()
        val comment = binding.commentEditText.text.toString().trim()

        val userId = SharedPreferencesHelper.getUsername(this)
        if (userId == null) {
            Toast.makeText(this, "Error: user not logged in.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (rating == 0 || comment.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show()
            return
        }
        //gia to pws tha fainetai omorfa sto firebase
        val dateFormatId = java.text.SimpleDateFormat("dd_MM_yyyy", Locale.getDefault())
        val dateForId = dateFormatId.format(Date())
        val dateReadable = java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val reviewId = "${dateForId}_${userId.replace("@", "_").replace(".", "_")}"


        val review = Reviews(
            reviewId = reviewId,
            username = userId,
            rating = rating,
            comment = comment,
            date = dateReadable
        )

        FirebaseDatabase.getInstance().getReference("reviews")
            .child(reviewId)
            .setValue(review)
            .addOnSuccessListener {
                Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Submission failed. Try again.", Toast.LENGTH_SHORT).show()
            }
    }
    //gia na fainontai ola ta reviews apo katw
    private fun loadReviewsFromFirebase() {
        val dbRef = FirebaseDatabase.getInstance().getReference("reviews")
        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                reviewList.clear()
                for (reviewSnap in snapshot.children) {
                    val review = reviewSnap.getValue(Reviews::class.java)
                    if (review != null) {
                        reviewList.add(review)
                    }
                }
                reviewAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@RatingActivity, "Error loading reviews", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun initBackButton() {
        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun initSubmitButton() {
        binding.submitBtn.setOnClickListener {
            submitReview()
        }
    }
}