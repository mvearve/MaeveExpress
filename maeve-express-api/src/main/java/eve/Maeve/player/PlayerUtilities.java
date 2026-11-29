package eve.Maeve.player;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/** Player lookup and permission helpers. UUIDs are preferred for persistent identity. */
public interface PlayerUtilities {
    /** Finds an online player by UUID. */
    Optional<Player> online(UUID uuid);

    /** Finds an online player by exact player name. */
    Optional<Player> online(String name);

    /** Returns an immutable snapshot of the currently online players. */
    Collection<? extends Player> onlinePlayers();

    /** Resolves an offline player record by UUID. */
    Optional<OfflinePlayer> offline(UUID uuid);

    /** Resolves a Bukkit offline player reference by name; may perform profile lookup. */
    Optional<OfflinePlayer> offline(String name);

    /** Checks a server-side permission node. Invalid arguments return false. */
    boolean hasPermission(Player player, String permission);
}
