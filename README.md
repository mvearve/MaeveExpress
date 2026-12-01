# MaeveExpress

**MaeveExpress** is a modular Paper plugin library and typed Java API for reusable server-side systems. It separates public API contracts from the runtime plugin implementation and exposes the API through Bukkit's ServicesManager.

> **Release:** `1.0.0` stable release
>
> **Main class:** `eve.MaeveExpress`
>
> **API package root:** `eve`

## Modules

| Module | Included capabilities |
|---|---|
| Core Components | Paper service registration, semantic version parsing, shared logger, consumer-defined module registry with dependencies and lifecycle, typed event bus with listener priorities and subscription handles |
| Configuration | Safe plugin-owned YAML loading, resource copy-if-missing, defaults, schema validation, save, and safe reload |
| Message Manager | MiniMessage and legacy formatting, player/custom tokens, chat, multi-recipient sends, broadcast, ActionBar, title/subtitle, and sound |
| Player Utilities | Online player lookup, online-player snapshots, offline UUID/name references, permission checks |
| Item Utilities | ItemStack builder, enchantment metadata, custom model data, typed PDC read/write/remove, comparison, copy, and serialization |
| GUI Framework | Owner-scoped inventory GUIs, per-slot and global click handlers, drag handling, protection, lookup, and owner cleanup |
| Database | Bounded JDBC pools, async parameterized query/update, transactions, ordered versioned migrations |
| Integrations | Optional-plugin detection, hook registry, automatic initialization on dependency enable, cleanup on dependency disable |
| Security | Permission and input checks, identifier validation, basic plain-text cleanup, masking, SHA-256 verification, fixed-window rate limiting |

## API validation and release status

The currently implemented public API has completed the MaeveLab test run across all nine modules on Paper 1.21.11:

- **169 passed**
- **11 skipped** because the checks require online players or optional third-party plugins that were not present in the test environment
- **0 failed**

This confirms the recorded module test coverage passes; it does not mean every possible runtime scenario or third-party integration has been exercised. The public API surface in this release is the stable 1.x contract; future compatible additions may be delivered in minor releases.

MaeveExpress **1.0.0** establishes the current public API surface as the stable release line. Future breaking API changes will require a major version increment; compatible additions and fixes will use the appropriate minor or patch version.

The implementation is a reusable library layer, not a complete server framework. Optional built-in adapters are provided for Vault, PlaceholderAPI, LuckPerms, PacketEvents, ProtocolLib, and WorldGuard. Third-party plugin JARs are not bundled. Persistent player profile storage, native Dialog API wrappers, JDBC driver bundling, database key management, and distributed rate limiting are not included.

## Requirements

- Java **21**.
- Paper API compile target **1.21.11-R0.1-SNAPSHOT**.
- The matching JDBC driver must be provided by the server/runtime when using JDBC.
- Compatibility with Paper 26.1+ is not claimed by this build.

## Project layout

```text
MaeveExpress/
├── maeve-express-api/        # Public API interfaces, records, enums, and value types
│   └── src/main/java/eve/
│       ├── MaeveExpressAPI.java
│       ├── config/
│       ├── core/
│       ├── database/
│       ├── event/
│       ├── gui/
│       ├── integration/
│       ├── item/
│       ├── message/
│       ├── player/
│       └── security/
├── maeve-express-plugin/     # Paper entry point and runtime implementations
│   └── src/main/java/eve/
│       ├── MaeveExpress.java
│       └── MaeveExpressProvider.java
├── docs/api-reference/       # Complete API reference
├── module/                   # Module specifications
├── developer-guide/          # Consumer plugin guides
├── gradle/wrapper/
├── build.gradle
├── settings.gradle
└── README.md
```

The runtime main class is **`eve.MaeveExpress`**. Public API classes use **`eve`** and subpackages such as `eve.database`. The runtime JAR includes public API classes. Consumers must use `compileOnly` / `provided` for the API dependency and must not bundle a duplicate copy.

## Build

Use the checked-in Gradle Wrapper from the project root with JDK 21.

```bash
./gradlew clean build
```

Build outputs:
- Plugin: `maeve-express-plugin/build/libs/MaeveExpress-1.0.0.jar`
- API: `maeve-express-api/build/libs/maeve-express-api-1.0.0.jar`
- API sources: `maeve-express-api/build/libs/maeve-express-api-1.0.0-sources.jar`
- API Javadocs: `maeve-express-api/build/libs/maeve-express-api-1.0.0-javadoc.jar`

## Consume the API

The `v1.0.0` API artifact is published by JitPack from the matching Git tag. Verify the artifact build status on the [JitPack build page](https://jitpack.io/#mvearve/MaeveExpress/v1.0.0) before consuming it.

Gradle:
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

Maven:
```xml
<dependency>
    <groupId>com.github.mvearve.MaeveExpress</groupId>
    <artifactId>maeve-express-api</artifactId>
    <version>v1.0.0</version>
    <scope>provided</scope>
</dependency>
```

Declare the runtime dependency in the consumer's `plugin.yml`:

```yaml
depend:
  - MaeveExpress
```

Resolve the service in `onEnable()`:

```java
import eve.MaeveExpressAPI;

MaeveExpressAPI maeve = MaeveExpressAPI.get()
    .orElseThrow(() -> new IllegalStateException("MaeveExpress is unavailable"));
```

The compile-only dependency makes API types available to source code. The Paper `depend` entry ensures MaeveExpress loads before the consumer plugin.

## Documentation

- [Complete API Reference](docs/api-reference/README.md)
- [Module specifications](module/)
- [Developer Guide](developer-guide/)
- [Project overview](project-overview.md)
- [Changelog](CHANGELOG.md)

Generate HTML Javadocs with `./gradlew :maeve-express-api:javadoc`. The result is written to `maeve-express-api/build/docs/javadoc/`.
