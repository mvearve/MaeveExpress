# Changelog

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
