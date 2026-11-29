# Project Overview

MaeveExpress is a modular Paper plugin library with a typed Java API. It separates public contracts from runtime implementations and exposes shared services through Bukkit's ServicesManager.

## Architecture

- `maeve-express-api`: public interfaces, records, enums, and value types under `eve`.
- `maeve-express-plugin`: Paper entry point `eve.MaeveExpress`, service registration, and runtime service implementations.
- The plugin JAR includes API classes so dependent plugins can access the shared contracts through Paper's dependency classloader.
- Consumer plugins must add the API as `compileOnly` / `provided`, declare `depend: [MaeveExpress]`, and never bundle a duplicate API copy.

## Runtime services in 0.4.0

- Core logging, semantic versions, consumer module registry, dependency-aware lifecycle, and typed event bus.
- YAML configuration loading, defaults, validation schemas, safe reload, and persistence.
- MiniMessage/legacy messages, placeholders, multi-recipient sends, broadcast, ActionBar, title, and sounds.
- Online/offline player lookup and permission checks.
- Item builder, enchantments, PDC operations, copy/comparison, and serialization.
- Inventory GUI creation, slot/global click events, drag protection, lookup, and owner cleanup.
- Bounded JDBC pools, asynchronous parameterized operations, transactions, and versioned migrations.
- Optional-plugin detection and built-in Vault, PlaceholderAPI, LuckPerms, ProtocolLib, PacketEvents, and WorldGuard adapters linked to Paper plugin lifecycle events.
- Input checks, identifiers, plain-text cleanup, masking, SHA-256 checks, and fixed-window rate limiting.

See [API Reference](docs/api-reference/README.md) for the public signatures, method contracts, thread-safety notes, and limitations.

## Compatibility

The current compile target is Paper API 1.21.11 and Java 21. Compatibility with later Paper versions must be verified separately. The plugin descriptor declares a minimum API line of 1.21; this does not change the compile dependency.

## Known boundaries

MaeveExpress does not bundle third-party plugin JARs or JDBC drivers, persistent player-profile storage, native Dialog API wrappers, credential encryption/key rotation, or distributed rate limiting. These are intentionally documented as not provided rather than represented as implemented.
