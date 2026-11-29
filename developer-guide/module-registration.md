# Module Registration

MaeveExpress owns the lifecycle and registration of its internal service implementations. Consumer plugins obtain the public services through the `MaeveExpressAPI` entry point.

## MaeveExpress responsibilities

The MaeveExpress plugin is responsible for:

- Creating its public service provider.
- Registering `MaeveExpressAPI` with Bukkit's `ServicesManager`.
- Initializing the module services exposed by the API.
- Publishing module/version metadata and a shared logger.
- Closing managed database pools and integration hooks when disabled.
- Unregistering its public service during shutdown.

## Consumer plugin responsibilities

A plugin that depends on MaeveExpress should:

1. Declare `depend: [MaeveExpress]` in `plugin.yml`.
2. Declare `maeve-express-api` as a compile-time-only dependency.
3. Resolve `MaeveExpressAPI.get()` during `onEnable()`.
4. Retain only the public API interfaces, not implementation classes.
5. Handle an unavailable service with a clear startup error.
6. Release its own resources during `onDisable()`.

## Service access

The public entry point is:

```java
Optional<MaeveExpressAPI> api = MaeveExpressAPI.get();
```

It uses Bukkit's `ServicesManager`. The returned service exposes configuration, messages, players, items, GUIs, databases, integrations, security utilities, logger, version, and module metadata.

The API artifact contains public interfaces and value types. The Paper plugin artifact provides those classes at runtime and registers the implementation. Consumer plugins must not bundle a second copy.

## Registration order

1. Paper loads MaeveExpress because it is declared as a hard dependency.
2. MaeveExpress creates its service implementation.
3. MaeveExpress registers `MaeveExpressAPI` with the `ServicesManager`.
4. Paper enables the consumer plugin.
5. The consumer plugin resolves the public API and checks the specific service it needs.

## Avoid

- Depending on internal implementation classes.
- Shading `maeve-express-api` into consumer plugin JARs.
- Accessing the service during static initialization.
- Retaining service references after provider shutdown.
- Assuming third-party plugin adapters are available; the initial release only includes plugin detection and a custom hook extension point.

## Register a consumer-defined module

The public `moduleManager()` registry is separate from Paper's plugin manager. Use it for optional subsystems owned by a consumer plugin. Declare dependencies between those subsystems by module ID:

```java
maeve.moduleManager().register(new MaeveModule() {
    @Override public String id() { return "example.storage"; }

    @Override public Collection<String> dependencies() {
        return List.of("example.configuration");
    }

    @Override public void enable(MaeveExpressAPI api) {
        api.logger().info("Storage module enabled");
    }

    @Override public void disable() {
        // Close module-owned resources here.
    }
});

boolean enabled = maeve.moduleManager().enable("example.storage");
```

Dependencies are enabled before the requested module. A module cannot be disabled while another enabled module depends on it. Unregister consumer modules during your own plugin shutdown after releasing their resources.

## Use the event bus

`events()` provides typed events for communication between modules. Subscriptions are synchronous on the thread used to post the event, so post Bukkit-facing events from the server thread.

```java
EventSubscription subscription = maeve.events().subscribe(
    ExampleReloadedEvent.class,
    EventPriority.NORMAL,
    event -> getLogger().info("Reload complete")
);

// Release the subscription during onDisable().
subscription.close();
```

Listener exceptions are logged and dispatch continues. The event bus is not a replacement for Bukkit's event system.
