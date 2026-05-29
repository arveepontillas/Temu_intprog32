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

class AdminSignUpActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var etAdminCode: EditText
    private lateinit var btnSignUp: Button
    private lateinit var tvLogin: TextView
    private lateinit var tvBackToUser: TextView

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    // Secret code for admin signup - in production, this should be more secure
    private val ADMIN_SECRET_CODE = "TEMU_ADMIN_2024"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_signup)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        etAdminCode = findViewById(R.id.etAdminCode)
        btnSignUp = findViewById(R.id.btnSignUp)
        tvLogin = findViewById(R.id.tvLogin)
        tvBackToUser = findViewById(R.id.tvBackToUser)

        btnSignUp.setOnClickListener {
            performAdminSignUp()
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
            finish()
        }

        tvBackToUser.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun performAdminSignUp() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()
        val adminCode = etAdminCode.text.toString().trim()

        if (TextUtils.isEmpty(fullName)) {
            etFullName.error = "Full name required"
            return
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.error = "Email required"
            return
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.error = "Password required"
            return
        }

        if (password.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            return
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            return
        }

        if (adminCode != ADMIN_SECRET_CODE) {
            etAdminCode.error = "Invalid admin code"
            return
        }

        btnSignUp.isEnabled = false
        btnSignUp.text = "Creating Admin Account..."

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val adminId = auth.currentUser?.uid
                    if (adminId != null) {
                        saveAdminToFirestore(adminId, fullName, email)
                    }
                } else {
                    Toast.makeText(this, task.exception?.message ?: "Sign up failed", Toast.LENGTH_LONG).show()
                    resetButton()
                }
            }
    }

    private fun saveAdminToFirestore(adminId: String, fullName: String, email: String) {
        val admin = hashMapOf(
            "adminId" to adminId,
            "fullName" to fullName,
            "email" to email,
            "role" to "admin",
            "createdAt" to System.currentTimeMillis()
        )

        // First, check if we can write to a test collection
        firestore.collection("test")
            .document("test_doc")
            .set(mapOf("test" to "value"))
            .addOnSuccessListener {
                Toast.makeText(this, "Test write successful!", Toast.LENGTH_SHORT).show()
                // Now try actual admin write
                firestore.collection("admins")
                    .document(adminId)
                    .set(admin)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Admin account created! Please login.", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, AdminLoginActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Admin save failed: ${e.message}", Toast.LENGTH_LONG).show()
                        auth.currentUser?.delete()
                        resetButton()
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Test write failed: ${e.message}", Toast.LENGTH_LONG).show()
                auth.currentUser?.delete()
                resetButton()
            }
    }

    private fun resetButton() {
        btnSignUp.isEnabled = true
        btnSignUp.text = "Sign Up as Admin"
    }
}