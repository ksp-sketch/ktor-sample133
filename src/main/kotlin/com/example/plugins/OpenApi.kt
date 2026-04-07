package com.example.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.openapi.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.routing.*

fun Application.configureOpenAPI() {
    routing {
        // Swagger UI будет доступен по адресу /swagger
        swaggerUI(path = "swagger", swaggerFile = "openapi.json")

        // OpenAPI спецификация в JSON формате
        openAPI(path = "openapi.json", swaggerFile = "openapi.json") {
            title = "Task Manager API"
            version = "1.0.0"
            description = "API с JWT авторизацией, ролями и WebSocket чатом"
        }
    }
}