package com.example.services

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.JWTVerifier
import java.util.*

class JwtService {
    // Секретный ключ (в реальном проекте храните в переменных окружения)
    private val secret = System.getenv("JWT_SECRET") ?: "my-super-secret-key-for-jwt"
    private val issuer = "ktor-api"
    private val algorithm = Algorithm.HMAC256(secret)

    // Генерация токена
    fun generateToken(userId: Int, username: String, role: String): String {
        return JWT.create()
            .withIssuer(issuer)
            .withSubject(userId.toString())
            .withClaim("username", username)
            .withClaim("role", role)
            .withExpiresAt(Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000)) // 24 часа
            .sign(algorithm)
    }

    // Создание верификатора
    fun verifier(): JWTVerifier {
        return JWT.require(algorithm).withIssuer(issuer).build()
    }

    // Проверка и декодирование токена
    fun verifyToken(token: String): Map<String, Any>? {
        return try {
            val decoded = verifier().verify(token)
            mapOf(
                "userId" to decoded.subject?.toIntOrNull(),
                "username" to decoded.getClaim("username").asString(),
                "role" to decoded.getClaim("role").asString()
            )
        } catch (e: Exception) {
            null
        }
    }
}