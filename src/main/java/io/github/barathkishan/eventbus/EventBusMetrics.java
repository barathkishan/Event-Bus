package io.github.barathkishan.eventbus;

/**
 * Type alias for backward compatibility.
 * 
 * @deprecated Use {@link io.github.barathkishan.eventbus.compat.EventBusMetrics} or 
 *             {@link io.github.barathkishan.eventbus.common.EventBusMetrics} instead
 */
@Deprecated(forRemoval = false, since = "2.0.0")
public interface EventBusMetrics extends io.github.barathkishan.eventbus.compat.EventBusMetrics {
    // All methods inherited from compat.EventBusMetrics
}

