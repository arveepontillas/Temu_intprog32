package com.example.temu

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ManageProductsActivity : AppCompatActivity() {

    private lateinit var rvProducts: RecyclerView
    private lateinit var btnAddProduct: Button
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_products)

        firestore = FirebaseFirestore.getInstance()

        rvProducts = findViewById(R.id.rvProducts)
        btnAddProduct = findViewById(R.id.btnAddProduct)

        rvProducts.layoutManager = LinearLayoutManager(this)

        btnAddProduct.setOnClickListener {
            Toast.makeText(this, "Add Product - Coming Soon", Toast.LENGTH_SHORT).show()
        }

        loadProducts()
    }

    private fun loadProducts() {
        firestore.collection("products")
            .get()
            .addOnSuccessListener { products ->
                Toast.makeText(this, "Loaded ${products.size()} products", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load products", Toast.LENGTH_SHORT).show()
            }
    }
}