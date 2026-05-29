package com.example.temu

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ManageUsersActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var btnRefresh: Button
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_users)

        firestore = FirebaseFirestore.getInstance()

        rvUsers = findViewById(R.id.rvUsers)
        btnRefresh = findViewById(R.id.btnRefresh)

        rvUsers.layoutManager = LinearLayoutManager(this)

        btnRefresh.setOnClickListener {
            loadUsers()
        }

        loadUsers()
    }

    private fun loadUsers() {
        firestore.collection("users")
            .get()
            .addOnSuccessListener { users ->
                Toast.makeText(this, "Loaded ${users.size()} users", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show()
            }
    }
}