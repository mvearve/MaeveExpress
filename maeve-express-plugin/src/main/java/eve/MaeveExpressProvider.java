package eve;

import eve.MaeveExpressAPI;
import eve.config.ConfigurationManager;
import eve.config.ConfigRule;
import eve.config.ConfigSchema;
import eve.config.ManagedConfiguration;
import eve.core.MaeveLogger;
import eve.core.ModuleInfo;
import eve.core.ModuleState;
import eve.core.MaeveModule;
import eve.core.ModuleManager;
import eve.event.EventBus;
import eve.event.EventPriority;
import eve.event.EventSubscription;
import eve.database.*;
import eve.gui.*;
import eve.integration.IntegrationHook;
import eve.integration.IntegrationManager;
import eve.item.ItemBuilder;
import eve.item.ItemUtilities;
import eve.message.MessageManager;
import eve.player.PlayerUtilities;
import eve.security.MaeveSecurityManager;
import eve.security.RateLimiter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.Function;
import java.util.regex.Pattern;

/** Package-private runtime implementation behind the stable API interfaces. */
final class MaeveExpressProvider implements MaeveExpressAPI, AutoCloseable {
    private final JavaPlugin plugin;
    private final MaeveLogger logger;
    private final ModuleManager moduleManager;
    private final EventBus events;
    private final ConfigurationManager configurations;
    private final MessageManager messages;
    private final PlayerUtilities players;
    private final ItemUtilities items;
    private final GuiManagerImpl guis;
    private final DatabaseManager databases;
    private final IntegrationManagerImpl integrations;
    private final MaeveSecurityManager security;
    private final List<ModuleInfo> modules;

    MaeveExpressProvider(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logger = new PluginLogger(plugin);
        this.moduleManager = new ModuleManagerImpl(this, logger);
        this.events = new EventBusImpl(logger);
        this.configurations = new ConfigurationManagerImpl(logger);
        this.messages = new MessageManagerImpl();
        this.players = new PlayerUtilitiesImpl();
        this.items = new ItemUtilitiesImpl();
        this.guis = new GuiManagerImpl(plugin);
        this.databases = new DatabaseManagerImpl();
        this.integrations = new IntegrationManagerImpl(plugin, logger);
        this.security = new MaeveSecurityManagerImpl();
        this.modules = List.of(
                new ModuleInfo("core", "Lifecycle, service registration, version, and logging.", ModuleState.ENABLED),
                new ModuleInfo("configuration", "YAML loading, saving, and safe reload.", ModuleState.ENABLED),
                new ModuleInfo("message-manager", "MiniMessage, legacy formatting, placeholders, chat, ActionBar, titles, and sound.", ModuleState.ENABLED),
                new ModuleInfo("database", "Bounded JDBC connection pools and asynchronous query helpers.", ModuleState.ENABLED),
                new ModuleInfo("player-utilities", "Online/offline player lookup and permission checks.", ModuleState.ENABLED),
                new ModuleInfo("gui-framework", "Inventory GUI creation, click handling, and drag protection.", ModuleState.ENABLED),
                new ModuleInfo("item-utilities", "Item builders, PDC data, comparison, and serialization.", ModuleState.ENABLED),
                new ModuleInfo("integrations", "Optional plugin detection and integration hook lifecycle.", ModuleState.ENABLED),
                new ModuleInfo("security", "Input checks, masking, SHA-256 verification, and rate limiting.", ModuleState.ENABLED)
        );
        Bukkit.getPluginManager().registerEvents(guis, plugin);
    }

    @Override public String version() { return plugin.getDescription().getVersion(); }
    @Override public MaeveLogger logger() { return logger; }
    @Override public Collection<ModuleInfo> modules() { return List.copyOf(modules); }
    @Override public ModuleManager moduleManager() { return moduleManager; }
    @Override public EventBus events() { return events; }
    @Override public ConfigurationManager configurations() { return configurations; }
    @Override public MessageManager messages() { return messages; }
    @Override public PlayerUtilities players() { return players; }
    @Override public ItemUtilities items() { return items; }
    @Override public GuiManager guis() { return guis; }
    @Override public DatabaseManager databases() { return databases; }
    @Override public IntegrationManager integrations() { return integrations; }
    @Override public MaeveSecurityManager security() { return security; }

    @Override
    public void close() {
        guis.closeAll();
        integrations.close();
        moduleManager.disableAll();
        events.clear();
        databases.close();
    }

    private static final class PluginLogger implements MaeveLogger {
        private final JavaPlugin plugin;
        private PluginLogger(JavaPlugin plugin) { this.plugin = plugin; }
        @Override public void info(String message) { plugin.getLogger().info(Objects.requireNonNullElse(message, "")); }
        @Override public void warning(String message) { plugin.getLogger().warning(Objects.requireNonNullElse(message, "")); }
        @Override public void warning(String message, Throwable cause) {
            plugin.getLogger().log(java.util.logging.Level.WARNING, Objects.requireNonNullElse(message, ""), cause);
        }
        @Override public void error(String message) { plugin.getLogger().severe(Objects.requireNonNullElse(message, "")); }
        @Override public void error(String message, Throwable cause) {
            plugin.getLogger().log(java.util.logging.Level.SEVERE, Objects.requireNonNullElse(message, ""), cause);
        }
        @Override public void debug(String message) { plugin.getLogger().fine(Objects.requireNonNullElse(message, "")); }
    }


    private static final class ModuleManagerImpl implements ModuleManager {
        private final MaeveExpressAPI api;
        private final MaeveLogger logger;
        private final Map<String, ModuleEntry> entries = new LinkedHashMap<>();

        private ModuleManagerImpl(MaeveExpressAPI api, MaeveLogger logger) {
            this.api = api;
            this.logger = logger;
        }

        @Override public synchronized void register(MaeveModule module) {
            Objects.requireNonNull(module, "module");
            String id = module.id();
            if (id == null || !id.matches("[a-z0-9][a-z0-9._-]{0,63}")) {
                throw new IllegalArgumentException("Module id must be a lowercase identifier");
            }
            if (entries.containsKey(id)) throw new IllegalArgumentException("Module already registered: " + id);
            Collection<String> dependencies = Objects.requireNonNullElse(module.dependencies(), List.of());
            Set<String> copied = new LinkedHashSet<>();
            for (String dependency : dependencies) {
                if (dependency == null || dependency.isBlank() || dependency.equals(id)) {
                    throw new IllegalArgumentException("Invalid dependency for module " + id);
                }
                copied.add(dependency);
            }
            entries.put(id, new ModuleEntry(module, Set.copyOf(copied), ModuleState.DISABLED));
        }

