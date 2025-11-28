package io.github.barathkishan.eventbus.examples;

import io.github.barathkishan.eventbus.EventBus;
import io.github.barathkishan.eventbus.Subscription;

import java.util.concurrent.TimeUnit;

public class ExampleUsage {

    // 1. Define Event Types
    record OrderCreatedEvent(String orderId, double amount) {
    }

    record EmailSentEvent(String email, String content) {
    }

    public static void main(String[] args) throws InterruptedException {
        // 2. Create EventBus
        EventBus eventBus = EventBus.builder().build();

        // 3. Subscribe Listeners
        Subscription orderSubscription = eventBus.subscribe(OrderCreatedEvent.class, event -> {
            System.out.println("[OrderService] Processing order: " + event.orderId());
            // Simulate work
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // Chain event
            eventBus.publish(new EmailSentEvent("user@example.com", "Order " + event.orderId() + " confirmed"));
        });

        Subscription emailSubscription = eventBus.subscribe(EmailSentEvent.class, event -> {
            System.out.println("[EmailService] Email sent to " + event.email());
        });

        // 4. Publish Events
        System.out.println("Publishing OrderCreatedEvent...");
        eventBus.publish(new OrderCreatedEvent("ORD-123", 99.99));

        // Wait for async processing
        Thread.sleep(1000);

        // 5. Unsubscribe
        orderSubscription.close();
        emailSubscription.close();

        // 6. Shutdown
        eventBus.shutdown();
        System.out.println("EventBus shut down.");
    }
}
