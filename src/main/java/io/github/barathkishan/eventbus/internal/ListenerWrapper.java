package io.github.barathkishan.eventbus.internal;

import io.github.barathkishan.eventbus.common.EventListener;
import io.github.barathkishan.eventbus.common.Priority;

import java.util.function.Predicate;
import java.util.Objects;

/**
 * Internal wrapper for event listeners that includes priority and optional filter.
 * 
 * <p><b>This class is internal API and should not be used outside the eventbus package.</b>
 * It is public only for cross-package access within the eventbus implementation.
 *
 * @param <E> the event type
 */
public final class ListenerWrapper<E> {
    private final EventListener<E> listener;
    private final Priority priority;
    private final Predicate<E> filter;
    
    public ListenerWrapper(EventListener<E> listener, Priority priority, Predicate<E> filter) {
        this.listener = Objects.requireNonNull(listener, "Listener cannot be null");
        this.priority = Objects.requireNonNull(priority, "Priority cannot be null");
        this.filter = filter; // null is allowed (means accept all)
    }
    
    public EventListener<E> getListener() {
        return listener;
    }
    
    public Priority getPriority() {
        return priority;
    }
    
    public boolean matches(E event) {
        return filter == null || filter.test(event);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ListenerWrapper<?> that = (ListenerWrapper<?>) o;
        return listener.equals(that.listener);
    }
    
    @Override
    public int hashCode() {
        return listener.hashCode();
    }
    
    @Override
    public String toString() {
        return "ListenerWrapper{priority=" + priority + ", hasFilter=" + (filter != null) + "}";
    }
}

