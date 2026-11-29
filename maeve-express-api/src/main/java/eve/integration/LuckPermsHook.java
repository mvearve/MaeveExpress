package eve.integration;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Optional bridge for common LuckPerms permission and primary-group lookups. */
public interface LuckPermsHook extends IntegrationHook {
    /** Loads a user's data asynchronously and checks the requested permission. */
    CompletableFuture<Boolean> hasPermission(UUID userId, String permission);

    /** Loads a user's data asynchronously and returns their primary group. */
    CompletableFuture<Optional<String>> primaryGroup(UUID userId);
}
