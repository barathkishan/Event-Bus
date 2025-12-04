package io.github.barathkishan.eventbus.publisher;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

/**
 * Interface for publishing events.
 * This interface separates publishing concerns from the main EventBus.
 */
public interface Publisher {

    /**
     * Publishes an event asynchronously to all subscribed listeners.
     * 
     * <p>This method announces that an event has occurred. All listeners that have
     * subscribed to this event type will be notified asynchronously. This method
     * returns immediately after scheduling the event dispatch.
     *
     * @param event the event instance to publish (must not be null)
     * @throws IllegalStateException      if the EventBus is shut down
     * @throws IllegalArgumentException   if event is null
     * @throws java.util.concurrent.RejectedExecutionException if the executor rejects the task
     */
    void publish(Object event);

    /**
     * Publishes an event asynchronously to all subscribed listeners.
     * 
     * <p>This is an explicit async version of {@link #publish(Object)}. The event
     * is dispatched to listeners in background threads without blocking the caller.
     * Listeners are invoked asynchronously, so their execution order is not guaranteed.
     *
     * @param event the event instance to publish (must not be null)
     * @throws IllegalStateException      if the EventBus is shut down
     * @throws IllegalArgumentException   if event is null
     * @throws java.util.concurrent.RejectedExecutionException if the executor rejects the task
     */
    void publishAsync(Object event);

    /**
     * Publishes an event synchronously to all subscribed listeners.
     * 
     * <p>This method blocks the calling thread until all listeners have finished
     * processing the event. This is useful when you need to ensure listeners have
     * completed before continuing, or when testing.
     * 
     * <p><b>Note:</b> Priority ordering is guaranteed only with synchronous publishing.
     *
     * @param event the event instance to publish (must not be null)
     * @throws IllegalStateException if the EventBus is shut down
     * @throws IllegalArgumentException if event is null
     * @throws TimeoutException       if the operation times out (default: 30 seconds)
     * @throws InterruptedException   if the current thread is interrupted while waiting
     */
    void publishSync(Object event) throws InterruptedException, TimeoutException;

    /**
     * Publishes an event synchronously to all subscribed listeners with a timeout.
     * 
     * <p>This method blocks the calling thread until all listeners have finished
     * processing the event or the timeout expires.
     *
     * @param event   the event instance to publish (must not be null)
     * @param timeout the maximum time to wait (must not be null, must be positive)
     * @throws IllegalStateException if the EventBus is shut down
     * @throws IllegalArgumentException if event is null or timeout is null/negative
     * @throws TimeoutException       if the operation times out
     * @throws InterruptedException   if the current thread is interrupted while waiting
     */
    void publishSync(Object event, Duration timeout) throws InterruptedException, TimeoutException;
}

