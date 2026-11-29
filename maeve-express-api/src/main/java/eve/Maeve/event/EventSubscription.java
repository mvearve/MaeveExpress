package eve.Maeve.event;

/** Handle used to inspect or cancel one event subscription. */
public interface EventSubscription extends AutoCloseable {
    /** Returns true while this subscription is active. */
    boolean isActive();
    /** Removes this subscription. Safe to call more than once. */
    @Override void close();
}
