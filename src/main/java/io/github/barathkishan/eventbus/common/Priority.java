package io.github.barathkishan.eventbus.common;

/**
 * Priority levels for event listeners.
 * Listeners with higher priority are invoked before listeners with lower priority.
 * Listeners with the same priority maintain insertion order.
 */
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
}

