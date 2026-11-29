package eve.integration;

import java.util.Optional;

/** Optional bridge exposing ProtocolLib's ProtocolManager without forcing it on API consumers. */
public interface ProtocolLibHook extends IntegrationHook {
    /** Returns ProtocolLib's manager when the dependency is active. Cast to ProtocolManager when needed. */
    Optional<Object> protocolManager();

    /** Returns the installed ProtocolLib plugin version, or an empty string when unavailable. */
    String libraryVersion();
}
