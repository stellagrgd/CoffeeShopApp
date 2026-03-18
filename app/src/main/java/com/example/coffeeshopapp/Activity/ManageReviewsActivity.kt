package com.example.coffeeshopapp.Activity


import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.ManageReviewsAdapter
import com.example.coffeeshopapp.Helper.Reviews
import com.example.coffeeshopapp.databinding.ActivityManageReviewsBinding
import com.google.firebase.database.*

class ManageReviewsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageReviewsBinding
    private lateinit var reviewsRef: DatabaseReference
    private lateinit var adapter: ManageReviewsAdapter
    private val reviewsList = mutableListOf<Reviews>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageReviewsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        reviewsRef = FirebaseDatabase.getInstance().getReference("reviews")

        adapter = ManageReviewsAdapter(reviewsList) { reviewToDelete ->
            deleteReview(reviewToDelete.reviewId)
        }

        binding.recyclerReviews.layoutManager = LinearLayoutManager(this)
        binding.recyclerReviews.adapter = adapter

        fetchReviews()

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun fetchReviews() {
        reviewsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                reviewsList.clear()
                for (reviewSnapshot in snapshot.children) {
                    val review = reviewSnapshot.getValue(Reviews::class.java)
                    review?.let { reviewsList.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ManageReviewsActivity, "Error loading reviews", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun deleteReview(reviewId: String) {
        AlertDialog.Builder(this)
            .setTitle("Confirm Deletion")
            .setMessage("Are you sure you want to delete this review?")
            .setPositiveButton("Delete") { _, _ ->
                reviewsRef.child(reviewId).removeValue().addOnSuccessListener {
                    Toast.makeText(this, "Review deleted", Toast.LENGTH_SHORT).show()
                }.addOnFailureListener {
                    Toast.makeText(this, "Failed to delete review", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}