        @Override public synchronized boolean unregister(String id) {
            ModuleEntry entry = id == null ? null : entries.get(id);
            if (entry == null || entry.state == ModuleState.ENABLED || hasEnabledDependent(id)) return false;
            entries.remove(id);
            return true;
        }

        @Override public synchronized boolean enable(String id) {
            return id != null && enableInternal(id, new LinkedHashSet<>());
        }

        private boolean enableInternal(String id, Set<String> visiting) {
            ModuleEntry entry = entries.get(id);
            if (entry == null) {
                logger.warning("Cannot enable unknown MaeveExpress module: " + id);
                return false;
            }
            if (entry.state == ModuleState.ENABLED) return true;
            if (!visiting.add(id)) {
                logger.error("Circular MaeveExpress module dependency detected at: " + id);
                entry.state = ModuleState.FAILED;
                return false;
            }
            try {
                for (String dependency : entry.dependencies) {
                    if (!enableInternal(dependency, visiting)) {
                        entry.state = ModuleState.DISABLED;
                        return false;
                    }
                }
                entry.module.enable(api);
                entry.state = ModuleState.ENABLED;
                return true;
            } catch (Throwable ex) {
                entry.state = ModuleState.FAILED;
                logger.error("Module initialization failed: " + id, ex);
                return false;
            } finally {
                visiting.remove(id);
            }
        }

        @Override public synchronized boolean disable(String id) {
            if (id == null) return false;
            ModuleEntry entry = entries.get(id);
            if (entry == null || entry.state != ModuleState.ENABLED || hasEnabledDependent(id)) return false;
            try {
                entry.module.disable();
                entry.state = ModuleState.DISABLED;
                return true;
            } catch (Throwable ex) {
                entry.state = ModuleState.FAILED;
                logger.error("Module shutdown failed: " + id, ex);
                return false;
            }
        }

        private boolean hasEnabledDependent(String id) {
            return entries.entrySet().stream().anyMatch(candidate ->
                    candidate.getValue().state == ModuleState.ENABLED
                    && candidate.getValue().dependencies.contains(id));
        }

        @Override public synchronized boolean isEnabled(String id) {
            ModuleEntry entry = id == null ? null : entries.get(id);
            return entry != null && entry.state == ModuleState.ENABLED;
        }

        @Override public synchronized Optional<ModuleInfo> module(String id) {
            ModuleEntry entry = id == null ? null : entries.get(id);
            return entry == null ? Optional.empty()
                    : Optional.of(new ModuleInfo(id, entry.module.description(), entry.state));
        }

        @Override public synchronized Collection<ModuleInfo> modules() {
            List<ModuleInfo> result = new ArrayList<>();
            entries.forEach((id, entry) -> result.add(new ModuleInfo(id, entry.module.description(), entry.state)));
            return List.copyOf(result);
        }

        @Override public synchronized void enableAll() {
            for (String id : List.copyOf(entries.keySet())) enableInternal(id, new LinkedHashSet<>());
        }

        @Override public synchronized void disableAll() {
            List<String> ids = new ArrayList<>(entries.keySet());
            Collections.reverse(ids);
            boolean changed;
            do {
                changed = false;
                for (String id : ids) {
                    ModuleEntry entry = entries.get(id);
                    if (entry != null && entry.state == ModuleState.ENABLED && !hasEnabledDependent(id)) {
                        disable(id);
                        changed = true;
                    }
                }
            } while (changed && entries.values().stream().anyMatch(e -> e.state == ModuleState.ENABLED));
        }

        private static final class ModuleEntry {
            private final MaeveModule module;
            private final Set<String> dependencies;
            private ModuleState state;
            private ModuleEntry(MaeveModule module, Set<String> dependencies, ModuleState state) {
                this.module = module; this.dependencies = dependencies; this.state = state;
            }
        }
    }

    private static final class EventBusImpl implements EventBus {
        private final MaeveLogger logger;
        private final ConcurrentMap<Class<?>, CopyOnWriteArrayList<ListenerRegistration<?>>> listeners = new ConcurrentHashMap<>();
        private final AtomicLong sequence = new AtomicLong();

        private EventBusImpl(MaeveLogger logger) { this.logger = logger; }

        @Override public <T> EventSubscription subscribe(Class<T> eventType, EventPriority priority,
                                                          java.util.function.Consumer<? super T> listener) {
            Objects.requireNonNull(eventType, "eventType");
            Objects.requireNonNull(priority, "priority");
            Objects.requireNonNull(listener, "listener");
            ListenerRegistration<T> registration = new ListenerRegistration<>(eventType, priority, listener, sequence.incrementAndGet());
            listeners.computeIfAbsent(eventType, ignored -> new CopyOnWriteArrayList<>()).add(registration);
            return registration;
        }

        @Override public void post(Object event) {
            Objects.requireNonNull(event, "event");
            List<ListenerRegistration<?>> matching = new ArrayList<>();
            listeners.forEach((type, registrations) -> {
                if (type.isAssignableFrom(event.getClass())) matching.addAll(registrations);
            });
            matching.sort(Comparator.comparing((ListenerRegistration<?> r) -> r.priority.ordinal())
                    .thenComparingLong(r -> r.sequence));
            for (ListenerRegistration<?> registration : matching) {
                if (!registration.isActive()) continue;
                try { registration.accept(event); }
                catch (Throwable ex) { logger.error("MaeveExpress event listener failed for " + event.getClass().getName(), ex); }
            }
        }

        @Override public void clear() {
            listeners.values().forEach(registrations -> registrations.forEach(ListenerRegistration::deactivate));
            listeners.clear();
        }

        private final class ListenerRegistration<T> implements EventSubscription {
            private final Class<T> eventType;
            private final EventPriority priority;
            private final java.util.function.Consumer<? super T> listener;
            private final long sequence;
            private final AtomicBoolean active = new AtomicBoolean(true);

