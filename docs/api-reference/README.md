# MaeveExpress API Reference

**API artifact:** `maeve-express-api`
**Release:** `1.0.0`
**Runtime entry point:** `eve.MaeveExpress`
**Public API package root:** `eve`
**Target:** Paper API `1.21.11-R0.1-SNAPSHOT`, Java `21`

This document describes the public Java types and runtime behavior in the `1.0.0` development release. Types under `eve` are public API. The runtime provider and its implementation classes are internal and must not be imported by consumer plugins.

## 1. Installation

Install `MaeveExpress-1.0.0.jar` in the Paper server's `plugins/` directory. Consumer plugins that import API types must also include the API artifact on their compile classpath.

The `v1.0.0` API artifact is built by JitPack from the matching Git tag. Check the [JitPack build page](https://jitpack.io/#mvearve/MaeveExpress/v1.0.0) if the artifact has not been requested before.

### Gradle

```gradle
repositories {
    maven { url = uri('https://jitpack.io') }
    maven { url = uri('https://repo.papermc.io/repository/maven-public/') }
}

dependencies {
    compileOnly 'io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT'
    compileOnly 'com.github.mvearve.MaeveExpress:maeve-express-api:v1.0.0'
}
```

### Maven

```xml
<repositories>
    <repository>
        <id>jitpack</id>
        <url>https://jitpack.io</url>
    </repository>
    <repository>
        <id>papermc</id>
        <url>https://repo.papermc.io/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.21.11-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>com.github.mvearve.MaeveExpress</groupId>
        <artifactId>maeve-express-api</artifactId>
        <version>v1.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

In the consumer's `plugin.yml`, declare the runtime dependency:

```yaml
name: ExamplePlugin
version: 1.0.0
main: com.example.ExamplePlugin
api-version: '1.21'
depend:
  - MaeveExpress
```

The compile-only/provided dependency supplies types to the compiler. The `depend` entry controls Paper's runtime load order. Do not shade or package a duplicate API copy into the consumer JAR.

## 2. Resolve the public service

The public facade is `eve.MaeveExpressAPI`. Resolve it during the consumer plugin's `onEnable()`, after Paper has loaded MaeveExpress.

```java
import eve.MaeveExpressAPI;

public final class ExamplePlugin extends JavaPlugin {
    private MaeveExpressAPI maeve;

    @Override
    public void onEnable() {
        maeve = MaeveExpressAPI.get().orElseThrow(
            () -> new IllegalStateException("MaeveExpress is not available")
        );
        maeve.logger().info("Connected to MaeveExpress " + maeve.version());
    }

    @Override
    public void onDisable() {
        // Close resources owned by this plugin before releasing the API reference.
        maeve = null;
    }
}
```

### `MaeveExpressAPI`

| Method | Description |
|---|---|
| `static Optional<MaeveExpressAPI> get()` | Resolves the Bukkit ServicesManager registration. Empty when the runtime plugin has not registered the service. |
| `String version()` | Installed MaeveExpress plugin version. |
| `SemanticVersion semanticVersion()` | Parses and returns the installed version as a semantic version. |
| `MaeveLogger logger()` | Shared logging facade. |
| `Collection<ModuleInfo> modules()` | Immutable metadata snapshot for the built-in service areas. |
| `ModuleManager moduleManager()` | Registry for consumer-defined modules. |
| `EventBus events()` | Typed internal event bus. |
| `ConfigurationManager configurations()` | YAML loading, defaults, save, reload, and validation. |
| `MessageManager messages()` | Formatting and player message delivery. |
| `PlayerUtilities players()` | Online/offline lookup and permission checks. |
| `ItemUtilities items()` | Item building, metadata, PDC, comparison, and serialization. |
| `GuiManager guis()` | Inventory GUI creation and lifecycle. |
| `DatabaseManager databases()` | JDBC pool creation and management. |
| `IntegrationManager integrations()` | Optional plugin detection and integration hooks. |
| `MaeveSecurityManager security()` | Input checks, masking, digest checks, and rate limiting. |

The facade exposes interfaces only. Do not cast the service to the internal provider class.

## 3. Core Components

### Logging

`MaeveLogger` exposes `info(String)`, `warning(String)`, `warning(String, Throwable)`, `error(String)`, `error(String, Throwable)`, and `debug(String)`. Throwable overloads preserve stack traces. Never pass passwords, access tokens, or other secrets to the logger.

### Semantic version

`SemanticVersion.parse(String)` accepts `major.minor.patch`, an optional `v` prefix, an optional prerelease suffix, and optional build metadata. It implements `Comparable<SemanticVersion>`.

```java
SemanticVersion minimum = SemanticVersion.parse("1.0.0");
if (maeve.semanticVersion().compareTo(minimum) < 0) {
    throw new IllegalStateException("MaeveExpress is too old");
}
```

### Consumer module registry

Types: `MaeveModule`, `ModuleManager`, `ModuleInfo`, and `ModuleState`.

Implement `MaeveModule` with:
- `id()`: unique lowercase ID matching `[a-z0-9][a-z0-9._-]{0,63}`.
- `description()`: optional display text.
- `dependencies()`: IDs that must be enabled first.
- `enable(MaeveExpressAPI)`: initialize the module; throwing marks it failed.
- `disable()`: release module-owned resources.

`ModuleManager` provides `register`, `unregister`, `enable`, `disable`, `isEnabled`, `module`, `modules`, `enableAll`, and `disableAll`. Dependencies are enabled recursively before their dependent module. Circular or missing dependencies prevent activation. A module cannot be unregistered or disabled while an enabled dependent still requires it. `ModuleInfo` reports the module ID, description, and `ENABLED`, `DISABLED`, or `FAILED` state.

The facade's `modules()` describes MaeveExpress's built-in services. `moduleManager()` is the separate registry for modules supplied by consumer plugins; it does not replace Paper's plugin lifecycle.

### Event bus

Types: `EventBus`, `EventPriority`, and `EventSubscription`.

```java
EventSubscription subscription = maeve.events().subscribe(
    MyCustomEvent.class,
    EventPriority.NORMAL,
    event -> getLogger().info(event.message())
);

maeve.events().post(new MyCustomEvent("ready"));

// During plugin shutdown:
subscription.close();
```

`subscribe(Class<T>, EventPriority, Consumer<? super T>)` returns an idempotent subscription handle. Supported priorities are `LOWEST`, `LOW`, `NORMAL`, `HIGH`, `HIGHEST`, and `MONITOR`; listeners run in that order. A subscription to a supertype also receives subtype events. `post(Object)` dispatches synchronously on the calling thread. Listener exceptions are logged and do not stop the remaining listeners. Close subscriptions when the owning plugin no longer needs them. The event bus does not provide Bukkit event cancellation semantics.

## 4. Configuration

Package: `eve.config`.

### `ConfigurationManager`

`ManagedConfiguration load(Plugin owner, String fileName) throws IOException`

Loads a YAML file relative to the owner's data folder. It rejects blank, absolute, and normalized traversal paths. An existing file is preserved. A matching JAR resource is copied only when the file is missing; when no resource exists, an empty file is created. Repeated loads for the same owner/path return the cached managed instance.

### `ManagedConfiguration`

| Method | Description |
|---|---|
| `FileConfiguration get()` | Current mutable Bukkit configuration. |
| `File file()` | Backing file. |
| `boolean contains(String path)` | Whether a path currently exists. |
| `void setDefault(String path, Object value)` | Writes a default only when the path is absent. |
| `void applyDefaults(ConfigSchema schema)` | Applies non-null defaults from a schema without overwriting existing values. |
| `List<String> validate(ConfigSchema schema)` | Returns an immutable list of validation problems; an empty list means valid. |
| `boolean reload()` | Replaces active values only after a successful YAML parse. |
| `void save() throws IOException` | Persists the active configuration. |

After a successful reload, call `get()` again because the active Bukkit configuration object is replaced.

### `ConfigRule` and `ConfigSchema`

A rule describes `path`, `valueType`, `required`, `defaultValue`, `minimum`, and `maximum`. Factory methods are `ConfigRule.required(path, type)`, `ConfigRule.withDefault(path, type, defaultValue)`, and `ConfigRule.numeric(path, required, defaultValue, minimum, maximum)`.

`new ConfigSchema(Collection<ConfigRule>)` creates an immutable schema and rejects duplicate paths. `ConfigSchema.empty()` returns an empty schema. Apply defaults first, then validate:

```java
ConfigSchema schema = new ConfigSchema(List.of(
    ConfigRule.withDefault("prefix", String.class, "<gray>[Example]</gray>"),
    ConfigRule.numeric("database.pool-size", true, 4, 1, 16)
));

settings.applyDefaults(schema);
List<String> problems = settings.validate(schema);
if (!problems.isEmpty()) {
    problems.forEach(getLogger()::severe);
}
```

Numeric bounds are inclusive. Validation reports missing required values, type mismatches, and values outside the configured range. The schema does not automatically rewrite invalid values.

## 5. Message Manager

Package: `eve.message`.

`MessageManager` methods:
- `Component format(String message, Player context)`: format without sending.
- `send(Player, String)` and `send(Player, Component)`: send chat.
- `int send(Collection<? extends Player>, String)`: send to online recipients and return the number sent.
- `int broadcast(String)`: send to all online players.
- `actionBar(Player, String)`: send an ActionBar.
- `title(Player, String, String, Duration, Duration, Duration)`: show title and subtitle. Null timing values use defaults (500 ms fade-in, 3 s stay, 500 ms fade-out).
- `sound(Player, Sound, float, float)`: play a sound; volume and pitch must be finite and non-negative.
- `registerPlaceholder(String, Function<Player, String>)` and `unregisterPlaceholder(String)`: manage literal token replacements.

MiniMessage is preferred. Legacy ampersand colors are supported. Built-in player-context tokens are `%player_name%` and `%player_uuid%`. Custom tokens are literal replacements; use unique token names to avoid unintended overlap. A placeholder resolver can receive a null player context when `format` is called without a player.

## 6. Player Utilities

Package: `eve.player`.

- `online(UUID)`: online player by UUID.
- `online(String)`: online player by exact name.
- `onlinePlayers()`: immutable snapshot of online player references.
- `offline(UUID)`: Bukkit offline-player reference by UUID.
- `offline(String)`: Bukkit offline-player reference by name; the server may need to resolve a profile.
- `hasPermission(Player, String)`: server-side permission check; invalid arguments return false.

Offline-player references do not mean MaeveExpress persists arbitrary player data. Prefer UUIDs for durable identity.

## 7. Item Utilities

Package: `eve.item`.

### `ItemBuilder`

Create a builder with `items().builder(Material)`; air and null materials are rejected. Fluent operations are:
- `amount(int)`: stack amount within the material's stack limit.
- `name(String)`, `lore(String...)`, `lore(List<String>)`: MiniMessage/legacy text.
- `enchantment(Enchantment, int)`: adds an enchantment using Bukkit's unsafe-level override.
- `removeEnchantment(Enchantment)`.
- `unbreakable(boolean)`.
- `customModelData(Integer)`: legacy integer custom model data; null clears it.
- `data(NamespacedKey, PersistentDataType<P,C>, C)`: writes a typed PDC value.
- `build()`: returns a clone.

### `ItemUtilities`

- `copy(ItemStack)`: clone or null.
- `similar(ItemStack, ItemStack)`: compares type and metadata while ignoring stack amount.
- `hasData(ItemStack, NamespacedKey)`, `data(ItemStack, NamespacedKey, PersistentDataType<P,C>)`, and `removeData(ItemStack, NamespacedKey)`: PDC operations. Removal modifies the supplied item.
- `hasEnchantment(ItemStack, Enchantment)` and `enchantmentLevel(ItemStack, Enchantment)`.
- `serialize(ItemStack)` and `deserialize(String)`: Bukkit object serialization encoded as Base64.

Serialized Bukkit item data is implementation- and version-dependent. Only deserialize data from trusted storage. This release exposes legacy integer custom model data, not the newer component-based custom model data API.

## 8. Inventory GUI Framework

Package: `eve.gui`.

`GuiManager.create(Plugin owner, String id, String title, int rows)` creates a GUI with 1–6 rows. IDs are unique per owner and compared case-insensitively. `get(owner, id)` resolves a registered GUI. `closeAll()` closes and unregisters every GUI; `closeAll(owner)` affects only one plugin owner.

`Gui` exposes:
- `id()` and `size()`.
- `setItem(int slot, ItemStack item)`: clones the item; null clears it.
- `onClick(int slot, GuiClickHandler)`: per-slot click callback; null removes it.
- `onAnyClick(GuiClickHandler)`: callback for any click in the top inventory.
- `onDrag(GuiDragHandler)`: callback for drag gestures touching the top inventory.
- `open(Player)` and `close(Player)`.

Top-inventory clicks and drags touching its slots are cancelled before callbacks execute. Shift-clicks from the bottom inventory are cancelled while a MaeveExpress GUI is open. Click/drag callbacks run synchronously on the Paper event thread; do not perform blocking database or file I/O there. GUIs owned by a plugin are closed automatically when that plugin is disabled.

## 9. Database

Package: `eve.database`.

### Configuration and pool creation

`DatabaseConfig` is an immutable record containing `jdbcUrl`, `username`, `password`, `maxPoolSize`, `connectionTimeout`, and `workerThreads`. Pool size and worker count must be at least one; the timeout must be positive (null defaults to ten seconds). Its string representation redacts the password.

`DatabaseConfig.sqlite(Path)` creates a configuration with a four-connection pool and two worker threads. The SQLite JDBC driver is not bundled. Other JDBC drivers must also be supplied by the server/runtime.

`DatabaseManager.open(DatabaseConfig)` creates and tracks a pool. Physical connections are created lazily. `DatabaseManager.close()` closes all pools owned by MaeveExpress.

### `DatabaseConnection`

| Method | Description |
|---|---|
| `Connection getConnection()` | Acquires a synchronous lease; close it with try-with-resources. It may block and must not run on the Paper main thread. |
| `CompletableFuture<Integer> update(String, Object...)` | Executes a parameterized update asynchronously. |
| `CompletableFuture<List<Map<String,Object>>> query(String, Object...)` | Executes a parameterized query asynchronously; row maps are immutable. |
| `<T> CompletableFuture<T> transaction(SqlWork<T>)` | Runs callback work in a transaction, committing on success and rolling back on failure. |
| `CompletableFuture<Integer> migrate(String, Collection<DatabaseMigration>)` | Applies pending versioned migrations and returns the number applied. |
| `isClosed()` and `close()` | Pool lifecycle. |

Use JDBC placeholders and bind values; never concatenate external input into SQL. Do not block the Paper main thread on `join()` or `get()`.

### Migrations

`DatabaseMigration(int version, String description, List<String> statements)` requires a positive version and non-blank SQL statements. Pass unique versions to `migrate`. The history table name must match `[A-Za-z][A-Za-z0-9_]{0,62}`; this prevents injecting an identifier into generated history queries. Migrations are applied in ascending version order and recorded in the history table in the same transaction. SQL dialect compatibility still depends on the chosen JDBC driver and migration statements.

`SqlWork<T>` is a functional interface whose `execute(Connection)` callback receives a leased connection. Do not retain it after the callback returns.

## 10. Integrations

Package: `eve.integration`.

`IntegrationManager` supports:
- `isPluginEnabled(String)`: Paper plugin detection.
- `register(IntegrationHook)`: register a unique optional-plugin hook.
- `unregister(String)`: disable and remove a hook.
- `hook(String)`: resolve a registered hook case-insensitively.
- `registeredHooks()`: sorted immutable snapshot of registered hook names.
- `close()`: disable and clear all hooks.

An `IntegrationHook` supplies `pluginName()`, `enable(Plugin)`, `disable()`, and `isEnabled()`. Hooks are initialized immediately if the dependency is already enabled, and retried when Paper later fires a plugin-enable event. Active hooks are disabled when their dependency disables. Hook failures are logged and do not take down MaeveExpress.

Built-in optional adapters are provided for Vault, PlaceholderAPI, LuckPerms, ProtocolLib, PacketEvents, and WorldGuard. IntegrationManager exposes vault(), placeholderAPI(), luckPerms(), protocolLib(), packetEvents(), and worldGuard() convenience accessors. Each returns an Optional that is empty until that optional plugin is detected and its adapter initialized.

Adapter contracts:
- PlaceholderAPIHook.parse(Player, String) resolves placeholders; when inactive, the input is returned unchanged.
- VaultHook.economy() returns an optional provider-neutral EconomyAccess with balance, deposit, withdraw, format, and plural currency-name methods. It is empty when no Vault economy provider is registered.
- LuckPermsHook.hasPermission(UUID, String) and primaryGroup(UUID) return CompletableFuture values; do not block the server thread.
- WorldGuardHook.canBuild(Player, Location) tests the BUILD flag; regionsAt(Location) returns applicable region IDs.
- ProtocolLibHook.protocolManager() and PacketEventsHook.api() return optional library API objects as Object, so the public API does not force consumers to add those APIs unless they use the returned library types.
- libraryVersion() reports the installed plugin version for ProtocolLib and PacketEvents.

The runtime descriptor declares these plugins as softdepend: Vault, PlaceholderAPI, LuckPerms, ProtocolLib, packetevents, and WorldGuard. Their JARs are supplied by the server and are not bundled into MaeveExpress.

## 11. Security

Package: `eve.security`.

`MaeveSecurityManager` methods:
- `hasPermission(CommandSender, String)`: server-side permission check.
- `isValidText(String, int, int)`: non-null and inclusive character-length bounds only; it does not sanitize.
- `isValidUuid(String)`: checks canonical UUID syntax.
- `isSafeIdentifier(String)`: checks the conservative syntax `[A-Za-z0-9][A-Za-z0-9._:-]{0,63}`.
- `sanitizePlainText(String, int)`: removes control characters, common legacy formatting tokens, simple MiniMessage-style tags, and caps the result length. It is not a context-specific HTML, SQL, or command escaping function.
- `mask(String)`: hides all but the last four characters.
- `createRateLimiter(int, Duration)`: creates an independent in-memory fixed-window limiter.
- `sha256Matches(Path, String)`: compares a file's SHA-256 digest with a 64-digit hexadecimal value using constant-time byte comparison.

`RateLimiter` provides `tryAcquire(String)`, `reset(String)`, and `clear()`. It uses monotonic time, removes expired key windows periodically, and is local to this runtime instance. It is not persistent or distributed. SHA-256 matching verifies a supplied digest; it is not a digital signature or proof of trusted authorship.

## 12. Threading, Ownership, and Limitations

- Treat Bukkit/Paper objects as server-thread-owned unless the Paper API explicitly documents an operation as asynchronous.
- Event bus dispatch executes on the thread that calls `post`; choose the dispatch thread deliberately.
- Database `update`, `query`, `transaction`, and `migrate` execute asynchronously on the pool worker threads.
- `DatabaseConnection.getConnection()` is synchronous and may block.
- GUI callbacks execute on the server event thread.
- Close custom event subscriptions, module resources, database pools, and integration hooks in the owning plugin's shutdown lifecycle.
- Do not retain the API service across a MaeveExpress disable/reload.

Not included in this release: a persistent general-purpose player profile store, a native Minecraft Dialog API wrapper, JDBC driver bundling, database encryption/key rotation, and a distributed rate limiter.

## 13. Build and Generated Documentation

From the repository root, use a JDK 21 installation and the checked-in Gradle Wrapper:

```bash
./gradlew clean build
```

Build artifacts:
- Plugin: `maeve-express-plugin/build/libs/MaeveExpress-1.0.0.jar`
- API: `maeve-express-api/build/libs/maeve-express-api-1.0.0.jar`
- API sources: `maeve-express-api/build/libs/maeve-express-api-1.0.0-sources.jar`
- API Javadocs: `maeve-express-api/build/libs/maeve-express-api-1.0.0-javadoc.jar`

Generate the HTML API reference:

```bash
./gradlew :maeve-express-api:javadoc
```

HTML output: `maeve-express-api/build/docs/javadoc/`.

## 14. Compatibility and Package Migration

Version 0.3.0 made a breaking package change from the 0.2.0 API. The facade moved from `eve.Maeve.MaeveExpressAPI` to `eve.MaeveExpressAPI`, and supporting types moved from `eve.Maeve.*` into subpackages directly under `eve`:

```java
// Before (0.2.0)
import eve.Maeve.MaeveExpressAPI;
import eve.Maeve.database.DatabaseManager;

// Now (1.0.0)
import eve.MaeveExpressAPI;
import eve.database.DatabaseManager;
```

Subpackages are `eve.config`, `eve.core`, `eve.database`, `eve.event`, `eve.gui`, `eve.integration`, `eve.item`, `eve.message`, `eve.player`, and `eve.security`. The runtime main class remains `eve.MaeveExpress`.

The compile target remains Paper API 1.21.11 and Java 21. The plugin descriptor declares `api-version: '1.21'`; this is not the exact compile dependency version. This build does not claim compatibility with Paper 26.1+.
