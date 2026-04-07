package com.example

import com.example.plugins.*
import com.example.repositories.TaskRepository
import com.example.repositories.UserRepository
import com.example.services.AuthService
import com.example.services.JwtService
import com.example.services.TaskService

fun main() {
    io.ktor.server.netty.EngineMain.main(arrayOf())
}

fun Application.module() {
    // Инициализация базы данных
    initDatabase()

    // Настройка плагинов
    configureContentNegotiation()
    configureLogging()
    configureStatusPages()
    configureOpenAPI()

    // Настройка WebSocket
    configureWebSocket()

    // Настройка сервисов
    val jwtService = JwtService()
    configureAuth(jwtService)

    val userRepository = UserRepository()
    val taskRepository = TaskRepository()
    val authService = AuthService(userRepository, jwtService)
    val taskService = TaskService(taskRepository)

    // Настройка маршрутов
    configureRouting(authService, taskService)
}