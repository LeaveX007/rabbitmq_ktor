# rabbitmq_ktor

Eine Kotlin-/Ktor-Beispielanwendung, die Versandnachrichten über RabbitMQ veröffentlicht und optional konsumiert. Die Nachrichten werden mit kotlinx.serialization als JSON verarbeitet.

## Voraussetzungen

- JDK 21
- Docker und Docker Compose für RabbitMQ

## Start

1. Erstelle die Datei `docker/.env` mit Zugangsdaten, die zur Standardkonfiguration der Anwendung passen:

   ```dotenv
   RABBITMQ_DEFAULT_USER=user
   RABBITMQ_DEFAULT_PASS=password
   ```

2. Starte RabbitMQ im Projektverzeichnis:

   ```bash
   docker compose -f docker/docker-compose.yaml up -d
   ```

3. Starte die Anwendung:

   ```bash
   ./gradlew run
   ```

   Unter Windows verwende `gradlew.bat run`. Der Server läuft auf `http://localhost:8080`; die RabbitMQ-Verwaltungsoberfläche ist unter `http://localhost:15672` erreichbar.

Zum Stoppen von RabbitMQ: `docker compose -f docker/docker-compose.yaml down`.

## Verwendung

`GET /shipping/{times}` startet die Veröffentlichung von `{times}` Nachrichten. Beispiel:

```http
GET http://localhost:8080/shipping/3
```

Die Nachrichten enthalten fortlaufende IDs ab `0` und Namen wie `SKU-0`:

```json
{"id": 0, "name": "SKU-0"}
```

Die Antwort `200 OK` wird unabhängig vom Abschluss der asynchronen Veröffentlichung zurückgegeben.

In `request/SendShipping.http` liegen ausführbare Beispielanfragen für 10, 100, 1.000 und 10.000 Nachrichten. Sie rufen alle denselben Endpunkt mit unterschiedlichen Werten für `times` auf und sind durch `###` getrennt.

## Konfiguration

In `src/main/resources/application.yaml` stehen der HTTP-Port, die RabbitMQ-Verbindungsadresse und die Consumer-Einstellung. Standardmäßig verbindet sich die Anwendung mit `amqp://user:password@localhost:5672`; der Consumer ist deaktiviert. Setze `consumer.enabled` auf `true`, um empfangene Nachrichten im Anwendungslog auszugeben. Der Consumer verwendet automatische Bestätigung (`autoAck`).

Die Anwendung richtet den Direct Exchange `shipping-exchange`, die Queue `shipping-queue` und den Routing Key `shipping-key` ein. Zusätzlich sind der Dead-Letter Exchange `dlx`, die Queue `dlq` und der Routing Key `dlq-dlx` konfiguriert.

Die angegebenen Zugangsdaten sind nur für die lokale Entwicklung gedacht und sollten für andere Umgebungen angepasst werden.

## Build und Tests

```bash
./gradlew build
./gradlew test
```

Unter Windows entsprechend `gradlew.bat build` und `gradlew.bat test` verwenden.
