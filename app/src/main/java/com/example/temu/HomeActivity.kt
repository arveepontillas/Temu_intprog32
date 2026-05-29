package com.example.temu

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var tvUserGreeting: TextView
    private lateinit var tvLocation: TextView
    private lateinit var btnShopNowFestive: Button
    private lateinit var btnViewMoreFashion: Button
    private lateinit var btnViewAll: Button
    private lateinit var btnViewTrousers: Button
    private lateinit var btnViewJoggers: Button
    private lateinit var btnShopNowBike: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    // Navigation items
    private lateinit var navHome: LinearLayout
    private lateinit var navSearch: LinearLayout
    private lateinit var navCategories: LinearLayout
    private lateinit var navWishlist: LinearLayout
    private lateinit var navProfile: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Initialize views
        tvUserGreeting = findViewById(R.id.tvUserGreeting)
        tvLocation = findViewById(R.id.tvLocation)
        btnShopNowFestive = findViewById(R.id.btnShopNowFestive)
        btnViewMoreFashion = findViewById(R.id.btnViewMoreFashion)
        btnViewAll = findViewById(R.id.btnViewAll)
        btnViewTrousers = findViewById(R.id.btnViewTrousers)
        btnViewJoggers = findViewById(R.id.btnViewJoggers)
        btnShopNowBike = findViewById(R.id.btnShopNowBike)

        // Initialize navigation items
        navHome = findViewById(R.id.nav_home)
        navSearch = findViewById(R.id.nav_search)
        navCategories = findViewById(R.id.nav_categories)
        navWishlist = findViewById(R.id.nav_wishlist)
        navProfile = findViewById(R.id.nav_profile)

        loadUserData()

        // Set click listeners
        setupClickListeners()
        setupNavigationListeners()
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val firstName = document.getString("firstName") ?: ""
                        tvUserGreeting.text = "Hi $firstName"
                    } else {
                        val email = auth.currentUser?.email
                        val name = email?.substringBefore("@") ?: "User"
                        tvUserGreeting.text = "Hi $name"
                    }
                }
                .addOnFailureListener {
                    val email = auth.currentUser?.email
                    val name = email?.substringBefore("@") ?: "User"
                    tvUserGreeting.text = "Hi $name"
                }
        }
    }

    private fun setupClickListeners() {
        btnShopNowFestive.setOnClickListener {
            Toast.makeText(this, "Festive collection coming soon!", Toast.LENGTH_SHORT).show()
        }

        btnViewMoreFashion.setOnClickListener {
            Toast.makeText(this, "View more fashion items", Toast.LENGTH_SHORT).show()
        }

        btnViewAll.setOnClickListener {
            Toast.makeText(this, "View all products", Toast.LENGTH_SHORT).show()
        }

        btnViewTrousers.setOnClickListener {
            Toast.makeText(this, "View Men's Trousers - \$14.99", Toast.LENGTH_SHORT).show()
        }

        btnViewJoggers.setOnClickListener {
            Toast.makeText(this, "View Joggers - \$19.99", Toast.LENGTH_SHORT).show()
        }

        btnShopNowBike.setOnClickListener {
            Toast.makeText(this, "BikeLife collection - Get outside and ride!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupNavigationListeners() {
        navHome.setOnClickListener {
            Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show()
        }

        navSearch.setOnClickListener {
            Toast.makeText(this, "Search - Coming soon", Toast.LENGTH_SHORT).show()
        }

        navCategories.setOnClickListener {
            Toast.makeText(this, "Categories - Coming soon", Toast.LENGTH_SHORT).show()
        }

        navWishlist.setOnClickListener {
            Toast.makeText(this, "Wishlist - Coming soon", Toast.LENGTH_SHORT).show()
        }

        navProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }
}