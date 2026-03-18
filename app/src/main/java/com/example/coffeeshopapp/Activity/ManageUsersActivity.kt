package com.example.coffeeshopapp.Activity


import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.coffeeshopapp.Adapter.ManageUsersAdapter
import com.example.coffeeshopapp.Helper.UsersClass
import com.example.coffeeshopapp.databinding.ActivityManageUsersBinding
import com.google.firebase.database.*

class ManageUsersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageUsersBinding
    private lateinit var database: DatabaseReference
    private lateinit var adapter: ManageUsersAdapter
    private val usersList = mutableListOf<UsersClass>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageUsersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("users")

        adapter = ManageUsersAdapter (usersList,
            onDeleteClick = { user -> deleteUser(user) },
            onEditClick = { user -> showEditUserDialog(user) }
        )
        binding.recyclerUsers.layoutManager = LinearLayoutManager(this)
        binding.recyclerUsers.adapter = adapter

        binding.btnAddUser.setOnClickListener {
            showAddUserDialog()
        }

        binding.backBtn.setOnClickListener {
            finish()
        }

        loadUsers()
    }

    private fun loadUsers() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                usersList.clear()
                for (userSnapshot in snapshot.children) {
                    val user = userSnapshot.getValue(UsersClass::class.java)
                    user?.let { usersList.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ManageUsersActivity, "Failed to load users", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showAddUserDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 20, 30, 10)
        }

        val emailInput = EditText(this).apply { hint = "Email" }
        val usernameInput = EditText(this).apply { hint = "Username" }
        val nameInput = EditText(this).apply { hint = "Name" }
        val roleInput = EditText(this).apply { hint = "Role" }
        val passwordInput = EditText(this).apply {
            hint = "Password"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        layout.addView(emailInput)
        layout.addView(usernameInput)
        layout.addView(nameInput)
        layout.addView(roleInput)
        layout.addView(passwordInput)

        AlertDialog.Builder(this)
            .setTitle("Add New User")
            .setView(layout)
            .setPositiveButton("Add") { _, _ ->
                val email = emailInput.text.toString()
                val username = usernameInput.text.toString()
                val name = nameInput.text.toString()
                val role = roleInput.text.toString()
                val password = passwordInput.text.toString()

                if (email.isNotEmpty() && username.isNotEmpty()) {
                    val newUser = UsersClass(name, email, username, password)
                    database.child(username).setValue(newUser)
                        .addOnSuccessListener {
                            Toast.makeText(this, "User added", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Failed to add user", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Username and Email required", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditUserDialog(user: UsersClass) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 20, 30, 10)
        }

        val emailInput = EditText(this).apply {
            hint = "Email"
            setText(user.email)
        }
        val usernameInput = EditText(this).apply {
            hint = "Username"
            setText(user.username)
            isEnabled = false
        }
        val nameInput = EditText(this).apply {
            hint = "Name"
            setText(user.name)
        }
        val roleInput = EditText(this).apply {
            hint = "Role"
            setText(user.role)
        }
        val passwordInput = EditText(this).apply {
            hint = "Password"
            setText(user.password)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        layout.addView(emailInput)
        layout.addView(usernameInput)
        layout.addView(nameInput)
        layout.addView(roleInput)
        layout.addView(passwordInput)

        AlertDialog.Builder(this)
            .setTitle("Edit User")
            .setView(layout)
            .setPositiveButton("Update") { _, _ ->
                val updatedUser = UsersClass(
                    name = nameInput.text.toString(),
                    email = emailInput.text.toString(),
                    username = usernameInput.text.toString(),
                    role = roleInput.text.toString(),
                    password = passwordInput.text.toString()
                )

                database.child(user.username ?: "").setValue(updatedUser)
                    .addOnSuccessListener {
                        Toast.makeText(this, "User updated", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to update user", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteUser(user: UsersClass) {
        AlertDialog.Builder(this)
            .setTitle("Confirm Deletion")
            .setMessage("Are you sure you want to delete user '${user.username}'?")
            .setPositiveButton("Delete") { _, _ ->
                database.child(user.username ?: "").removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to delete user", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}