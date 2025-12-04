package io.github.barathkishan.eventbus.compat;

/**
 * Represents a subscription to the EventBus.
 * 
 * <p>This interface provides backward compatibility.
 * New code should use {@link io.github.barathkishan.eventbus.subscriber.Subscription} directly.
 * 
 * @deprecated Use {@link io.github.barathkishan.eventbus.subscriber.Subscription} instead
 */
@Deprecated(forRemoval = false, since = "2.0.0")
public interface Subscription extends io.github.barathkishan.eventbus.subscriber.Subscription {
    // All methods inherited from subscriber.Subscription
}

