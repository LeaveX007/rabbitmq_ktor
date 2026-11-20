package com.michaelpfefferconsulting

import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.basicConsume
import io.github.damir.denis.tudor.ktor.server.rabbitmq.dsl.rabbitmq
import io.github.damir.denis.tudor.ktor.server.rabbitmq.rabbitMQ
import io.ktor.server.application.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap

fun Application.configureConsumer() {
    val consumerEnabled = environment.config.property("consumer.enabled").getString().toBoolean()
    if (!consumerEnabled) {
        log.info("RabbitMQ consumer is disabled")
        return
    }
    val eventLog = LogSerializer(Path.of("C:/temp/processed-events.txt"))
    val seenEventIds = ConcurrentHashMap.newKeySet<String>()
    log.info("Consumer | Wartet auf ${RabbitmqNames.SHIPPING_QUEUE} | Event-IDs werden im Arbeitsspeicher gespeichert")
    routing {
        rabbitmq {
            basicConsume {
                autoAck = true
                queue = RabbitmqNames.SHIPPING_QUEUE
                dispatcher = Dispatchers.rabbitMQ
                coroutinePollSize = 100

                deliverCallback<ItemModel> { item ->
                    if (seenEventIds.add(item.body.eventId)) {
                        eventLog.recordIfNew(item.body.eventId)
                        log.info("Consumer | Verarbeitet (Event-ID neu) | ${item.body.name} | Event-ID ${item.body.eventId}")
                    } else {
                        log.info("Consumer | Duplikat Uebersprungen (Event-ID bekannt) | ${item.body.name} | Event-ID ${item.body.eventId}")
                    }

                    deliverFailureCallback { message ->
                        log.info(
                            "Received undeliverable message (deserialization failed): ${message.body.toString(Charsets.UTF_8)}"
                        )
                    }
                }
            }
        }
    }
}
