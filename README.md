# Event Bus

[![Maven Central](https://img.shields.io/maven-central/v/io.github.barathkishan/event-bus.svg?label=Maven%20Central)](https://search.maven.org/search?q=g:%22io.github.barathkishan%22%20AND%20a:%22event-bus%22)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

A lightweight, type-safe, asynchronous in-memory event bus for Java 17+.

## Overview

`event-bus` provides a simple mechanism for decoupling components in a Java application. It allows components to publish events and subscribe to them without knowing about each other. It is designed to be a "mini Kafka" for in-memory communication within a single JVM.

## Features

*   **Asynchronous Dispatch**: Events are dispatched to listeners asynchronously using an `ExecutorService`.
*   **Type-Safe**: Subscriptions are based on event types (classes).
*   **Thread-Safe**: Safe for concurrent use by multiple threads.
*   **Exception Handling**: Configurable exception handling for listeners.
*   **Metrics**: Hooks for monitoring event processing.
*   **No External Dependencies**: Only depends on SLF4J API.

## Requirements

*   Java 17 or higher
*   Maven 3.6+ (for building)

## Installation

Add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>io.github.barathkishan</groupId>
    <artifactId>event-bus</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Usage

### Quick Start

```java
import io.github.barathkishan.eventbus.EventBus;
import io.github.barathkishan.eventbus.Subscription;

public class QuickStart {
    public static void main(String[] args) {
        // 1. Create EventBus
        EventBus eventBus = EventBus.builder().build();

        // 2. Define an event
        record UserCreatedEvent(String username) {}

        // 3. Subscribe
        Subscription subscription = eventBus.subscribe(UserCreatedEvent.class, event -> {
            System.out.println("User created: " + event.username());
        });

        // 4. Publish
        eventBus.publish(new UserCreatedEvent("alice"));

        // 5. Cleanup
        subscription.close();
        eventBus.shutdown();
    }
}
```

### Advanced Configuration

You can customize the `EventBus` using the builder:

```java
import java.util.concurrent.Executors;

EventBus eventBus = EventBus.builder()
    .executor(Executors.newFixedThreadPool(4))
    .exceptionHandler((exception, context) -> {
        System.err.println("Error processing " + context.event());
        exception.printStackTrace();
    })
    .build();
```

## Building & Testing

```bash
mvn test
```

Requires Java 17+. A GitHub Actions workflow running the test suite on
JDK 17 and 21 is proposed in `docs/ci.yml.proposed` (move it to
`.github/workflows/ci.yml` to enable it).

## Contributing

Contributions are welcome! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## License

Apache License 2.0
