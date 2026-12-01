# Changelog

## 1.0.0 - Stable release

### Released
- Promoted the existing public API and nine implemented service areas to the 1.0.0 stable release line.
- Published versioned API and runtime artifacts from the `v1.0.0` Git tag through JitPack.

### Included modules
- Core Components, Configuration, Message Manager, Player Utilities, Item Utilities, GUI Framework, Database, Integrations, and Security.

### Compatibility and scope
- Java 21 and Paper API compile target `1.21.11-R0.1-SNAPSHOT`.
- Consumer plugins compile against `maeve-express-api` using `compileOnly` / `provided` and declare `MaeveExpress` as a runtime dependency.
- Optional third-party integrations remain server-provided; their plugin JARs are not bundled. JDBC drivers must be supplied by the server/runtime.
- This release does not claim Paper 26.1+ or Folia scheduler support.

### Verification
- MaeveLab's recorded Paper 1.21.11 module test run: 169 passed, 11 skipped due to unavailable online-player or optional-plugin conditions, 0 failed.
- A clean Gradle build and JitPack artifact resolution are release checks; their results are recorded separately from this changelog entry.

## 0.4.0 - Development

### Added
- Optional built-in integration adapters for Vault, PlaceholderAPI, LuckPerms, ProtocolLib, PacketEvents, and WorldGuard.
- Typed IntegrationManager accessors so consumer plugins can use integrations directly from MaeveExpressAPI.
- Vault economy access, PlaceholderAPI parsing, asynchronous LuckPerms lookups, WorldGuard build/region queries, and access to PacketEvents/ProtocolLib API instances.
- Optional dependency declarations and compile-only Gradle dependencies/repositories for all six integrations.

### Changed
- Updated project and plugin descriptor versions to 0.4.0.
- Integration adapters load lazily only when their optional plugin is enabled, so missing plugins do not prevent MaeveExpress from starting.
- Updated integration and developer documentation.

### Compatibility
- This is an additive API update from 0.3.0. Existing consumer imports remain unchanged.
- Third-party plugin JARs are not bundled in MaeveExpress.

### Verification
- MaeveLab completed all nine module suites on Paper 1.21.11: 169 passed, 11 skipped for unavailable online-player/optional-plugin conditions, and 0 failed.
- The 0.x development series continues while planned API additions and practical consumer-plugin validation are completed; 1.0.0 is reserved for after those milestones.

## 0.3.0 - Development

### Changed
- Moved the public API facade to `eve.MaeveExpressAPI`.
- Moved all public API support types into subpackages directly under `eve` (for example, `eve.database` and `eve.config`).
- Removed the former `eve.Maeve` package directory and updated runtime imports, examples, and API documentation.
- Kept the Paper runtime entry point at `eve.MaeveExpress`.

### Compatibility
- This is a breaking package change for consumer plugins using the 0.2.0 API; update imports to `eve.MaeveExpressAPI` and the `eve.*` subpackages.
- The runtime plugin ID remains `MaeveExpress`.

### Verification
- Gradle API/plugin build passes; the generated API and plugin JARs contain the new `eve` packages and no `eve/Maeve/` classes.
- Live Paper-server integration testing remains pending.

## 0.2.0 - Development

### Changed
- Migrated the complete public API package root from `com.maevalabs.maeveexpress.api` to `eve.Maeve`.
- Kept the runtime Paper entry point at `eve.MaeveExpress`.
- Expanded the public API and updated the consumer documentation for the package migration.

### Added
- Consumer-defined module registry with dependency ordering and lifecycle handling.
- Typed event bus with priority ordering and subscription handles.
- Configuration schemas, defaults, and validation.
- Multi-recipient message sending and broadcast helpers.
- Online-player snapshots and offline lookup by name.
- Item PDC read/remove helpers and enchantment inspection/removal.
- GUI global click handlers, lookup, and owner-scoped cleanup.
- Versioned, transactional JDBC migration runner.
- Automatic integration-hook initialization and cleanup on dependency lifecycle events.
- Security identifier validation, basic plain-text cleanup, and periodic rate-limiter key cleanup.

### Compatibility
- Consumer plugins must update imports to the `eve.Maeve.*` package root.
- The runtime plugin ID and main class remain `MaeveExpress` and `eve.MaeveExpress`.

### Verification
- This changelog describes intended contents for the 0.2.0 development build. Build and archive verification results are recorded after compilation.
