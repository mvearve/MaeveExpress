package eve.integration.internal;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import eve.integration.WorldGuardHook;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Set;
import java.util.stream.Collectors;

public final class WorldGuardHookImpl implements WorldGuardHook {
    private volatile boolean enabled;

    @Override public String pluginName() { return "WorldGuard"; }

    @Override public boolean enable(Plugin dependency) {
        enabled = dependency != null && dependency.isEnabled()
                && dependency.getName().equalsIgnoreCase(pluginName());
        return enabled;
    }

    @Override public void disable() { enabled = false; }
    @Override public boolean isEnabled() { return enabled; }

    @Override
    public boolean canBuild(Player player, Location location) {
        if (!enabled || player == null || location == null || location.getWorld() == null) return false;
        RegionQuery query = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
        ApplicableRegionSet regions = query.getApplicableRegions(BukkitAdapter.adapt(location));
        return regions.testState(WorldGuardPlugin.inst().wrapPlayer(player), Flags.BUILD);
    }

    @Override
    public Set<String> regionsAt(Location location) {
        if (!enabled || location == null || location.getWorld() == null) return Set.of();
        RegionQuery query = WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery();
        ApplicableRegionSet regions = query.getApplicableRegions(BukkitAdapter.adapt(location));
        return regions.getRegions().stream().map(region -> region.getId()).collect(Collectors.toUnmodifiableSet());
    }
}
