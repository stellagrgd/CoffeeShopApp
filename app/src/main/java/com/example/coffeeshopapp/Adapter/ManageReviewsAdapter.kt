package com.example.coffeeshopapp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Helper.Reviews
import com.example.coffeeshopapp.databinding.ReviewItemBinding

class ManageReviewsAdapter(
    private val reviews: List<Reviews>,
    private val onDelete: (Reviews) -> Unit
) : RecyclerView.Adapter<ManageReviewsAdapter.ReviewViewHolder>() {

    inner class ReviewViewHolder(val binding: ReviewItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ReviewItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviews[position]
        with(holder.binding) {
            txtReviewUser.text = "User: ${review.username}"
            txtReview.text = "Commented: ${review.comment}"
            txtReviewRating.text = "Rating: ${review.rating}/5"
            txtReviewDate.text = "Date: ${review.date}"

            btnDeleteReview.setOnClickListener {
                onDelete(review)
            }
        }
    }

    override fun getItemCount(): Int = reviews.size
}