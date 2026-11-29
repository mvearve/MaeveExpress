package eve.Maeve.event;

import java.util.function.Consumer;

/** Lightweight typed event bus for communication between consumer modules. */
public interface EventBus {
    /**
     * Subscribes to an event type. Supertype subscriptions also receive subtype events.
     * @param eventType event class
     * @param priority listener dispatch priority
     * @param listener event consumer
     * @param <T> event type
     * @return an idempotent subscription handle
     */
    <T> EventSubscription subscribe(Class<T> eventType, EventPriority priority, Consumer<? super T> listener);
    /** Dispatches an event to matching active listeners in priority order. */
    void post(Object event);
    /** Removes every subscription from the event bus. */
    void clear();
}
