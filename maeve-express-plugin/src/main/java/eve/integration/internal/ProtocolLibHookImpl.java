package eve.integration.internal;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import eve.integration.ProtocolLibHook;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

public final class ProtocolLibHookImpl implements ProtocolLibHook {
    private volatile Plugin dependency;
    private volatile boolean enabled;

    @Override public String pluginName() { return "ProtocolLib"; }

    @Override public boolean enable(Plugin dependency) {
        enabled = dependency != null && dependency.isEnabled()
                && dependency.getName().equalsIgnoreCase(pluginName());
        this.dependency = enabled ? dependency : null;
        return enabled;
    }

    @Override public void disable() { enabled = false; dependency = null; }
    @Override public boolean isEnabled() { return enabled; }

    @Override
    public Optional<Object> protocolManager() {
        if (!enabled) return Optional.empty();
        try {
            ProtocolManager manager = ProtocolLibrary.getProtocolManager();
            return Optional.ofNullable(manager);
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }

    @Override public String libraryVersion() {
        Plugin current = dependency;
        return enabled && current != null ? current.getDescription().getVersion() : "";
    }
}
