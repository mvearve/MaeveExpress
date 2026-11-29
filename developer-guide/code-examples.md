# Code Examples

These examples use the public typed API in `eve`. Add the API artifact to the consumer compile classpath and declare `depend: [MaeveExpress]` in `plugin.yml` first.

## 1. Resolve the API

```java
private MaeveExpressAPI maeve;

@Override
public void onEnable() {
    maeve = MaeveExpressAPI.get().orElseThrow(
        () -> new IllegalStateException("MaeveExpress is not available")
    );
}
```

## 2. Send formatted messages

```java
maeve.messages().send(player, "<green>Welcome, %player_name%!");
maeve.messages().actionBar(player, "<yellow>Your queue position: <white>3");
maeve.messages().title(
    player,
    "<gold>Welcome",
    "<gray>Have a good game",
    Duration.ofMillis(300),
    Duration.ofSeconds(3),
    Duration.ofMillis(500)
);
```

MiniMessage is preferred. Legacy ampersand colors are recognized. Built-in player-context tokens are `%player_name%` and `%player_uuid%`.

## 3. Load and save a configuration

```java
ManagedConfiguration settings = maeve.configurations().load(this, "settings.yml");

String prefix = settings.get().getString("prefix", "<gray>[Example]</gray>");
settings.get().set("last-started", System.currentTimeMillis());
settings.save();

if (!settings.reload()) {
    getLogger().warning("Reload failed; previous values remain active.");
}
```

The returned Bukkit configuration is mutable. Call `save()` to write changes. After a successful reload, call `get()` again to obtain the newly active configuration object.

## 4. Build an item

```java
ItemStack menuItem = maeve.items()
    .builder(Material.EMERALD)
    .amount(1)
    .name("<green>Open menu")
    .lore("<gray>Click to open the menu", "<dark_gray>ExamplePlugin")
    .build();
```

## 5. Create an inventory GUI

```java
Gui menu = maeve.guis().create(this, "main", "Example Menu", 3);
menu.setItem(13, menuItem)
    .onClick(13, click -> {
        maeve.messages().send(click.player(), "<green>Menu item clicked.");
        click.player().closeInventory();
    });
menu.open(player);
```

The framework cancels clicks inside the GUI top inventory and drags that touch its slots. GUI callbacks run on the server event thread; do not perform blocking I/O inside them.

## 6. Run a parameterized database operation

```java
DatabaseConfig config = DatabaseConfig.sqlite(
    getDataFolder().toPath().resolve("players.db")
);
DatabaseConnection database = maeve.databases().open(config);

database.update(
    "CREATE TABLE IF NOT EXISTS coins (uuid TEXT PRIMARY KEY, amount INTEGER NOT NULL)"
).thenAccept(ignored -> getLogger().info("Database table is ready."));

database.update(
    "INSERT INTO coins(uuid, amount) VALUES(?, ?) " +
    "ON CONFLICT(uuid) DO UPDATE SET amount = excluded.amount",
    player.getUniqueId().toString(),
    25
).exceptionally(error -> {
    getLogger().severe("Could not save coins: " + error.getMessage());
    return 0;
});
```

The JDBC driver must be present at runtime. Futures complete asynchronously. Do not block the Paper main thread with `join()` or `get()`. Close consumer-owned pools during `onDisable()`.

## 7. Check permissions and rate limits

```java
if (!maeve.security().hasPermission(player, "example.admin")) {
    maeve.messages().send(player, "<red>You do not have permission.");
    return;
}

RateLimiter limiter = maeve.security().createRateLimiter(5, Duration.ofSeconds(10));
if (!limiter.tryAcquire(player.getUniqueId().toString())) {
    maeve.messages().send(player, "<red>Please slow down.");
    return;
}
```

The limiter is fixed-window and in-memory. It is not shared across servers and does not persist between restarts. Reset keys when their associated session or lifecycle ends.

## 8. Use optional integrations

MaeveExpress has built-in adapters for Vault, PlaceholderAPI, LuckPerms, ProtocolLib, PacketEvents, and WorldGuard. Consumer plugins call the API from their main class and do not need to create hook implementation classes.

```java
// PlaceholderAPI
maeve.integrations().placeholderAPI()
    .filter(PlaceholderAPIHook::isEnabled)
    .ifPresent(hook -> player.sendMessage(
        hook.parse(player, "Hello %player_name%!")
    ));

// Vault economy provider
maeve.integrations().vault()
    .flatMap(VaultHook::economy)
    .ifPresent(economy -> {
        double balance = economy.balance(player);
        getLogger().info("Balance: " + economy.format(balance));
    });

// LuckPerms (asynchronous)
maeve.integrations().luckPerms().ifPresent(hook ->
    hook.hasPermission(player.getUniqueId(), "example.admin")
        .thenAccept(allowed -> getLogger().info("Permission: " + allowed))
);

// WorldGuard
maeve.integrations().worldGuard().ifPresent(hook ->
    getLogger().info("Can build here: " + hook.canBuild(player, player.getLocation()))
);

// PacketEvents / ProtocolLib expose their library API objects when available.
maeve.integrations().packetEvents().flatMap(PacketEventsHook::api);
maeve.integrations().protocolLib().flatMap(ProtocolLibHook::protocolManager);
```

Use isPluginEnabled("PluginName") for a simple check. vault().economy() can be empty while Vault itself is enabled if no economy provider is registered. LuckPerms calls are asynchronous; do not block the Paper main thread. Consumers that cast PacketEvents or ProtocolLib objects should add the matching library as their own compileOnly dependency.

For every public type and exact method contract, see the [API Reference](../docs/api-reference/README.md).

## 9. Validate configuration defaults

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

## 10. Apply database migrations

```java
List<DatabaseMigration> migrations = List.of(
    new DatabaseMigration(1, "Create player balances", List.of(
        "CREATE TABLE IF NOT EXISTS balances (uuid VARCHAR(36) PRIMARY KEY, amount BIGINT NOT NULL)"
    )),
    new DatabaseMigration(2, "Add last update timestamp", List.of(
        "ALTER TABLE balances ADD COLUMN updated_at TIMESTAMP"
    ))
);

database.migrate("maeve_schema_history", migrations)
    .thenAccept(applied -> getLogger().info("Applied " + applied + " migrations."));
```

Migration statements run in ascending version order inside a JDBC transaction and are recorded in the supplied history table. Check that your SQL statements match the selected database dialect.

## 11. Register a consumer module

```java
maeve.moduleManager().register(new MaeveModule() {
    @Override public String id() { return "example.feature"; }

    @Override public void enable(MaeveExpressAPI api) {
        api.logger().info("Feature module enabled");
    }

    @Override public void disable() {
        // Release the feature's resources.
    }
});
maeve.moduleManager().enable("example.feature");
```

