package eve.Maeve.integration;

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

    /** @return sorted snapshot of registered hook names */
    Collection<String> registeredHooks();

    /** Disables and removes all hooks. */
    void close();
}
