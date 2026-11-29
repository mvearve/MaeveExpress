package eve.integration.internal;

import eve.integration.LuckPermsHook;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import org.bukkit.plugin.Plugin;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class LuckPermsHookImpl implements LuckPermsHook {
    private volatile LuckPerms api;

    @Override public String pluginName() { return "LuckPerms"; }

    @Override
    public boolean enable(Plugin dependency) {
        if (dependency == null || !dependency.isEnabled()
                || !dependency.getName().equalsIgnoreCase(pluginName())) return false;
        try {
            api = LuckPermsProvider.get();
            return api != null;
        } catch (IllegalStateException ex) {
            api = null;
            return false;
        }
    }

    @Override public void disable() { api = null; }
    @Override public boolean isEnabled() { return api != null; }

    @Override
    public CompletableFuture<Boolean> hasPermission(UUID userId, String permission) {
        if (userId == null || permission == null || permission.isBlank()) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("userId and permission are required"));
        }
        LuckPerms current = api;
        if (current == null) {
            return CompletableFuture.failedFuture(new IllegalStateException("LuckPerms is unavailable"));
        }
        return current.getUserManager().loadUser(userId)
                .thenApply(user -> user.getCachedData().getPermissionData()
                        .checkPermission(permission).asBoolean());
    }

    @Override
    public CompletableFuture<Optional<String>> primaryGroup(UUID userId) {
        if (userId == null) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("userId is required"));
        }
        LuckPerms current = api;
        if (current == null) {
            return CompletableFuture.failedFuture(new IllegalStateException("LuckPerms is unavailable"));
        }
        return current.getUserManager().loadUser(userId)
                .thenApply(user -> Optional.ofNullable(user.getPrimaryGroup()));
    }
}
