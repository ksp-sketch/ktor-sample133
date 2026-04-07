package com.example.plugins

import com.example.models.*
import com.example.services.AuthService
import com.example.services.TaskService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(authService: AuthService, taskService: TaskService) {
    routing {

        // ========== Публичные маршруты (без авторизации) ==========

        // Регистрация
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val token = authService.register(request)

            if (token != null) {
                call.respond(HttpStatusCode.Created, LoginResponse(token, request.username, "user"))
            } else {
                call.respond(HttpStatusCode.Conflict, "Username already exists")
            }
        }

        // Вход
        post("/login") {
            val request = call.receive<LoginRequest>()
            val token = authService.login(request)

            if (token != null) {
                val user = authService.getUserFromToken(token)!!
                call.respond(HttpStatusCode.OK, LoginResponse(token, user.username, user.role))
            } else {
                call.respond(HttpStatusCode.Unauthorized, "Invalid credentials")
            }
        }

        // ========== Защищённые маршруты (требуют JWT токен) ==========

        authenticate("auth-jwt") {

            // Работа с задачами
            route("/tasks") {

                // Получить все задачи (админ видит все, пользователь только свои)
                get {
                    val principal = call.principal<JWTPrincipal>()!!
                    val userId = principal.payload.subject.toIntOrNull()!!
                    val role = principal.payload.getClaim("role").asString()

                    val tasks = if (role == "admin") {
                        taskService.getAllTasks()
                    } else {
                        taskService.getTasksForUser(userId)
                    }

                    call.respond(tasks)
                }

                // Создать задачу
                post {
                    val userId = call.principal<JWTPrincipal>()!!.payload.subject.toIntOrNull()!!
                    val request = call.receive<CreateTaskRequest>()
                    val task = taskService.createTask(request.title, request.description, userId)

                    if (task != null) {
                        call.respond(HttpStatusCode.Created, task)
                    } else {
                        call.respond(HttpStatusCode.BadRequest, "Failed to create task")
                    }
                }

                // Получить задачу по ID
                get("/{id}") {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: throw IllegalArgumentException("Invalid task id")

                    val principal = call.principal<JWTPrincipal>()!!
                    val userId = principal.payload.subject.toIntOrNull()!!
                    val role = principal.payload.getClaim("role").asString()

                    val task = taskService.getTaskById(id)
                        ?: return@get call.respond(HttpStatusCode.NotFound, "Task not found")

                    // Проверка прав: админ может всё, пользователь только свои задачи
                    if (role != "admin" && task.userId != userId) {
                        call.respond(HttpStatusCode.Forbidden, "Access denied")
                    } else {
                        call.respond(task)
                    }
                }

                // Обновить задачу
                put("/{id}") {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: throw IllegalArgumentException("Invalid task id")

                    val request = call.receive<UpdateTaskRequest>()

                    val principal = call.principal<JWTPrincipal>()!!
                    val userId = principal.payload.subject.toIntOrNull()!!
                    val role = principal.payload.getClaim("role").asString()

                    val task = taskService.getTaskById(id)
                        ?: return@put call.respond(HttpStatusCode.NotFound, "Task not found")

                    if (role != "admin" && task.userId != userId) {
                        call.respond(HttpStatusCode.Forbidden, "Access denied")
                    } else {
                        val updated = taskService.updateTask(id, request.title, request.description, request.completed)
                        if (updated) {
                            call.respond(HttpStatusCode.OK, "Task updated")
                        } else {
                            call.respond(HttpStatusCode.BadRequest, "Failed to update task")
                        }
                    }
                }

                // Удалить задачу
                delete("/{id}") {
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: throw IllegalArgumentException("Invalid task id")

                    val principal = call.principal<JWTPrincipal>()!!
                    val userId = principal.payload.subject.toIntOrNull()!!
                    val role = principal.payload.getClaim("role").asString()

                    val task = taskService.getTaskById(id)
                        ?: return@delete call.respond(HttpStatusCode.NotFound, "Task not found")

                    if (role != "admin" && task.userId != userId) {
                        call.respond(HttpStatusCode.Forbidden, "Access denied")
                    } else {
                        val deleted = taskService.deleteTask(id)
                        if (deleted) {
                            call.respond(HttpStatusCode.NoContent)
                        } else {
                            call.respond(HttpStatusCode.BadRequest, "Failed to delete task")
                        }
                    }
                }
            }
        }
    }
}