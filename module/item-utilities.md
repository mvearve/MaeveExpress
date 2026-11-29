# Item Utilities

The Item Utilities module provides reusable tools for creating, modifying, comparing, and serializing Minecraft items.

## Features

### 1. ItemStack Builder
Provides a convenient builder for creating ItemStack instances.

**Features:**
- Set item material and amount
- Configure item metadata
- Apply display names and lore
- Build configured ItemStack instances

**Purpose:**
Reduces repetitive item construction code across plugins.

### 2. Item Modification
Provides utilities for changing existing ItemStack properties.

**Features:**
- Modify item amount and material where valid
- Update display names and lore
- Modify supported item metadata
- Apply multiple changes through reusable operations

**Purpose:**
Makes item updates consistent and easier to maintain.

### 3. Item Comparison
Provides methods for comparing ItemStack instances.

**Features:**
- Compare item types
- Compare metadata
- Compare selected properties
- Support configurable comparison rules

**Purpose:**
Allows plugins to determine whether items are equivalent for a particular operation.

### 4. Item Serialization
Provides mechanisms for converting ItemStack data into a storable representation and restoring it.

**Features:**
- Serialize ItemStack data
- Deserialize stored item data
- Handle invalid or incompatible serialized data
- Support persistence workflows

**Purpose:**
Allows plugins to store and restore items through compatible storage systems.

### 5. PersistentDataContainer Support
Provides utilities for working with the PersistentDataContainer API.

**Features:**
- Set namespaced data values
- Retrieve stored values
- Check for data keys
- Remove plugin-owned data
- Support supported primitive and custom data types

**Purpose:**
Enables plugins to attach structured, namespaced data to items without relying on display names or lore.

### 6. Custom Model Data
Provides utilities for managing custom model data on items.

**Features:**
- Set custom model data where supported
- Retrieve custom model data
- Check for model data presence
- Support API-version-specific model data capabilities

**Purpose:**
Allows plugins to configure item appearance through resource-pack model data.

### 7. Enchantment Management
Provides utilities for adding, removing, and inspecting item enchantments.

**Features:**
- Add enchantments
- Remove enchantments
- Retrieve enchantment levels
- Validate supported enchantments and levels

**Purpose:**
Simplifies enchantment handling and validation.

### 8. Item Metadata
Provides utilities for accessing and managing item metadata.

**Features:**
- Read and update supported metadata
- Manage display names and lore
- Handle supported flags and properties
- Check metadata availability

**Purpose:**
Provides a consistent interface for item customization.

## Integration

Item Utilities can be used by GUI Framework and other modules that create or manipulate ItemStack instances.

## Notes

- Item serialization formats should be version-aware and handle incompatible data safely.
- Persistent data keys must use appropriate namespaces to avoid collisions.
- Custom Model Data capabilities may vary across Minecraft and Paper API versions.
- Item comparisons should make clear whether they compare full metadata or only selected properties.

## Version 0.2.0 implementation status

**Implemented:** ItemStack builder, amount/name/lore, enchantment add/remove and inspection, unbreakable metadata, legacy integer custom model data, typed PDC write/read/exists/remove operations, clone/similarity helpers, and Base64 Bukkit object serialization.

**Still outside this release:** Component-based custom model data, version-neutral serialization, full metadata editor coverage, and configurable comparison profiles. Serialized Bukkit item data should only be restored from trusted sources.
