# rabbitmq_ktor

Eine Kotlin-/Ktor-Beispielanwendung, die Versandnachrichten über RabbitMQ veröffentlicht und konsumiert. Sie simuliert wiederholte Zustellungen und erkennt Duplikate anhand einer Event-ID. Die Nachrichten werden mit kotlinx.serialization als JSON verarbeitet.

## Voraussetzungen

- JDK 21
- Docker und Docker Compose für RabbitMQ
- Bei aktiviertem Consumer: ein vorhandenes, beschreibbares Verzeichnis `C:/temp` für die Datei `processed-events.txt` (der Pfad ist im Code fest hinterlegt)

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

`GET /shipping/{repeat}/{times}` startet die Veröffentlichung von `{repeat}` unterschiedlichen Events. Bei positiven Werten für `times` wird jedes Event `{times}`-mal gesendet: einmal als Erstversand und anschließend als simulierte Wiederholung. Beispiel:

```http
GET http://localhost:8080/shipping/1/3
```

Dieses Beispiel sendet ein Event dreimal mit derselben zufällig erzeugten Event-ID. Unterschiedliche Events erhalten fortlaufende IDs ab `0` und Namen wie `SKU-0`:

```json
{"id": 0, "eventId": "550e8400-e29b-41d4-a716-446655440000", "name": "SKU-0"}
```

Die Antwort `200 OK` wird unabhängig vom Abschluss und Erfolg der asynchronen Veröffentlichung zurückgegeben.

In `request/SendShipping.http` liegen ausführbare Beispielanfragen mit unterschiedlichen Event- und Wiederholungszahlen. Sie sind durch `###` getrennt.

## Konfiguration

In `src/main/resources/application.yaml` stehen der HTTP-Port, die RabbitMQ-Verbindungsadresse und die Consumer-Einstellung. Standardmäßig verbindet sich die Anwendung mit `amqp://user:password@localhost:5672`; der Consumer ist aktiviert. Mit `consumer.enabled: false` lässt er sich deaktivieren.

Der Consumer protokolliert neue Events und überspringt bekannte Event-IDs. Er lädt bereits gespeicherte IDs beim Start aus `C:/temp/processed-events.txt` und hängt neue IDs dort an; das Verzeichnis muss vorher existieren. Der Pfad ist in `src/main/kotlin/Consumer.kt` festgelegt und muss für andere Umgebungen angepasst werden. Der Consumer verwendet automatische Bestätigung (`autoAck`); die Duplikaterkennung ist daher keine Garantie für eine zuverlässige Verarbeitung.

Die Anwendung richtet den Direct Exchange `shipping-exchange`, die Queue `shipping-queue` und den Routing Key `shipping-key` ein. Zusätzlich sind der Dead-Letter Exchange `dlx`, die Queue `dlq` und der Routing Key `dlq-dlx` konfiguriert.

Die angegebenen Zugangsdaten sind nur für die lokale Entwicklung gedacht und sollten für andere Umgebungen angepasst werden.

## Build und Tests

```bash
./gradlew build
./gradlew test
```

Unter Windows entsprechend `gradlew.bat build` und `gradlew.bat test` verwenden.
