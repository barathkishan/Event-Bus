package io.github.barathkishan.eventbus;

/**
 * Type alias for backward compatibility.
 * 
 * @deprecated Use {@link io.github.barathkishan.eventbus.compat.EventBusExceptionHandler} or 
 *             {@link io.github.barathkishan.eventbus.common.EventBusExceptionHandler} instead
 */
@Deprecated(forRemoval = false, since = "2.0.0")
public interface EventBusExceptionHandler extends io.github.barathkishan.eventbus.compat.EventBusExceptionHandler {
    // All methods inherited from compat.EventBusExceptionHandler
}

