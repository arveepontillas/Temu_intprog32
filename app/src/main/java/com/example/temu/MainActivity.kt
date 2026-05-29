package com.example.temu

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnSignUp: Button
    private lateinit var btnLogIn: Button
    private lateinit var tvAdmin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        btnSignUp = findViewById(R.id.btnSignUp)
        btnLogIn = findViewById(R.id.btnLogIn)
        tvAdmin = findViewById(R.id.tvAdmin)

        // Set click listeners
        btnSignUp.setOnClickListener {
            // Navigate to Sign Up screen
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

        btnLogIn.setOnClickListener {
            // Navigate to Login Activity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        tvAdmin.setOnClickListener {
            // Navigate to Admin Login Activity
            val intent = Intent(this, AdminLoginActivity::class.java)
            startActivity(intent)
        }
    }
}