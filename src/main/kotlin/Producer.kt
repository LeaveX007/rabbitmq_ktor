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
                    repeat(times) { index ->
                        basicPublish {
                            exchange = RabbitmqNames.SHIPPING_EXCHANGE
                            routingKey = RabbitmqNames.SHIPPING_KEY
                            properties = basicProperties {
                                correlationId = "jetbrains"
                                type = "plugin"
                                headers = mapOf("ktor" to "rabbitmq")
                            }
                            message {
                                ItemModel(
                                    id = index,
                                    name = "SKU-$index"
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