package com.example.plugins

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import com.example.models.Users
import com.example.models.Tasks

fun initDatabase() {
    // Настройка подключения к PostgreSQL
    val dbUrl = System.getenv("JDBC_DATABASE_URL") ?: "jdbc:postgresql://localhost:5432/ktor_db?user=postgres&password=12345"

    val hikariConfig = HikariConfig().apply {
        jdbcUrl = dbUrl
        driverClassName = "org.postgresql.Driver"
        maximumPoolSize = 10
        isAutoCommit = false
    }

    val dataSource = HikariDataSource(hikariConfig)
    Database.connect(dataSource)

    // Создание таблиц, если их нет
    transaction {
        SchemaUtils.create(Users, Tasks)
    }
}