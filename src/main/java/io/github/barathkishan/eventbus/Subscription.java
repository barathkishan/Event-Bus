package io.github.barathkishan.eventbus;

/**
 * Represents a subscription to the EventBus.
 * Can be used to unsubscribe the listener.
 */
public interface Subscription extends AutoCloseable {

    /**
     * Unsubscribes the listener associated with this subscription.
     * After calling this, the listener will no longer receive events.
     */
    @Override
    void close();
}
