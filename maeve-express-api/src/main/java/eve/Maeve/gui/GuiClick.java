package eve.Maeve.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

/**
 * Immutable context supplied to a GUI click callback.
 *
 * @param player clicking player
 * @param slot raw top-inventory slot index
 * @param clickType Bukkit click type
 * @param clickedItem clone of the clicked item, or null for an empty slot
 * @since 0.2.0
 */
public record GuiClick(Player player, int slot, ClickType clickType, ItemStack clickedItem) { }
