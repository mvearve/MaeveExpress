package eve.integration;

import java.util.Collection;
import java.util.Optional;

/**
 * Detects optional plugins and manages registered integration hooks.
 *
 * @since 0.2.0
 */
public interface IntegrationManager {
    /**
     * Checks whether Paper reports the named plugin as enabled.
     *
     * @param pluginName plugin name
     * @return true when the plugin is present and enabled
     */
    boolean isPluginEnabled(String pluginName);

    /**
     * Registers a hook. Duplicate plugin names are rejected. If the target
     * plugin is already enabled, the hook is initialized immediately.
     *
     * @param hook consumer-supplied hook
     */
    void register(IntegrationHook hook);

    /** Unregisters a hook and calls its disable method when found. */
    void unregister(String pluginName);

    /** @return registered hook for the name, ignoring case, or empty */
    Optional<IntegrationHook> hook(String pluginName);

    /** @return the built-in Vault bridge when Vault is installed and its hook initialized */
    default Optional<VaultHook> vault() {
        return hook("Vault").filter(VaultHook.class::isInstance).map(VaultHook.class::cast);
    }

    /** @return the built-in PlaceholderAPI bridge when installed and initialized */
    default Optional<PlaceholderAPIHook> placeholderAPI() {
        return hook("PlaceholderAPI").filter(PlaceholderAPIHook.class::isInstance).map(PlaceholderAPIHook.class::cast);
    }

    /** @return the built-in LuckPerms bridge when installed and initialized */
    default Optional<LuckPermsHook> luckPerms() {
        return hook("LuckPerms").filter(LuckPermsHook.class::isInstance).map(LuckPermsHook.class::cast);
    }

    /** @return the built-in ProtocolLib bridge when installed and initialized */
    default Optional<ProtocolLibHook> protocolLib() {
        return hook("ProtocolLib").filter(ProtocolLibHook.class::isInstance).map(ProtocolLibHook.class::cast);
    }

    /** @return the built-in PacketEvents bridge when installed and initialized */
    default Optional<PacketEventsHook> packetEvents() {
        return hook("packetevents").filter(PacketEventsHook.class::isInstance).map(PacketEventsHook.class::cast);
    }

    /** @return the built-in WorldGuard bridge when installed and initialized */
    default Optional<WorldGuardHook> worldGuard() {
        return hook("WorldGuard").filter(WorldGuardHook.class::isInstance).map(WorldGuardHook.class::cast);
    }

    /** @return sorted snapshot of registered hook names */
    Collection<String> registeredHooks();

    /** Disables and removes all hooks. */
    void close();
}
