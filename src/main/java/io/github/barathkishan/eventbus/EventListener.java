package io.github.barathkishan.eventbus;

/**
 * Type alias for backward compatibility.
 * 
 * @deprecated Use {@link io.github.barathkishan.eventbus.compat.EventListener} or 
 *             {@link io.github.barathkishan.eventbus.common.EventListener} instead
 * 
 * @param <E> the type of event to handle
 */
@Deprecated(forRemoval = false, since = "2.0.0")
@FunctionalInterface
public interface EventListener<E> extends io.github.barathkishan.eventbus.compat.EventListener<E> {
    // All methods inherited from compat.EventListener
}

