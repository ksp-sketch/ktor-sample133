package com.example.services

import com.example.models.Task
import com.example.repositories.TaskRepository

class TaskService(
    private val taskRepository: TaskRepository
) {

    fun createTask(title: String, description: String?, userId: Int): Task? {
        return taskRepository.createTask(title, description, userId)
    }

    fun getTaskById(id: Int): Task? {
        return taskRepository.findById(id)
    }

    fun getAllTasks(): List<Task> {
        return taskRepository.findAll()
    }

    fun getTasksForUser(userId: Int): List<Task> {
        return taskRepository.findAll(onlyForUserId = userId)
    }

    fun updateTask(id: Int, title: String?, description: String?, completed: Boolean?): Boolean {
        return taskRepository.updateTask(id, title, description, completed)
    }

    fun deleteTask(id: Int): Boolean {
        return taskRepository.deleteTask(id)
    }
}