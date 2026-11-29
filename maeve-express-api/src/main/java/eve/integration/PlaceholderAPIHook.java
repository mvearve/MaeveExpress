package eve.integration;

import org.bukkit.entity.Player;

/** Optional bridge for resolving PlaceholderAPI placeholders. */
public interface PlaceholderAPIHook extends IntegrationHook {
    /**
     * Resolves placeholders in the supplied text.
     * When PlaceholderAPI is unavailable, implementations return the input unchanged.
     */
    String parse(Player player, String text);
}
