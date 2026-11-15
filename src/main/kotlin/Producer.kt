package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicProperties
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicPublish
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun Application.configureProducer() {
    routing {
        rabbitmq {
            get("/shipping/{times}") {
                val times = call.parameters["times"]!!.toInt()
                val scope = CoroutineScope(Dispatchers.Default)
                scope.launch {
                    repeat(times) { repeat ->
                        basicPublish {
                            exchange = "shipping-exchange"
                            routingKey = "shipping-key"
                            properties = basicProperties {
                                correlationId = "jetbrains"
                                type = "plugin"
                                headers = mapOf("ktor" to "rabbitmq")
                            }
                            message {
                                ItemModel(
                                    id = repeat,
                                    name = "SKU-$repeat"
                                )
                            }
                        }
                    }
                }
                call.respond(HttpStatusCode.OK)
            }
        }
    }
}