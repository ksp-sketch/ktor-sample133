package com.example.models

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.Table

@Serializable
data class Task(
    val id: Int,
    val title: String,
    val description: String?,
    val userId: Int,
    val completed: Boolean
)

// Таблица задач для базы данных
object Tasks : Table() {
    val id = integer("id").autoIncrement()
    val title = varchar("title", 100)
    val description = text("description").nullable()
    val userId = integer("user_id")
    val completed = bool("completed").default(false)
    override val primaryKey = PrimaryKey(id)
}