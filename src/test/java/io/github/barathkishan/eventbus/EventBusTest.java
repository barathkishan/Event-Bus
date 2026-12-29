package io.github.barathkishan.eventbus;

import io.github.barathkishan.eventbus.common.Priority;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventBusTest {

    record UserCreated(String username) {
    }

    record OrderPlaced(String orderId) {
    }

    private EventBus eventBus;

    @AfterEach
    void tearDown() {
        if (eventBus != null && !eventBus.isShutdown()) {
            eventBus.shutdown();
        }
    }

    @Test
    void publishDeliversToSubscriberOfMatchingType() throws Exception {
        eventBus = EventBus.builder().build();
        CountDownLatch delivered = new CountDownLatch(1);
        AtomicReference<String> received = new AtomicReference<>();

        // Root-package facade + Subscription type, exactly as in the README quick start.
        Subscription subscription = eventBus.subscribe(UserCreated.class, event -> {
            received.set(event.username());
            delivered.countDown();
        });

        eventBus.publish(new UserCreated("alice"));

        assertTrue(delivered.await(5, TimeUnit.SECONDS), "listener was not invoked");
        assertEquals("alice", received.get());
        subscription.close();
    }

    @Test
    void publishDoesNotDeliverToSubscribersOfOtherTypes() throws Exception {
        eventBus = EventBus.builder().build();
        List<String> received = new CopyOnWriteArrayList<>();
        eventBus.subscribe(OrderPlaced.class, event -> received.add(event.orderId()));

        eventBus.publishSync(new UserCreated("alice"), Duration.ofSeconds(5));

        assertTrue(received.isEmpty());
    }

    @Test
    void publishIsAsynchronous() throws Exception {
        eventBus = EventBus.builder().executor(Executors.newSingleThreadExecutor()).build();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(1);

        eventBus.subscribe(UserCreated.class, event -> {
            started.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            finished.countDown();
        });

        eventBus.publish(new UserCreated("alice"));

        assertTrue(started.await(5, TimeUnit.SECONDS), "listener never started");
        assertEquals(1, finished.getCount(), "publish blocked until the listener finished");
        release.countDown();
        assertTrue(finished.await(5, TimeUnit.SECONDS), "listener never finished");
    }

    @Test
    void listenerExceptionIsIsolatedAndRoutedToExceptionHandler() throws Exception {
        CountDownLatch handled = new CountDownLatch(1);
        AtomicReference<Throwable> handledError = new AtomicReference<>();
        AtomicReference<Object> handledEvent = new AtomicReference<>();
        eventBus = EventBus.builder()
                .executor(Executors.newSingleThreadExecutor())
                .exceptionHandler((exception, context) -> {
                    handledError.set(exception);
                    handledEvent.set(context.event());
                    handled.countDown();
                })
                .build();

        List<String> received = new CopyOnWriteArrayList<>();
        eventBus.subscribe(UserCreated.class, event -> {
            throw new IllegalStateException("boom");
        });
        eventBus.subscribe(UserCreated.class, event -> received.add(event.username()));

        UserCreated event = new UserCreated("alice");
        eventBus.publishSync(event, Duration.ofSeconds(5));

        assertTrue(handled.await(5, TimeUnit.SECONDS), "exception handler was not invoked");
        assertEquals("boom", handledError.get().getMessage());
        assertEquals(event, handledEvent.get());
        assertEquals(List.of("alice"), received, "healthy listener must still receive the event");
    }

    @Test
    void unsubscribeStopsDeliveryAndCloseIsIdempotent() throws Exception {
        eventBus = EventBus.builder().build();
        List<String> received = new CopyOnWriteArrayList<>();
        Subscription subscription = eventBus.subscribe(UserCreated.class, event -> received.add(event.username()));

        eventBus.publishSync(new UserCreated("alice"), Duration.ofSeconds(5));
        subscription.close();
        subscription.close();
        eventBus.publishSync(new UserCreated("bob"), Duration.ofSeconds(5));

        assertEquals(List.of("alice"), received);
    }

    @Test
    void filterAndPriorityAreHonoured() throws Exception {
        eventBus = EventBus.builder().executor(Executors.newSingleThreadExecutor()).build();
        List<String> order = new CopyOnWriteArrayList<>();

        eventBus.subscribe(UserCreated.class, event -> order.add("low:" + event.username()), Priority.LOW);
        eventBus.subscribe(UserCreated.class, event -> order.add("high:" + event.username()), Priority.HIGH);
        eventBus.subscribe(UserCreated.class, event -> event.username().startsWith("a"),
                event -> order.add("filtered:" + event.username()));

        eventBus.publishSync(new UserCreated("alice"), Duration.ofSeconds(5));
        eventBus.publishSync(new UserCreated("bob"), Duration.ofSeconds(5));

        assertEquals(
                List.of("high:alice", "filtered:alice", "low:alice", "high:bob", "low:bob"),
                order);
    }

    @Test
    void shutdownRejectsPublishAndSubscribe() {
        eventBus = EventBus.builder().build();
        Subscription subscription = eventBus.subscribe(UserCreated.class, event -> {
        });

        assertFalse(eventBus.isShutdown());
        eventBus.shutdown();
        eventBus.shutdown();

        assertTrue(eventBus.isShutdown());
        assertThrows(IllegalStateException.class, () -> eventBus.publish(new UserCreated("alice")));
        assertThrows(IllegalStateException.class,
                () -> eventBus.subscribe(UserCreated.class, event -> {
                }));
        // Closing a subscription after shutdown must not throw (documented idempotent).
        subscription.close();
    }
}
