package io.github.barathkishan.eventbus;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class EventBusTest {

    private EventBus eventBus;

    @BeforeEach
    void setUp() {
        eventBus = EventBus.builder().build();
    }

    @AfterEach
    void tearDown() {
        eventBus.shutdown();
    }

    @Test
    void testBasicSubscribeAndPublish() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> receivedMessage = new AtomicReference<>();

        eventBus.subscribe(String.class, event -> {
            receivedMessage.set(event);
            latch.countDown();
        });

        eventBus.publish("Hello World");

        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals("Hello World", receivedMessage.get());
    }

    @Test
    void testMultipleListeners() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(2);
        List<String> receivedEvents = Collections.synchronizedList(new ArrayList<>());

        eventBus.subscribe(String.class, event -> {
            receivedEvents.add("Listener1: " + event);
            latch.countDown();
        });

        eventBus.subscribe(String.class, event -> {
            receivedEvents.add("Listener2: " + event);
            latch.countDown();
        });

        eventBus.publish("Test");

        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals(2, receivedEvents.size());
        assertTrue(receivedEvents.contains("Listener1: Test"));
        assertTrue(receivedEvents.contains("Listener2: Test"));
    }

    @Test
    void testDifferentEventTypes() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(2);
        AtomicReference<String> stringEvent = new AtomicReference<>();
        AtomicReference<Integer> integerEvent = new AtomicReference<>();

        eventBus.subscribe(String.class, event -> {
            stringEvent.set(event);
            latch.countDown();
        });

        eventBus.subscribe(Integer.class, event -> {
            integerEvent.set(event);
            latch.countDown();
        });

        eventBus.publish("String Event");
        eventBus.publish(123);

        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals("String Event", stringEvent.get());
        assertEquals(123, integerEvent.get());
    }

    @Test
    void testUnsubscribe() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> receivedMessage = new AtomicReference<>();

        Subscription subscription = eventBus.subscribe(String.class, event -> {
            receivedMessage.set(event);
            latch.countDown();
        });

        subscription.close();

        eventBus.publish("Should not be received");

        assertFalse(latch.await(500, TimeUnit.MILLISECONDS));
        assertNull(receivedMessage.get());
    }

    @Test
    void testExceptionHandling() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(2);
        AtomicReference<Throwable> capturedException = new AtomicReference<>();

        EventBus customBus = EventBus.builder()
                .exceptionHandler((exception, context) -> {
                    capturedException.set(exception);
                    latch.countDown();
                })
                .build();

        // Listener that throws exception
        customBus.subscribe(String.class, event -> {
            throw new RuntimeException("Boom!");
        });

        // Another listener that should still run
        customBus.subscribe(String.class, event -> {
            latch.countDown();
        });

        customBus.publish("Trigger");

        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertNotNull(capturedException.get());
        assertEquals("Boom!", capturedException.get().getMessage());

        customBus.shutdown();
    }

    @Test
    void testShutdownBehavior() {
        eventBus.shutdown();
        assertTrue(eventBus.isShutdown());

        assertThrows(IllegalStateException.class, () -> eventBus.publish("Event after shutdown"));
        assertThrows(IllegalStateException.class, () -> eventBus.subscribe(String.class, s -> {
        }));
    }
}
