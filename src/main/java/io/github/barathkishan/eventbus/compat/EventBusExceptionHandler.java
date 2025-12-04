package io.github.barathkishan.eventbus.compat;

/**
 * Interface for handling exceptions thrown by listeners.
 * 
 * <p>This interface provides backward compatibility.
 * New code should use {@link io.github.barathkishan.eventbus.common.EventBusExceptionHandler} directly.
 * 
 * @deprecated Use {@link io.github.barathkishan.eventbus.common.EventBusExceptionHandler} instead
 */
@Deprecated(forRemoval = false, since = "2.0.0")
public interface EventBusExceptionHandler extends io.github.barathkishan.eventbus.common.EventBusExceptionHandler {
    // All methods inherited from common.EventBusExceptionHandler
}

