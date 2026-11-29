package eve.Maeve.integration;

import org.bukkit.plugin.Plugin;

/**
 * Extension point implemented by a consumer or integration module for an
 * optional third-party plugin.
 *
 * @since 0.2.0
 */
public interface IntegrationHook {
    /** @return exact plugin name used to locate the optional dependency */
    String pluginName();

    /**
     * Initializes the hook against an enabled dependency.
     *
     * @param dependency enabled third-party plugin instance
     * @return true only when initialization succeeds
     */
    boolean enable(Plugin dependency);

    /** Releases listeners, tasks, or other resources owned by this hook. */
    void disable();

    /** @return whether this hook currently considers itself enabled */
    boolean isEnabled();
}
