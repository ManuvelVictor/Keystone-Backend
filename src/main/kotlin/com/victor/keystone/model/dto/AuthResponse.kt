package com.victor.keystone.model.dto

data class AuthResponse(
    val token: String,
    val type: String = "Bearer",
    val username: String,
    val email: String
)