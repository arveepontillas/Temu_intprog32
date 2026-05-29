package com.example.temu

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ManageOrdersActivity : AppCompatActivity() {

    private lateinit var rvOrders: RecyclerView
    private lateinit var btnRefresh: Button
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_orders)

        firestore = FirebaseFirestore.getInstance()

        rvOrders = findViewById(R.id.rvOrders)
        btnRefresh = findViewById(R.id.btnRefresh)

        rvOrders.layoutManager = LinearLayoutManager(this)

        btnRefresh.setOnClickListener {
            loadOrders()
        }

        loadOrders()
    }

    private fun loadOrders() {
        firestore.collection("orders")
            .get()
            .addOnSuccessListener { orders ->
                Toast.makeText(this, "Loaded ${orders.size()} orders", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load orders", Toast.LENGTH_SHORT).show()
            }
    }
}