            private ListenerRegistration(Class<T> eventType, EventPriority priority,
                                          java.util.function.Consumer<? super T> listener, long sequence) {
                this.eventType = eventType; this.priority = priority; this.listener = listener; this.sequence = sequence;
            }
            private void accept(Object event) { listener.accept(eventType.cast(event)); }
            private void deactivate() { active.set(false); }
            @Override public boolean isActive() { return active.get(); }
            @Override public void close() {
                if (!active.compareAndSet(true, false)) return;
                CopyOnWriteArrayList<ListenerRegistration<?>> registrations = listeners.get(eventType);
                if (registrations != null) {
                    registrations.remove(this);
                    if (registrations.isEmpty()) listeners.remove(eventType, registrations);
                }
            }
        }
    }

    private static final class ConfigurationManagerImpl implements ConfigurationManager {
        private final MaeveLogger logger;
        private final Map<String, ManagedConfiguration> loaded = new ConcurrentHashMap<>();
        private ConfigurationManagerImpl(MaeveLogger logger) { this.logger = logger; }

        @Override
        public ManagedConfiguration load(Plugin owner, String fileName) throws IOException {
            Objects.requireNonNull(owner, "owner");
            if (fileName == null || fileName.isBlank()) throw new IllegalArgumentException("fileName must not be blank");
            Path relative = Paths.get(fileName).normalize();
            if (relative.isAbsolute() || relative.startsWith("..")) {
                throw new IllegalArgumentException("Configuration path must stay inside the plugin data folder");
            }
            String normalized = relative.toString().replace(File.separatorChar, '/');
            String cacheKey = owner.getName().toLowerCase(Locale.ROOT) + ":" + normalized;
            ManagedConfiguration existing = loaded.get(cacheKey);
            if (existing != null) return existing;

            File target = owner.getDataFolder().toPath().resolve(relative).toFile();
            File parent = target.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("Could not create configuration directory: " + parent);
            }
            if (!target.exists()) {
                try {
                    owner.saveResource(normalized, false);
                } catch (IllegalArgumentException ignored) {
                    if (!target.createNewFile()) throw new IOException("Could not create configuration file: " + target);
                }
            }
            ManagedConfiguration created = new ManagedConfigurationImpl(target, logger);
            ManagedConfiguration raced = loaded.putIfAbsent(cacheKey, created);
            return raced == null ? created : raced;
        }
    }

    private static final class ManagedConfigurationImpl implements ManagedConfiguration {
        private final File file;
        private final MaeveLogger logger;
        private volatile YamlConfiguration active;

        private ManagedConfigurationImpl(File file, MaeveLogger logger) throws IOException {
            this.file = file;
            this.logger = logger;
            this.active = read(file);
        }
        private static YamlConfiguration read(File file) throws IOException {
            YamlConfiguration candidate = new YamlConfiguration();
            try {
                candidate.load(file);
                return candidate;
            } catch (Exception ex) {
                throw new IOException("Invalid YAML configuration: " + file.getName(), ex);
            }
        }
        @Override public FileConfiguration get() { return active; }
        @Override public File file() { return file; }
        @Override public boolean contains(String path) { return path != null && active.contains(path); }
        @Override public synchronized void setDefault(String path, Object value) {
            if (path == null || path.isBlank()) throw new IllegalArgumentException("path must not be blank");
            if (!active.contains(path)) active.set(path, value);
        }
        @Override public synchronized void applyDefaults(ConfigSchema schema) {
            Objects.requireNonNull(schema, "schema");
            for (ConfigRule rule : schema.rules().values()) {
                if (rule.defaultValue() != null && !active.contains(rule.path())) {
                    active.set(rule.path(), rule.defaultValue());
                }
            }
        }
        @Override public synchronized List<String> validate(ConfigSchema schema) {
            Objects.requireNonNull(schema, "schema");
            List<String> errors = new ArrayList<>();
            for (ConfigRule rule : schema.rules().values()) {
                if (!active.contains(rule.path())) {
                    if (rule.required()) errors.add(rule.path() + ": required value is missing");
                    continue;
                }
                Object value = active.get(rule.path());
                if (value == null || (!rule.valueType().isInstance(value)
                        && !(Number.class.isAssignableFrom(rule.valueType()) && value instanceof Number))) {
                    errors.add(rule.path() + ": expected " + rule.valueType().getSimpleName());
                    continue;
                }
                if (value instanceof Number number) {
                    double numeric = number.doubleValue();
                    if (rule.minimum() != null && numeric < rule.minimum()) errors.add(rule.path() + ": value is below " + rule.minimum());
                    if (rule.maximum() != null && numeric > rule.maximum()) errors.add(rule.path() + ": value is above " + rule.maximum());
                }
            }
            return List.copyOf(errors);
        }
        @Override public synchronized boolean reload() {
            try {
                YamlConfiguration candidate = read(file);
                active = candidate;
                return true;
            } catch (IOException ex) {
                logger.warning("Configuration reload failed; keeping the previous active values for " + file.getName(), ex);
                return false;
            }
        }
        @Override public synchronized void save() throws IOException { active.save(file); }
    }

    private static final class MessageManagerImpl implements MessageManager {
        private static final Pattern LEGACY = Pattern.compile("(?i)[&§][0-9A-FK-ORX]");
        private static final MiniMessage MINI = MiniMessage.miniMessage();
        private static final LegacyComponentSerializer LEGACY_AMP = LegacyComponentSerializer.legacyAmpersand();
        private final Map<String, Function<Player, String>> placeholders = new ConcurrentHashMap<>();

        @Override
        public Component format(String message, Player context) {
            String value = Objects.requireNonNullElse(message, "");
            if (context != null) {
                value = value.replace("%player_name%", context.getName())
                        .replace("%player_uuid%", context.getUniqueId().toString());
            }
            for (Map.Entry<String, Function<Player, String>> entry : placeholders.entrySet()) {
                String replacement = Objects.requireNonNullElse(entry.getValue().apply(context), "");
                value = value.replace(entry.getKey(), replacement);
            }
            return LEGACY.matcher(value).find() ? LEGACY_AMP.deserialize(value.replace('§', '&')) : MINI.deserialize(value);
        }
        @Override public void send(Player player, String message) {
            Objects.requireNonNull(player, "player").sendMessage(format(message, player));
        }
        @Override public void send(Player player, Component component) {
            Objects.requireNonNull(player, "player").sendMessage(Objects.requireNonNull(component, "component"));
        }
        @Override public int send(Collection<? extends Player> players, String message) {
            Objects.requireNonNull(players, "players");
            int sent = 0;
            for (Player player : players) {
                if (player == null || !player.isOnline()) continue;
                send(player, message);
                sent++;
            }
            return sent;
        }
        @Override public int broadcast(String message) {
            return send(Bukkit.getOnlinePlayers(), message);
        }
        @Override public void actionBar(Player player, String message) {
            Objects.requireNonNull(player, "player").sendActionBar(format(message, player));
        }
        @Override public void title(Player player, String title, String subtitle,
                                    Duration fadeIn, Duration stay, Duration fadeOut) {
            Objects.requireNonNull(player, "player");
            Title.Times times = Title.Times.times(
                    Objects.requireNonNullElse(fadeIn, Duration.ofMillis(500)),
                    Objects.requireNonNullElse(stay, Duration.ofSeconds(3)),
                    Objects.requireNonNullElse(fadeOut, Duration.ofMillis(500)));
            player.showTitle(Title.title(format(title, player), format(subtitle, player), times));
        }
        @Override public void sound(Player player, Sound sound, float volume, float pitch) {
            Objects.requireNonNull(player, "player");
            Objects.requireNonNull(sound, "sound");
            if (!Float.isFinite(volume) || !Float.isFinite(pitch) || volume < 0 || pitch < 0) {
                throw new IllegalArgumentException("volume and pitch must be finite and non-negative");
            }
            player.playSound(player.getLocation(), sound, volume, pitch);
        }
        @Override public void registerPlaceholder(String token, Function<Player, String> resolver) {
            if (token == null || token.isBlank()) throw new IllegalArgumentException("token must not be blank");
            placeholders.put(token, Objects.requireNonNull(resolver, "resolver"));
        }
        @Override public void unregisterPlaceholder(String token) { if (token != null) placeholders.remove(token); }
    }

    private static final class PlayerUtilitiesImpl implements PlayerUtilities {
        @Override public Optional<Player> online(UUID uuid) {
            return uuid == null ? Optional.empty() : Optional.ofNullable(Bukkit.getPlayer(uuid));
        }
        @Override public Optional<Player> online(String name) {
            return name == null ? Optional.empty() : Optional.ofNullable(Bukkit.getPlayerExact(name));
        }
        @Override public Collection<? extends Player> onlinePlayers() {
            return List.copyOf(Bukkit.getOnlinePlayers());
        }
        @Override public Optional<org.bukkit.OfflinePlayer> offline(UUID uuid) {
            return uuid == null ? Optional.empty() : Optional.of(Bukkit.getOfflinePlayer(uuid));
        }
        @Override public Optional<org.bukkit.OfflinePlayer> offline(String name) {
            return name == null || name.isBlank() ? Optional.empty() : Optional.of(Bukkit.getOfflinePlayer(name));
        }
        @Override public boolean hasPermission(Player player, String permission) {
            return player != null && permission != null && !permission.isBlank() && player.hasPermission(permission);
        }
    }

    private static final class ItemUtilitiesImpl implements ItemUtilities {
        @Override public ItemBuilder builder(Material material) { return new ItemBuilderImpl(material); }
        @Override public ItemStack copy(ItemStack item) { return item == null ? null : item.clone(); }
        @Override public boolean similar(ItemStack first, ItemStack second) {
            return first != null && second != null && first.isSimilar(second);
        }
        @Override public boolean hasData(ItemStack item, NamespacedKey key) {
            return item != null && key != null && item.getItemMeta().getPersistentDataContainer().has(key);
        }
        @Override public <P, C> Optional<C> data(ItemStack item, NamespacedKey key, PersistentDataType<P, C> type) {
            if (item == null || key == null || type == null) return Optional.empty();
            return Optional.ofNullable(item.getItemMeta().getPersistentDataContainer().get(key, type));
        }
        @Override public void removeData(ItemStack item, NamespacedKey key) {
            if (item == null || key == null) return;
            ItemMeta meta = item.getItemMeta();
            meta.getPersistentDataContainer().remove(key);
            item.setItemMeta(meta);
        }
        @Override public boolean hasEnchantment(ItemStack item, Enchantment enchantment) {
            return item != null && enchantment != null && item.containsEnchantment(enchantment);
        }
        @Override public int enchantmentLevel(ItemStack item, Enchantment enchantment) {
            return item == null || enchantment == null ? 0 : item.getEnchantmentLevel(enchantment);
        }
        @Override public String serialize(ItemStack item) throws IOException {
            Objects.requireNonNull(item, "item");
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (BukkitObjectOutputStream output = new BukkitObjectOutputStream(bytes)) {
                output.writeObject(item);
            }
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        }
        @Override public ItemStack deserialize(String data) throws IOException {
            Objects.requireNonNull(data, "data");
            byte[] bytes;
            try { bytes = Base64.getDecoder().decode(data); }
            catch (IllegalArgumentException ex) { throw new IOException("Invalid Base64 item data", ex); }
            try (BukkitObjectInputStream input = new BukkitObjectInputStream(new ByteArrayInputStream(bytes))) {
                Object value = input.readObject();
                if (!(value instanceof ItemStack item)) throw new IOException("Serialized value is not an ItemStack");
                return item;
            } catch (ClassNotFoundException ex) {
                throw new IOException("Could not resolve serialized item class", ex);
            }
        }
    }

    private static final class ItemBuilderImpl implements ItemBuilder {
        private final ItemStack item;
        private static final MiniMessage MINI = MiniMessage.miniMessage();
        private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();
        private static final Pattern LEGACY_PATTERN = Pattern.compile("(?i)&[0-9A-FK-ORX]");
        private ItemBuilderImpl(Material material) {
            if (material == null || material.isAir()) throw new IllegalArgumentException("material must be a non-air material");
            this.item = new ItemStack(material);
        }
        private Component parse(String value) {
            String text = Objects.requireNonNullElse(value, "");
            return LEGACY_PATTERN.matcher(text).find() ? LEGACY.deserialize(text) : MINI.deserialize(text);
        }
        @Override public ItemBuilder amount(int amount) {
            if (amount < 1 || amount > item.getMaxStackSize()) throw new IllegalArgumentException("Invalid item amount");
            item.setAmount(amount); return this;
        }
        @Override public ItemBuilder name(String value) {
            ItemMeta meta = item.getItemMeta(); meta.displayName(parse(value)); item.setItemMeta(meta); return this;
        }
        @Override public ItemBuilder lore(String... lines) { return lore(lines == null ? List.of() : Arrays.asList(lines)); }
        @Override public ItemBuilder lore(List<String> lines) {
            ItemMeta meta = item.getItemMeta();
            List<Component> components = lines == null ? List.of() : lines.stream().map(this::parse).toList();
            meta.lore(components); item.setItemMeta(meta); return this;
        }
        @Override public ItemBuilder enchantment(Enchantment enchantment, int level) {
            if (enchantment == null || level < 1) throw new IllegalArgumentException("Invalid enchantment or level");
            ItemMeta meta = item.getItemMeta(); meta.addEnchant(enchantment, level, true); item.setItemMeta(meta); return this;
        }
        @Override public ItemBuilder removeEnchantment(Enchantment enchantment) {
            if (enchantment == null) return this;
            ItemMeta meta = item.getItemMeta(); meta.removeEnchant(enchantment); item.setItemMeta(meta); return this;
        }
        @Override public ItemBuilder unbreakable(boolean value) {
            ItemMeta meta = item.getItemMeta(); meta.setUnbreakable(value); item.setItemMeta(meta); return this;
        }
        @Override public ItemBuilder customModelData(Integer value) {
            ItemMeta meta = item.getItemMeta(); meta.setCustomModelData(value); item.setItemMeta(meta); return this;
        }
        @Override public <P, C> ItemBuilder data(NamespacedKey key, PersistentDataType<P, C> type, C value) {
            Objects.requireNonNull(key, "key"); Objects.requireNonNull(type, "type");
            ItemMeta meta = item.getItemMeta(); meta.getPersistentDataContainer().set(key, type, value); item.setItemMeta(meta); return this;
        }
        @Override public ItemStack build() { return item.clone(); }
    }

    private static final class GuiManagerImpl implements GuiManager, Listener {
        private final JavaPlugin plugin;
        private final Map<String, InventoryGui> guis = new ConcurrentHashMap<>();
        private GuiManagerImpl(JavaPlugin plugin) { this.plugin = plugin; }

        @Override public Gui create(Plugin owner, String id, String title, int rows) {
            Objects.requireNonNull(owner, "owner");
            if (id == null || id.isBlank()) throw new IllegalArgumentException("GUI id must not be blank");
            if (rows < 1 || rows > 6) throw new IllegalArgumentException("rows must be between 1 and 6");
            String key = owner.getName().toLowerCase(Locale.ROOT) + ":" + id.toLowerCase(Locale.ROOT);
            InventoryGui gui = new InventoryGui(owner, id, title == null ? "" : title, rows * 9);
            if (guis.putIfAbsent(key, gui) != null) throw new IllegalArgumentException("GUI id already registered: " + id);
            return gui;
        }
        @Override public Optional<Gui> get(Plugin owner, String id) {
            if (owner == null || id == null) return Optional.empty();
            String key = owner.getName().toLowerCase(Locale.ROOT) + ":" + id.toLowerCase(Locale.ROOT);
            return Optional.ofNullable(guis.get(key));
        }
        @Override public void closeAll() {
            for (Player player : Bukkit.getOnlinePlayers()) {
                Inventory top = player.getOpenInventory().getTopInventory();
                if (top.getHolder() instanceof InventoryGui) player.closeInventory();
            }
            guis.clear();
        }
        @Override public void closeAll(Plugin owner) {
            if (owner == null) return;
            for (Player player : Bukkit.getOnlinePlayers()) {
                Inventory top = player.getOpenInventory().getTopInventory();
                if (top.getHolder() instanceof InventoryGui gui && gui.owner == owner) player.closeInventory();
            }
            guis.entrySet().removeIf(entry -> entry.getValue().owner == owner);
        }
        @EventHandler
        public void onPluginDisable(PluginDisableEvent event) {
            if (event.getPlugin() != plugin) closeAll(event.getPlugin());
        }
        @EventHandler
        public void onInventoryClick(InventoryClickEvent event) {
            Inventory top = event.getView().getTopInventory();
            if (!(top.getHolder() instanceof InventoryGui gui)) return;
            if (event.getClickedInventory() == top) {
                event.setCancelled(true);
                int slot = event.getRawSlot();
                if (event.getWhoClicked() instanceof Player player) {
                    GuiClick click = new GuiClick(player, slot, event.getClick(),
                            event.getCurrentItem() == null ? null : event.getCurrentItem().clone());
                    GuiClickHandler handler = gui.clickHandlers.get(slot);
                    if (handler != null) {
                        try { handler.onClick(click); }
                        catch (Throwable ex) { plugin.getLogger().log(java.util.logging.Level.SEVERE, "GUI click handler failed for " + gui.id, ex); }
                    }
                    GuiClickHandler anyHandler = gui.anyClickHandler;
                    if (anyHandler != null) {
                        try { anyHandler.onClick(click); }
                        catch (Throwable ex) { plugin.getLogger().log(java.util.logging.Level.SEVERE, "GUI global click handler failed for " + gui.id, ex); }
                    }
                }
            } else if (event.isShiftClick()) {
                event.setCancelled(true);
            }
        }
        @EventHandler
        public void onInventoryDrag(InventoryDragEvent event) {
            Inventory top = event.getView().getTopInventory();
            if (!(top.getHolder() instanceof InventoryGui gui)) return;
            boolean touchesTop = event.getRawSlots().stream().anyMatch(slot -> slot < top.getSize());
            if (!touchesTop) return;
            event.setCancelled(true);
            if (gui.dragHandler != null && event.getWhoClicked() instanceof Player player) {
                try { gui.dragHandler.onDrag(new GuiDrag(player, event.getRawSlots())); }
                catch (Throwable ex) { plugin.getLogger().log(java.util.logging.Level.SEVERE, "GUI drag handler failed for " + gui.id, ex); }
            }
        }

        private static final class InventoryGui implements Gui, InventoryHolder {
            private final Plugin owner;
            private final String id;
            private final Inventory inventory;
            private final Map<Integer, GuiClickHandler> clickHandlers = new ConcurrentHashMap<>();
            private volatile GuiClickHandler anyClickHandler;
            private volatile GuiDragHandler dragHandler;
            private InventoryGui(Plugin owner, String id, String title, int size) {
                this.owner = owner; this.id = id; this.inventory = Bukkit.createInventory(this, size, title);
            }
            @Override public Inventory getInventory() { return inventory; }
            @Override public String id() { return id; }
            @Override public int size() { return inventory.getSize(); }
            @Override public Gui setItem(int slot, ItemStack item) {
                checkSlot(slot); inventory.setItem(slot, item == null ? null : item.clone()); return this;
            }
            @Override public Gui onClick(int slot, GuiClickHandler handler) {
                checkSlot(slot);
                if (handler == null) clickHandlers.remove(slot); else clickHandlers.put(slot, handler);
                return this;
            }
            @Override public Gui onAnyClick(GuiClickHandler handler) { this.anyClickHandler = handler; return this; }
            @Override public Gui onDrag(GuiDragHandler handler) { this.dragHandler = handler; return this; }
            @Override public void open(Player player) { Objects.requireNonNull(player, "player").openInventory(inventory); }
            @Override public void close(Player player) {
                if (player != null && player.getOpenInventory().getTopInventory().getHolder() == this) player.closeInventory();
            }
            private void checkSlot(int slot) {
                if (slot < 0 || slot >= inventory.getSize()) throw new IndexOutOfBoundsException("GUI slot out of range: " + slot);
            }
        }
    }

    private static final class DatabaseManagerImpl implements DatabaseManager {
        private final Set<DatabaseConnection> pools = ConcurrentHashMap.newKeySet();
        @Override public DatabaseConnection open(DatabaseConfig config) throws SQLException {
            if (config == null) throw new IllegalArgumentException("config must not be null");
            DatabaseConnection connection = new PooledDatabaseConnection(config);
            pools.add(connection);
            return connection;
        }
        @Override public void close() {
            for (DatabaseConnection pool : pools) {
                try { pool.close(); } catch (Throwable ignored) { }
            }
            pools.clear();
        }
    }

    private static final class PooledDatabaseConnection implements DatabaseConnection {
        private final DatabaseConfig config;
        private final Semaphore permits;
        private final BlockingQueue<Connection> idle = new LinkedBlockingQueue<>();
        private final AtomicInteger created = new AtomicInteger();
        private final AtomicBoolean closed = new AtomicBoolean();
        private final ExecutorService executor;

        private PooledDatabaseConnection(DatabaseConfig config) {
            this.config = config;
            this.permits = new Semaphore(config.maxPoolSize(), true);
            this.executor = Executors.newFixedThreadPool(config.workerThreads(), runnable -> {
                Thread thread = new Thread(runnable, "MaeveExpress-Database");
                thread.setDaemon(true);
                return thread;
            });
        }
        @Override public Connection getConnection() throws SQLException {
            if (closed.get()) throw new SQLException("Database pool is closed");
            boolean acquired;
            try { acquired = permits.tryAcquire(config.connectionTimeout().toMillis(), TimeUnit.MILLISECONDS); }
            catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new SQLException("Interrupted while waiting for a database connection", ex); }
            if (!acquired) throw new SQLException("Timed out waiting for a database connection");
            if (closed.get()) { permits.release(); throw new SQLException("Database pool is closed"); }

            Connection physical = idle.poll();
            try {
                while (physical != null && (physical.isClosed() || !physical.isValid(2))) {
                    closePhysical(physical);
                    physical = idle.poll();
                }
                if (physical == null) {
                    Properties properties = new Properties();
                    if (config.username() != null) properties.setProperty("user", config.username());
                    if (config.password() != null) properties.setProperty("password", config.password());
                    physical = DriverManager.getConnection(config.jdbcUrl(), properties);
                    created.incrementAndGet();
                }
                return lease(physical);
            } catch (SQLException | RuntimeException ex) {
                permits.release();
                if (physical != null) closePhysical(physical);
                if (ex instanceof SQLException sql) throw sql;
                throw ex;
            }
        }
        private Connection lease(Connection physical) {
            AtomicBoolean returned = new AtomicBoolean();
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        String name = method.getName();
                        if (method.getDeclaringClass() == Object.class) {
                            return switch (name) {
                                case "toString" -> "MaeveExpressConnectionLease[" + physical + "]";
                                case "hashCode" -> System.identityHashCode(proxy);
                                case "equals" -> proxy == args[0];
                                default -> method.invoke(physical, args);
                            };
                        }
                        if (name.equals("close") && method.getParameterCount() == 0) {
                            if (returned.compareAndSet(false, true)) release(physical);
                            return null;
                        }
                        if (name.equals("isClosed") && method.getParameterCount() == 0) {
                            return returned.get() || physical.isClosed();
                        }
                        if (returned.get()) throw new SQLException("This connection lease has already been closed");
                        try { return method.invoke(physical, args); }
                        catch (InvocationTargetException ex) { throw ex.getCause(); }
                    });
        }
        private void release(Connection physical) {
            try {
                if (!closed.get() && !physical.isClosed() && physical.isValid(2) && idle.offer(physical)) return;
                closePhysical(physical);
            } catch (SQLException ex) {
                closePhysical(physical);
            } finally {
                permits.release();
            }
        }
        private void closePhysical(Connection physical) {
            try { physical.close(); } catch (SQLException ignored) { }
            created.updateAndGet(value -> Math.max(0, value - 1));
        }
        private <T> CompletableFuture<T> async(Callable<T> task) {
            if (closed.get()) return CompletableFuture.failedFuture(new IllegalStateException("Database pool is closed"));
            try {
                return CompletableFuture.supplyAsync(() -> {
                    try { return task.call(); }
                    catch (Exception ex) { throw new CompletionException(ex); }
                }, executor);
            } catch (RejectedExecutionException ex) {
                return CompletableFuture.failedFuture(ex);
            }
        }
        private static void bind(PreparedStatement statement, Object[] parameters) throws SQLException {
            if (parameters == null) return;
            for (int i = 0; i < parameters.length; i++) statement.setObject(i + 1, parameters[i]);
        }
        @Override public CompletableFuture<Integer> update(String sql, Object... parameters) {
            return async(() -> {
                try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
                    bind(statement, parameters);
                    return statement.executeUpdate();
                }
            });
        }
        @Override public CompletableFuture<List<Map<String, Object>>> query(String sql, Object... parameters) {
            return async(() -> {
                try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
                    bind(statement, parameters);
                    try (ResultSet result = statement.executeQuery()) {
                        ResultSetMetaData metadata = result.getMetaData();
                        int columns = metadata.getColumnCount();
                        List<Map<String, Object>> rows = new ArrayList<>();
                        while (result.next()) {
                            Map<String, Object> row = new LinkedHashMap<>();
                            for (int column = 1; column <= columns; column++) {
                                row.put(metadata.getColumnLabel(column), result.getObject(column));
                            }
                            rows.add(Collections.unmodifiableMap(row));
                        }
                        return List.copyOf(rows);
                    }
                }
            });
        }
        @Override public <T> CompletableFuture<T> transaction(SqlWork<T> work) {
            Objects.requireNonNull(work, "work");
            return async(() -> {
                try (Connection connection = getConnection()) {
                    boolean previousAutoCommit = connection.getAutoCommit();
                    connection.setAutoCommit(false);
                    try {
                        T result = work.execute(connection);
                        connection.commit();
                        return result;
                    } catch (Exception ex) {
                        try { connection.rollback(); } catch (SQLException rollbackError) { ex.addSuppressed(rollbackError); }
                        throw ex;
                    } finally {
                        try { connection.setAutoCommit(previousAutoCommit); } catch (SQLException ignored) { }
                    }
                }
            });
        }
        @Override public CompletableFuture<Integer> migrate(String historyTable, Collection<DatabaseMigration> migrations) {
            if (historyTable == null || !historyTable.matches("[A-Za-z][A-Za-z0-9_]{0,62}")) {
                return CompletableFuture.failedFuture(new IllegalArgumentException("historyTable must be a simple SQL identifier"));
            }
            Objects.requireNonNull(migrations, "migrations");
            List<DatabaseMigration> validated = new ArrayList<>();
            Set<Integer> versions = new HashSet<>();
            for (DatabaseMigration migration : migrations) {
                if (migration == null || !versions.add(migration.version())) {
                    return CompletableFuture.failedFuture(new IllegalArgumentException("Migrations must be non-null with unique versions"));
                }
                validated.add(migration);
            }
            List<DatabaseMigration> ordered = validated.stream()
                    .sorted(Comparator.comparingInt(DatabaseMigration::version)).toList();
            return async(() -> {
                try (Connection connection = getConnection()) {
                    boolean oldAutoCommit = connection.getAutoCommit();
                    connection.setAutoCommit(false);
                    try {
                        try (Statement statement = connection.createStatement()) {
                            statement.executeUpdate("CREATE TABLE IF NOT EXISTS " + historyTable
                                    + " (version INTEGER PRIMARY KEY, description VARCHAR(255) NOT NULL, applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                        }
                        int applied = 0;
                        for (DatabaseMigration migration : ordered) {
                            boolean exists;
                            try (PreparedStatement query = connection.prepareStatement(
                                    "SELECT version FROM " + historyTable + " WHERE version = ?")) {
                                query.setInt(1, migration.version());
                                try (ResultSet result = query.executeQuery()) { exists = result.next(); }
                            }
                            if (exists) continue;
                            for (String sql : migration.statements()) {
                                try (Statement statement = connection.createStatement()) { statement.execute(sql); }
                            }
                            try (PreparedStatement insert = connection.prepareStatement(
                                    "INSERT INTO " + historyTable + " (version, description) VALUES (?, ?)")) {
                                insert.setInt(1, migration.version());
                                insert.setString(2, migration.description());
                                insert.executeUpdate();
                            }
                            applied++;
                        }
                        connection.commit();
                        return applied;
                    } catch (Exception ex) {
                        try { connection.rollback(); } catch (SQLException rollbackError) { ex.addSuppressed(rollbackError); }
                        throw ex;
                    } finally {
                        try { connection.setAutoCommit(oldAutoCommit); } catch (SQLException ignored) { }
                    }
                }
            });
        }
        @Override public boolean isClosed() { return closed.get(); }
        @Override public void close() {
            if (!closed.compareAndSet(false, true)) return;
            executor.shutdown();
            Connection connection;
            while ((connection = idle.poll()) != null) closePhysical(connection);
        }
    }

    private static final class IntegrationManagerImpl implements IntegrationManager, Listener {
        private static final Map<String, String> BUILT_IN_HOOKS = Map.of(
                "vault", "eve.integration.internal.VaultHookImpl",
                "placeholderapi", "eve.integration.internal.PlaceholderAPIHookImpl",
                "luckperms", "eve.integration.internal.LuckPermsHookImpl",
                "protocollib", "eve.integration.internal.ProtocolLibHookImpl",
                "packetevents", "eve.integration.internal.PacketEventsHookImpl",
                "worldguard", "eve.integration.internal.WorldGuardHookImpl"
        );

        private final JavaPlugin plugin;
        private final MaeveLogger logger;
        private final Map<String, IntegrationHook> hooks = new ConcurrentHashMap<>();
        private final Set<String> activeHooks = ConcurrentHashMap.newKeySet();

        private IntegrationManagerImpl(JavaPlugin plugin, MaeveLogger logger) {
            this.plugin = plugin;
            this.logger = logger;
            Bukkit.getPluginManager().registerEvents(this, plugin);

            // Soft dependencies are normally enabled before MaeveExpress. Discover those
            // immediately; PluginEnableEvent handles integrations enabled later.
            for (Plugin dependency : plugin.getServer().getPluginManager().getPlugins()) {
                if (dependency.isEnabled()) activateBuiltIn(dependency);
            }
        }

        @EventHandler
        public void onPluginEnable(PluginEnableEvent event) {
            activateBuiltIn(event.getPlugin());
            String key = event.getPlugin().getName().toLowerCase(Locale.ROOT);
            IntegrationHook hook = hooks.get(key);
            if (hook == null || activeHooks.contains(key)) return;
            initialize(hook, event.getPlugin(), key);
        }

        @EventHandler
        public void onPluginDisable(PluginDisableEvent event) {
            String key = event.getPlugin().getName().toLowerCase(Locale.ROOT);
            IntegrationHook hook = hooks.get(key);
            if (hook == null || !activeHooks.remove(key)) return;
            try {
                hook.disable();
                logger.info("Integration disabled: " + hook.pluginName());
            } catch (Throwable ex) {
                logger.warning("Integration hook cleanup failed: " + hook.pluginName(), ex);
            }
        }

        private void activateBuiltIn(Plugin dependency) {
            String key = dependency.getName().toLowerCase(Locale.ROOT);
            String implementation = BUILT_IN_HOOKS.get(key);
            if (implementation == null || hooks.containsKey(key)) return;

            try {
                Class<?> type = Class.forName(implementation, true, plugin.getClass().getClassLoader());
                Object instance = type.getDeclaredConstructor().newInstance();
                if (!(instance instanceof IntegrationHook hook)) {
                    throw new IllegalStateException(implementation + " does not implement IntegrationHook");
                }
                IntegrationHook previous = hooks.putIfAbsent(key, hook);
                if (previous == null) initialize(hook, dependency, key);
            } catch (ReflectiveOperationException | LinkageError ex) {
                logger.warning("Could not load optional integration adapter for " + dependency.getName()
                        + ". Check that the installed plugin exposes its API.", ex);
            } catch (Throwable ex) {
                logger.warning("Could not initialize optional integration adapter for " + dependency.getName(), ex);
            }
        }

        private void initialize(IntegrationHook hook, Plugin dependency, String key) {
            try {
                if (hook.enable(dependency)) {
                    activeHooks.add(key);
                    logger.info("Integration enabled: " + hook.pluginName());
                } else {
                    logger.warning("Integration hook did not initialize: " + hook.pluginName());
                }
            } catch (Throwable ex) {
                logger.warning("Integration hook failed to initialize: " + hook.pluginName(), ex);
            }
        }

        @Override
        public boolean isPluginEnabled(String pluginName) {
            return pluginName != null && plugin.getServer().getPluginManager().isPluginEnabled(pluginName);
        }

        @Override
        public void register(IntegrationHook hook) {
            Objects.requireNonNull(hook, "hook");
            if (hook.pluginName() == null || hook.pluginName().isBlank()) {
                throw new IllegalArgumentException("hook pluginName must not be blank");
            }
            String key = hook.pluginName().toLowerCase(Locale.ROOT);
            IntegrationHook old = hooks.putIfAbsent(key, hook);
            if (old != null) {
                throw new IllegalArgumentException("An integration hook is already registered for " + hook.pluginName());
            }
            Plugin dependency = plugin.getServer().getPluginManager().getPlugin(hook.pluginName());
            if (dependency != null && dependency.isEnabled()) initialize(hook, dependency, key);
        }

        @Override
        public void unregister(String pluginName) {
            if (pluginName == null) return;
            String key = pluginName.toLowerCase(Locale.ROOT);
            IntegrationHook hook = hooks.remove(key);
            if (hook != null && activeHooks.remove(key)) {
                try {
                    hook.disable();
                } catch (Throwable ex) {
                    logger.warning("Integration hook cleanup failed: " + pluginName, ex);
                }
            }
        }

        @Override
        public Optional<IntegrationHook> hook(String pluginName) {
            return pluginName == null
                    ? Optional.empty()
                    : Optional.ofNullable(hooks.get(pluginName.toLowerCase(Locale.ROOT)));
        }

        @Override
        public Collection<String> registeredHooks() {
            return hooks.values().stream()
                    .map(IntegrationHook::pluginName)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        }

        @Override
        public void close() {
            for (String pluginName : List.copyOf(hooks.keySet())) unregister(pluginName);
        }
    }

    private static final class MaeveSecurityManagerImpl implements MaeveSecurityManager {
        @Override public boolean hasPermission(CommandSender sender, String permission) {
            return sender != null && permission != null && !permission.isBlank() && sender.hasPermission(permission);
        }
        @Override public boolean isValidText(String value, int minLength, int maxLength) {
            return value != null && minLength >= 0 && maxLength >= minLength
                    && value.length() >= minLength && value.length() <= maxLength;
        }
        @Override public boolean isValidUuid(String value) {
            if (value == null || !value.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) return false;
            try { UUID.fromString(value); return true; } catch (IllegalArgumentException ex) { return false; }
        }
        @Override public boolean isSafeIdentifier(String value) {
            return value != null && value.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,63}");
        }
        @Override public String sanitizePlainText(String value, int maxLength) {
            if (maxLength < 0) throw new IllegalArgumentException("maxLength must not be negative");
            if (value == null || maxLength == 0) return "";
            String cleaned = value.replaceAll("(?i)[&§][0-9A-FK-ORX]", "")
                    .replaceAll("<[^<>]{1,64}>", "")
                    .replaceAll("\\p{Cntrl}", "");
            return cleaned.length() <= maxLength ? cleaned : cleaned.substring(0, maxLength);
        }
        @Override public String mask(String value) {
            if (value == null || value.isEmpty()) return "";
            int visible = Math.min(4, value.length());
            return "*".repeat(value.length() - visible) + value.substring(value.length() - visible);
        }
        @Override public RateLimiter createRateLimiter(int maxActions, Duration window) {
            if (maxActions < 1) throw new IllegalArgumentException("maxActions must be at least 1");
            if (window == null || window.isZero() || window.isNegative()) throw new IllegalArgumentException("window must be positive");
            return new FixedWindowRateLimiter(maxActions, window.toNanos());
        }
        @Override public boolean sha256Matches(Path file, String expectedHex) throws IOException {
            Objects.requireNonNull(file, "file");
            if (expectedHex == null || !expectedHex.matches("(?i)[0-9a-f]{64}")) return false;
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                try (InputStream input = Files.newInputStream(file)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = input.read(buffer)) >= 0) digest.update(buffer, 0, read);
                }
                return MessageDigest.isEqual(digest.digest(), HexFormat.of().parseHex(expectedHex));
            } catch (NoSuchAlgorithmException ex) {
                throw new IllegalStateException("SHA-256 is unavailable on this Java runtime", ex);
            }
        }
    }

    private static final class FixedWindowRateLimiter implements RateLimiter {
        private final int maxActions;
        private final long windowNanos;
        private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
        private final AtomicLong calls = new AtomicLong();
        private FixedWindowRateLimiter(int maxActions, long windowNanos) {
            this.maxActions = maxActions; this.windowNanos = windowNanos;
        }
        @Override public boolean tryAcquire(String key) {
            if (key == null || key.isBlank()) throw new IllegalArgumentException("key must not be blank");
            long now = System.nanoTime();
            if ((calls.incrementAndGet() & 255L) == 0L) {
                windows.entrySet().removeIf(entry -> now - entry.getValue().startedAt >= windowNanos);
            }
            AtomicBoolean allowed = new AtomicBoolean();
            windows.compute(key, (ignored, previous) -> {
                Window current = previous;
                if (current == null || now - current.startedAt >= windowNanos) current = new Window(now, 0);
                if (current.count < maxActions) {
                    current.count++;
                    allowed.set(true);
                }
                return current;
            });
            return allowed.get();
        }
        @Override public void reset(String key) { if (key != null) windows.remove(key); }
        @Override public void clear() { windows.clear(); }
        private static final class Window {
            private final long startedAt;
            private int count;
            private Window(long startedAt, int count) { this.startedAt = startedAt; this.count = count; }
        }
    }
}
