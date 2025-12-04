package io.github.barathkishan.eventbus.compat;

/**
 * A functional interface for handling events.
 * 
 * <p>This interface provides backward compatibility.
 * New code should use {@link io.github.barathkishan.eventbus.common.EventListener} directly.
 * 
 * @param <E> the type of event to handle
 * @deprecated Use {@link io.github.barathkishan.eventbus.common.EventListener} instead
 */
@Deprecated(forRemoval = false, since = "2.0.0")
@FunctionalInterface
public interface EventListener<E> extends io.github.barathkishan.eventbus.common.EventListener<E> {
    // All methods inherited from common.EventListener
}

