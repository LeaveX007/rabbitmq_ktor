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
import java.util.UUID

fun Application.configureProducer() {
    routing {
        rabbitmq {
            get("/shipping/{repeat}/{times}") {
                val repeat = call.parameters["repeat"]!!.toInt()
                val times = call.parameters["times"]?.toInt() ?: 1
                val scope = CoroutineScope(Dispatchers.Default)
                scope.launch {
                    repeat(repeat) { index ->
                        val eventId = UUID.randomUUID().toString()
                        repeat(times) { attempt ->
                            val action = if (attempt == 0) "Erstversand" else "Simulierter Retry"
                            log.info(
                                "Producer | $action (${attempt + 1}/$times) | SKU-$index | Event-ID $eventId"
                            )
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
                                        eventId = eventId,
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
}
