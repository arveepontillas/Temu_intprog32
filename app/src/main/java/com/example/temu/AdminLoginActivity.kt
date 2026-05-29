package com.example.temu

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminLoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvSignUp: TextView
    private lateinit var tvBackToUser: TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_login)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Check if admin is already logged in
        if (auth.currentUser != null) {
            checkAdminStatus(auth.currentUser!!.uid)
        }

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvSignUp = findViewById(R.id.tvSignUp)
        tvBackToUser = findViewById(R.id.tvBackToUser)

        btnLogin.setOnClickListener {
            performAdminLogin()
        }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, AdminSignUpActivity::class.java))
        }

        tvBackToUser.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun performAdminLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (TextUtils.isEmpty(email)) {
            etEmail.error = "Email required"
            return
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.error = "Password required"
            return
        }

        btnLogin.isEnabled = false
        btnLogin.text = "Logging in..."

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        checkAdminStatus(userId)
                    }
                } else {
                    Toast.makeText(this, task.exception?.message ?: "Login failed", Toast.LENGTH_LONG).show()
                    resetButton()
                }
            }
    }

    private fun checkAdminStatus(userId: String) {
        firestore.collection("admins")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    // User is an admin
                    Toast.makeText(this, "Admin login successful!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    finish()
                } else {
                    // User is not an admin
                    Toast.makeText(this, "Not an admin account", Toast.LENGTH_LONG).show()
                    auth.signOut()
                    resetButton()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error checking admin status", Toast.LENGTH_LONG).show()
                auth.signOut()
                resetButton()
            }
    }

    private fun resetButton() {
        btnLogin.isEnabled = true
        btnLogin.text = "Login"
    }
}