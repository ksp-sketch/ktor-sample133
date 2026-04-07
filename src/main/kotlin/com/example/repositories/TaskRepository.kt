package com.example.repositories

import com.example.models.Tasks
import com.example.models.Task
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

class TaskRepository {

    fun createTask(title: String, description: String?, userId: Int): Task? = transaction {
        val id = Tasks.insertAndGetId {
            it[this.title] = title
            it[this.description] = description
            it[this.userId] = userId
            it[completed] = false
        }
        findById(id.value)
    }

    fun findById(id: Int): Task? = transaction {
        Tasks.select { Tasks.id eq id }.singleOrNull()?.let {
            Task(
                id = it[Tasks.id],
                title = it[Tasks.title],
                description = it[Tasks.description],
                userId = it[Tasks.userId],
                completed = it[Tasks.completed]
            )
        }
    }

    fun findAll(onlyForUserId: Int? = null): List<Task> = transaction {
        val query = if (onlyForUserId != null) {
            Tasks.select { Tasks.userId eq onlyForUserId }
        } else {
            Tasks.selectAll()
        }
        query.map {
            Task(
                id = it[Tasks.id],
                title = it[Tasks.title],
                description = it[Tasks.description],
                userId = it[Tasks.userId],
                completed = it[Tasks.completed]
            )
        }
    }

    fun updateTask(id: Int, title: String?, description: String?, completed: Boolean?): Boolean = transaction {
        val updates = mutableListOf<Pair<Column<*>, Any?>>()
        title?.let { updates.add(Tasks.title to it) }
        description?.let { updates.add(Tasks.description to it) }
        completed?.let { updates.add(Tasks.completed to it) }

        Tasks.update({ Tasks.id eq id }) { row ->
            updates.forEach { (col, value) ->
                row[col] = value
            }
        } > 0
    }

    fun deleteTask(id: Int): Boolean = transaction {
        Tasks.deleteWhere { Tasks.id eq id } > 0
    }
}
