package com.example.repositories

import com.example.models.Users
import com.example.models.User
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

class UserRepository {

    fun createUser(username: String, email: String, passwordHash: String, role: String = "user"): User? {
        return transaction {
            val id = Users.insertAndGetId {
                it[this.username] = username
                it[this.email] = email
                it[this.passwordHash] = passwordHash
                it[this.role] = role
            }
            findById(id.value)
        }
    }

    fun findById(id: Int): User? = transaction {
        Users.select { Users.id eq id }.singleOrNull()?.let {
            User(
                id = it[Users.id],
                username = it[Users.username],
                email = it[Users.email],
                passwordHash = it[Users.passwordHash],
                role = it[Users.role]
            )
        }
    }

    fun findByUsername(username: String): User? = transaction {
        Users.select { Users.username eq username }.singleOrNull()?.let {
            User(
                id = it[Users.id],
                username = it[Users.username],
                email = it[Users.email],
                passwordHash = it[Users.passwordHash],
                role = it[Users.role]
            )
        }
    }
}