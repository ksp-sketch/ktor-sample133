package com.example.plugins

import com.example.models.ChatMessage
import io.ktor.server.application.*
import io.ktor.server.routing.routing
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

fun Application.configureWebSocket() {
    // Хранилище активных сессий
    val sessions = ConcurrentHashMap<String, DefaultWebSocketSession>()

    install(WebSockets) {
        pingPeriod = java.time.Duration.ofSeconds(15)
        timeout = java.time.Duration.ofSeconds(15)
    }

    routing {
        webSocket("/chat") {
            val username = call.request.queryParameters["username"] ?: "anonymous"
            sessions[username] = this

            try {
                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val text = frame.readText()
                        val message = ChatMessage(username, text)
                        val json = Json.encodeToString(ChatMessage.serializer(), message)

                        // Отправляем сообщение всем подключённым пользователям
                        sessions.values.forEach { session ->
                            session.send(Frame.Text(json))
                        }
                    }
                }
            } catch (e: ClosedReceiveChannelException) {
                // Клиент отключился
            } finally {
                sessions.remove(username)
            }
        }
    }
}