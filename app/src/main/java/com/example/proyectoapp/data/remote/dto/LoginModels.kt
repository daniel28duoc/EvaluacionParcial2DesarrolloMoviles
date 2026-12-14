package com.example.proyectoapp.data.remote.dto

data class LoginRequest(
    val email: String,
    val password: String
)

data class JwtResponse(
    val status: String? = null,
    val token: String
)