package com.example.coffeeshopapp.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Helper.Reviews
import com.example.coffeeshopapp.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReviewAdapter(private val reviewList: List<Reviews>) :
    RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val usernameText: TextView = itemView.findViewById(R.id.reviewUsername)
        val ratingBar: RatingBar = itemView.findViewById(R.id.reviewRatingBar)
        val commentText: TextView = itemView.findViewById(R.id.reviewComment)
        val dateText: TextView = itemView.findViewById(R.id.reviewDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.viewholder_rate, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviewList[position]
        holder.usernameText.text = review.username
        holder.ratingBar.rating = review.rating.toFloat()
        holder.commentText.text = review.comment

        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(review.date))
        holder.dateText.text = formattedDate
    }

    override fun getItemCount(): Int = reviewList.size
}