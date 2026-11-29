package eve.Maeve.item;

import org.bukkit.NamespacedKey;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import java.io.IOException;
import java.util.Optional;

/** Item construction, metadata, PDC, comparison, copying, and serialization utilities. */
public interface ItemUtilities {
    /** Creates a builder for a non-air material. */
    ItemBuilder builder(Material material);
    /** Returns a clone, or null when the input is null. */
    ItemStack copy(ItemStack item);
    /** Compares material and metadata while ignoring stack amount. */
    boolean similar(ItemStack first, ItemStack second);
    /** Checks whether the item has the supplied PDC key. */
    boolean hasData(ItemStack item, NamespacedKey key);
    /** Reads a typed PDC value. */
    <P, C> Optional<C> data(ItemStack item, NamespacedKey key, PersistentDataType<P, C> type);
    /** Removes a PDC key from the item in-place. */
    void removeData(ItemStack item, NamespacedKey key);
    /** Checks whether an enchantment exists on the item. */
    boolean hasEnchantment(ItemStack item, Enchantment enchantment);
    /** Returns an enchantment level, or zero when absent. */
    int enchantmentLevel(ItemStack item, Enchantment enchantment);
    /** Serializes an ItemStack with Bukkit object serialization and Base64. */
    String serialize(ItemStack item) throws IOException;
    /** Restores an item from trusted serialized data. */
    ItemStack deserialize(String data) throws IOException;
}
