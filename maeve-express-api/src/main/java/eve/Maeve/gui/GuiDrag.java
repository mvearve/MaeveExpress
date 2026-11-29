package eve.Maeve.gui;

import org.bukkit.entity.Player;
import java.util.Set;

/**
 * Immutable context supplied when a player drags across inventory slots.
 *
 * @param player player performing the drag
 * @param rawSlots copied set of raw inventory slot indexes
 * @since 0.2.0
 */
public record GuiDrag(Player player, Set<Integer> rawSlots) {
    public GuiDrag {
        rawSlots = Set.copyOf(rawSlots);
    }
}
