package eve.integration;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Set;

/** Optional bridge for common WorldGuard region checks. */
public interface WorldGuardHook extends IntegrationHook {
    /** Tests the WorldGuard BUILD flag at a location for the specified player. */
    boolean canBuild(Player player, Location location);

    /** Returns the IDs of regions applying at the given location. */
    Set<String> regionsAt(Location location);
}
