package eve.Maeve.message;

import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Collection;
import java.util.function.Function;

/** Formats and sends MiniMessage/legacy messages through Paper's Adventure API. */
public interface MessageManager {
    /** Formats text without sending it. Context may be null. */
    Component format(String message, Player context);

    /** Formats and sends chat text to one player. */
    void send(Player player, String message);

    /** Sends an already-constructed Adventure component. */
    void send(Player player, Component component);

    /** Sends one formatted message to each recipient and returns the successful recipient count. */
    int send(Collection<? extends Player> players, String message);

    /** Broadcasts a formatted message to all online players. */
    int broadcast(String message);

    /** Formats and sends an ActionBar message. */
    void actionBar(Player player, String message);

    /** Displays a formatted title and subtitle. Null durations use implementation defaults. */
    void title(Player player, String title, String subtitle,
               Duration fadeIn, Duration stay, Duration fadeOut);

    /** Plays a sound at the player's current location. Volume and pitch must be finite and non-negative. */
    void sound(Player player, Sound sound, float volume, float pitch);

    /** Registers a literal token replacement such as %rank%. Resolver context can be null. */
    void registerPlaceholder(String token, Function<Player, String> resolver);

    /** Removes a previously registered token. */
    void unregisterPlaceholder(String token);
}
