package eve.Maeve.item;

import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import java.util.List;

/** Fluent builder for common ItemStack metadata. */
public interface ItemBuilder {
    /** Sets the stack amount within its valid material limit. */
    ItemBuilder amount(int amount);
    /** Sets a MiniMessage or legacy-formatted display name. */
    ItemBuilder name(String miniMessageOrLegacy);
    /** Sets lore using formatted lines. */
    ItemBuilder lore(String... lines);
    /** Sets lore using a formatted line list. */
    ItemBuilder lore(List<String> lines);
    /** Adds an enchantment, permitting levels outside vanilla limits. */
    ItemBuilder enchantment(Enchantment enchantment, int level);
    /** Removes an enchantment if present. */
    ItemBuilder removeEnchantment(Enchantment enchantment);
    /** Sets the unbreakable metadata flag. */
    ItemBuilder unbreakable(boolean value);
    /** Sets or clears legacy integer custom model data. */
    ItemBuilder customModelData(Integer value);
    /** Writes a typed PersistentDataContainer value. */
    <P, C> ItemBuilder data(NamespacedKey key, PersistentDataType<P, C> type, C value);
    /** Returns a clone of the completed item. */
    ItemStack build();
}
