package com.example.coffeeshopapp.Adapter



import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshopapp.Helper.UsersClass
import com.example.coffeeshopapp.databinding.UsersManageBinding

class ManageUsersAdapter(
    private val users: List<UsersClass>,
    private val onDeleteClick: (UsersClass) -> Unit,
    private val onEditClick: (UsersClass) -> Unit
) : RecyclerView.Adapter<ManageUsersAdapter.UsersViewHolder>() {

    inner class UsersViewHolder(val binding: UsersManageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsersViewHolder {
        val binding = UsersManageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UsersViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UsersViewHolder, position: Int) {
        val user = users[position]
        holder.binding.txtUsernameUser.text = "User: ${user.username}"
        holder.binding.txtEmailUser.text = "Email: ${user.email}"
        holder.binding.txtNameUser.text = "Name: ${user.name}"
        holder.binding.txtRoleUser!!.text = "Role: ${user.role}"
        holder.binding.txtPasswordUser.text = "Password: ${user.password}"

        holder.binding.btnDeleteUser.setOnClickListener {
            onDeleteClick(user)
        }

        holder.binding.root.setOnClickListener {
            onEditClick(user)
        }
    }

    override fun getItemCount(): Int = users.size
}