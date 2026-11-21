package com.michaelpfefferconsulting

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption

class ProcessedEventStore(private val path: Path) {
    private val eventIds = if (Files.exists(path)) {
        Files.readAllLines(path).toHashSet()
    } else {
        hashSetOf()
    }

    @Synchronized
    fun recordIfNew(eventId: String): Boolean {
        if (eventId in eventIds) return false

        Files.writeString(
            path,
            "$eventId\n",
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        )
        eventIds.add(eventId)
        return true
    }
}