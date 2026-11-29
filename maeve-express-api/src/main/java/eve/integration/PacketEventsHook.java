package eve.integration;

import java.util.Optional;

/** Optional bridge exposing PacketEvents' API without forcing it on API consumers. */
public interface PacketEventsHook extends IntegrationHook {
    /** Returns PacketEvents' API instance when initialized. Cast to the PacketEvents API when needed. */
    Optional<Object> api();

    /** Returns the installed PacketEvents plugin version, or an empty string when unavailable. */
    String libraryVersion();
}
