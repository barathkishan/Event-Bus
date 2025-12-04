package io.github.barathkishan.eventbus.compat;

/**
 * Priority levels for event listeners.
 * 
 * <p>This class provides backward compatibility.
 * New code should use {@link io.github.barathkishan.eventbus.common.Priority} directly.
 * 
 * @deprecated Use {@link io.github.barathkishan.eventbus.common.Priority} instead
 */
@Deprecated(forRemoval = false, since = "2.0.0")
public enum Priority {
    /**
     * Highest priority - listeners are invoked first
     */
    HIGH(100),
    
    /**
     * Normal/default priority
     */
    NORMAL(50),
    
    /**
     * Lowest priority - listeners are invoked last
     */
    LOW(10);
    
    private final int value;
    
    Priority(int value) {
        this.value = value;
    }
    
    /**
     * Returns the numeric value of this priority.
     * Higher values indicate higher priority.
     *
     * @return the priority value
     */
    public int getValue() {
        return value;
    }
    
    /**
     * Converts to the common Priority enum.
     *
     * @return the corresponding common.Priority value
     */
    public io.github.barathkishan.eventbus.common.Priority toCommon() {
        return switch (this) {
            case HIGH -> io.github.barathkishan.eventbus.common.Priority.HIGH;
            case NORMAL -> io.github.barathkishan.eventbus.common.Priority.NORMAL;
            case LOW -> io.github.barathkishan.eventbus.common.Priority.LOW;
        };
    }
}

