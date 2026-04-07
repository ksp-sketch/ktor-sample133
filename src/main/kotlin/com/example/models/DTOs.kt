package com.example.models

import kotlinx.serialization.Serializable

// Запрос на регистрацию
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Запрос на вход
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

// Ответ с токеном
@Serializable
data class LoginResponse(
    val token: String,
    val username: String,
    val role: String
)

// Создание задачи
@Serializable
data class CreateTaskRequest(
    val title: String,
    val description: String? = null
)

// Обновление задачи
@Serializable
data class UpdateTaskRequest(
    val title: String? = null,
    val description: String? = null,
    val completed: Boolean? = null
)