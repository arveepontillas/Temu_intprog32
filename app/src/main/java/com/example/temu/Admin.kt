package com.example.temu

data class Admin(
    val adminId: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: String = "admin",
    val createdAt: Long = System.currentTimeMillis()
)