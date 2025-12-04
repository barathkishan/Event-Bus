package io.github.barathkishan.eventbus.compat;

/**
 * Interface for monitoring EventBus activities.
 * 
 * <p>This interface provides backward compatibility.
 * New code should use {@link io.github.barathkishan.eventbus.common.EventBusMetrics} directly.
 * 
 * @deprecated Use {@link io.github.barathkishan.eventbus.common.EventBusMetrics} instead
 */
@Deprecated(forRemoval = false, since = "2.0.0")
public interface EventBusMetrics extends io.github.barathkishan.eventbus.common.EventBusMetrics {
    // All methods inherited from common.EventBusMetrics
}

