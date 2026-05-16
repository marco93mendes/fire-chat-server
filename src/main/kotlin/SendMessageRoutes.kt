package com.piomendes

import com.google.firebase.messaging.FirebaseMessaging
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receiveNullable
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.sendNotification() {
    route("/send") {
        post {
            println("Client connected. Requisition: \"\\send\"")

            val body = call.receiveNullable<SendMessageDto>() ?: kotlin.run {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }

            println("Title: ${body.notification.title}\nBody: ${body.notification.body}")

            try {
                println("Sending message to FCM...")
                FirebaseMessaging.getInstance().send(body.toMessage())
                println("FCM OK")
                call.respond(HttpStatusCode.OK)
                println("RESPONSE OK")

            } catch (e: Exception) {
                println("Error sending FCM | ${e.message}")
                call.respond(HttpStatusCode.InternalServerError, e.message ?: "Internal server error")
            }
        }
    }

    route("/broadcast") {
        post {
            val body = call.receiveNullable<SendMessageDto>() ?: kotlin.run {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }
            try {
                FirebaseMessaging.getInstance().send(body.toMessage())
                call.respond(HttpStatusCode.OK)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, e.message ?: "Internal server error")
            }
        }
    }

}