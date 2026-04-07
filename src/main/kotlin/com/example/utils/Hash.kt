package com.example.utils

import at.favre.lib.crypto.bcrypt.BCrypt

object Hash {
    // Хеширование пароля
    fun bcrypt(password: String): String {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray())
    }

    // Проверка пароля
    fun verify(password: String, hash: String): Boolean {
        return BCrypt.verifyer().verify(password.toCharArray(), hash).verified
    }
}