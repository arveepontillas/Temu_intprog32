package com.example.temu

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var tvAdminName: TextView
    private lateinit var tvTotalUsers: TextView
    private lateinit var tvTotalProducts: TextView
    private lateinit var tvTotalOrders: TextView
    private lateinit var rvRecentUsers: RecyclerView
    private lateinit var btnManageProducts: Button
    private lateinit var btnManageUsers: Button
    private lateinit var btnManageOrders: Button
    private lateinit var btnSignOut: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        initViews()
        loadAdminData()
        loadStats()
        loadRecentUsers()
        setupClickListeners()
    }

    private fun initViews() {
        tvAdminName = findViewById(R.id.tvAdminName)
        tvTotalUsers = findViewById(R.id.tvTotalUsers)
        tvTotalProducts = findViewById(R.id.tvTotalProducts)
        tvTotalOrders = findViewById(R.id.tvTotalOrders)
        rvRecentUsers = findViewById(R.id.rvRecentUsers)
        btnManageProducts = findViewById(R.id.btnManageProducts)
        btnManageUsers = findViewById(R.id.btnManageUsers)
        btnManageOrders = findViewById(R.id.btnManageOrders)
        btnSignOut = findViewById(R.id.btnSignOut)
    }

    private fun loadAdminData() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            firestore.collection("admins")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val fullName = document.getString("fullName") ?: "Admin"
                        tvAdminName.text = "Welcome, $fullName"
                    }
                }
        }
    }

    private fun loadStats() {
        // Load total users
        firestore.collection("users")
            .get()
            .addOnSuccessListener { users ->
                tvTotalUsers.text = users.size().toString()
            }

        // Load total products
        firestore.collection("products")
            .get()
            .addOnSuccessListener { products ->
                tvTotalProducts.text = products.size().toString()
            }

        // Load total orders
        firestore.collection("orders")
            .get()
            .addOnSuccessListener { orders ->
                tvTotalOrders.text = orders.size().toString()
            }
    }

    private fun loadRecentUsers() {
        firestore.collection("users")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { documents ->
                val userList = mutableListOf<Map<String, Any>>()
                for (document in documents) {
                    userList.add(mapOf(
                        "name" to "${document.getString("firstName") ?: ""} ${document.getString("lastName") ?: ""}",
                        "email" to (document.getString("email") ?: ""),
                        "userId" to document.id
                    ))
                }
                // Setup RecyclerView with user list
                setupUserRecyclerView(userList)
            }
    }

    private fun setupUserRecyclerView(users: List<Map<String, Any>>) {
        val adapter = UserAdapter(users)
        rvRecentUsers.layoutManager = LinearLayoutManager(this)
        rvRecentUsers.adapter = adapter
    }

    private fun setupClickListeners() {
        btnManageProducts.setOnClickListener {
            startActivity(Intent(this, ManageProductsActivity::class.java))
        }

        btnManageUsers.setOnClickListener {
            startActivity(Intent(this, ManageUsersActivity::class.java))
        }

        btnManageOrders.setOnClickListener {
            startActivity(Intent(this, ManageOrdersActivity::class.java))
        }

        btnSignOut.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Signed out", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, AdminLoginActivity::class.java))
            finish()
        }
    }
}