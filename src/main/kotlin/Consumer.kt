package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicConsume
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.github.damir.denis.tudor.ktor.server.rabbitmq.rabbitMQ
import io.ktor.server.application.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

fun Application.configureConsumer() {
    val consumerEnabled = environment
        .config
        .property("consumer.enabled")
        .getString()
        .toBoolean()
    if (consumerEnabled) {
        log.info("RabbitMQ consumer is enabled")
        routing {
            rabbitmq {
                basicConsume {
                    autoAck = true
                    queue = "shipping-queue"
                    dispatcher = Dispatchers.rabbitMQ
                    coroutinePollSize = 100

                    deliverCallback<ItemModel> { item ->
                        log.info("Received as Message: ${item.body}")
                        delay(30.milliseconds)
                    }

                    deliverFailureCallback { message ->
                        log.info(
                            "Received undeliverable message (deserialization failed): ${
                                message.body.toString(
                                    Charsets.UTF_8
                                )
                            }"
                        )
                    }
                }
            }
        }
    } else {
        log.info("RabbitMQ consumer is disabled")
    }
}