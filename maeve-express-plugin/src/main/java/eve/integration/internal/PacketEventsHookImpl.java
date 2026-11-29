package eve.integration.internal;

import com.github.retrooper.packetevents.PacketEvents;
import eve.integration.PacketEventsHook;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

public final class PacketEventsHookImpl implements PacketEventsHook {
    private volatile Plugin dependency;
    private volatile boolean enabled;

    @Override public String pluginName() { return "packetevents"; }

    @Override public boolean enable(Plugin dependency) {
        enabled = dependency != null && dependency.isEnabled()
                && dependency.getName().equalsIgnoreCase(pluginName());
        this.dependency = enabled ? dependency : null;
        return enabled;
    }

    @Override public void disable() { enabled = false; dependency = null; }
    @Override public boolean isEnabled() { return enabled; }

    @Override
    public Optional<Object> api() {
        if (!enabled) return Optional.empty();
        try {
            return Optional.ofNullable(PacketEvents.getAPI());
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }

    @Override public String libraryVersion() {
        Plugin current = dependency;
        return enabled && current != null ? current.getDescription().getVersion() : "";
    }
}
