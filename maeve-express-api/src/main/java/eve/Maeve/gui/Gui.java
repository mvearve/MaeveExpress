package eve.Maeve.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Inventory-based GUI managed by MaeveExpress. */
public interface Gui {
    /** Returns the owner-scoped GUI identifier. */
    String id();

    /** Returns the number of inventory slots. */
    int size();

    /** Sets a cloned item in a slot; null clears it. */
    Gui setItem(int slot, ItemStack item);

    /** Sets or removes a handler for one top-inventory slot. */
    Gui onClick(int slot, GuiClickHandler handler);

    /** Sets a handler invoked for every click in the top inventory. */
    Gui onAnyClick(GuiClickHandler handler);

    /** Sets the handler for drags touching the top inventory. */
    Gui onDrag(GuiDragHandler handler);

    /** Opens this GUI for a player. */
    void open(Player player);

    /** Closes this GUI only if it is the player's current top inventory. */
    void close(Player player);
}
