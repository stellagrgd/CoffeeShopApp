    package com.example.coffeeshopapp.Adapter

    import android.annotation.SuppressLint
    import android.view.LayoutInflater
    import android.view.ViewGroup
    import android.content.Context
    import android.content.Intent
    import android.graphics.drawable.GradientDrawable
    import android.os.Handler
    import android.os.Looper
    import androidx.core.content.ContextCompat
    import androidx.recyclerview.widget.RecyclerView
    import com.example.coffeeshopapp.Activity.ItemsListActivity
    import com.example.coffeeshopapp.Domain.CategoryModel
    import com.example.coffeeshopapp.R
    import com.example.coffeeshopapp.databinding.ViewholderCategoryBinding

    class CategoryAdapter(val items:MutableList<CategoryModel>)
        :RecyclerView.Adapter<CategoryAdapter.Viewholder>(){

            private lateinit var context:Context
            private var selectedPosition=-1
            private var lastselectedPosition=-1

        inner class Viewholder(val binding: ViewholderCategoryBinding)
            :RecyclerView.ViewHolder(binding.root){

        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryAdapter.Viewholder {
            context=parent.context
            val binding = ViewholderCategoryBinding.inflate(LayoutInflater.from(context),parent,false)
            return Viewholder(binding)
        }


        override fun onBindViewHolder(holder: CategoryAdapter.Viewholder, position: Int) {
            val item = items[position]
            holder.binding.titleCat.text = item.title


            holder.binding.root.setOnClickListener {

                val selectedBg = ContextCompat.getColor(context, R.color.category_item_background_selected)
                val selectedText = ContextCompat.getColor(context, R.color.category_item_text_selected)

                val originalBg = ContextCompat.getColor(context, R.color.category_item_background)
                val originalText = ContextCompat.getColor(context, R.color.category_item_text)

                val pressedDrawable = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 48f
                    setColor(selectedBg)
                }

                holder.binding.titleCat.background = pressedDrawable
                holder.binding.titleCat.setTextColor(selectedText)

                Handler(Looper.getMainLooper()).postDelayed({
                    val defaultDrawable = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 48f
                        setColor(originalBg)
                    }

                    holder.binding.titleCat.background = defaultDrawable
                    holder.binding.titleCat.setTextColor(originalText)


                    val intent = Intent(context, ItemsListActivity::class.java).apply {
                        putExtra("id", item.id.toString())
                        putExtra("title", item.title)
                    }
                    ContextCompat.startActivity(context, intent, null)

                }, 250)
            }
            val bgColor = ContextCompat.getColor(
                context,
                if (selectedPosition == position)
                    R.color.category_item_background_selected
                else
                    R.color.category_item_background
            )

            val textColor = ContextCompat.getColor(
                context,
                if (selectedPosition == position)
                    R.color.category_item_text_selected
                else
                    R.color.category_item_text
            )

            val backgroundDrawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 48f
                setColor(bgColor)
            }

            holder.binding.titleCat.background = backgroundDrawable
            holder.binding.titleCat.setTextColor(textColor)

        }

        override fun getItemCount(): Int= items.size
    }