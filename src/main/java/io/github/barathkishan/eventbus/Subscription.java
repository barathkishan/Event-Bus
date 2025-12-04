package io.github.barathkishan.eventbus;

/**
 * Type alias for backward compatibility.
 * 
 * @deprecated Use {@link io.github.barathkishan.eventbus.compat.Subscription} or 
 *             {@link io.github.barathkishan.eventbus.subscriber.Subscription} instead
 */
@Deprecated(forRemoval = false, since = "2.0.0")
public interface Subscription extends io.github.barathkishan.eventbus.compat.Subscription {
    // All methods inherited from compat.Subscription
}

