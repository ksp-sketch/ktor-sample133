package com.example.services

import com.example.models.RegisterRequest
import com.example.models.LoginRequest
import com.example.models.User
import com.example.repositories.UserRepository
import com.example.utils.Hash

class AuthService(
    private val userRepository: UserRepository,
    private val jwtService: JwtService
) {

    fun register(request: RegisterRequest): String? {
        // Проверяем, существует ли пользователь
        if (userRepository.findByUsername(request.username) != null) {
            return null
        }

        val passwordHash = Hash.bcrypt(request.password)
        val user = userRepository.createUser(request.username, request.email, passwordHash, "user")

        return user?.let { jwtService.generateToken(it.id, it.username, it.role) }
    }

    fun login(request: LoginRequest): String? {
        val user = userRepository.findByUsername(request.username) ?: return null

        if (!Hash.verify(request.password, user.passwordHash)) {
            return null
        }

        return jwtService.generateToken(user.id, user.username, user.role)
    }

    fun getUserFromToken(token: String): User? {
        val claims = jwtService.verifyToken(token) ?: return null
        val userId = claims["userId"] as? Int ?: return null
        return userRepository.findById(userId)
    }
}