package eve.integration.internal;

import eve.integration.PlaceholderAPIHook;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

public final class PlaceholderAPIHookImpl implements PlaceholderAPIHook {
    private volatile boolean enabled;

    @Override public String pluginName() { return "PlaceholderAPI"; }

    @Override public boolean enable(Plugin dependency) {
        enabled = dependency != null && dependency.isEnabled()
                && dependency.getName().equalsIgnoreCase(pluginName());
        return enabled;
    }

    @Override public void disable() { enabled = false; }
    @Override public boolean isEnabled() { return enabled; }

    @Override
    public String parse(Player player, String text) {
        Objects.requireNonNull(text, "text");
        if (!enabled || player == null) return text;
        return PlaceholderAPI.setPlaceholders(player, text);
    }
}
