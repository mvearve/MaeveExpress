# Integrations

The Integrations module provides a unified way for MaeveExpress to detect, connect to, and interact with supported third-party plugins. Integrations are designed to remain optional so that plugins can use MaeveExpress without requiring every supported dependency.

## Features

### 1. PlaceholderAPI
Provides integration with PlaceholderAPI for resolving placeholders supplied by external plugins.

**Features:**
- Detect PlaceholderAPI availability
- Register or use supported placeholder expansions
- Resolve placeholders with player context
- Handle missing integration gracefully

**Purpose:**
Allows messages and other plugin features to use placeholders provided by PlaceholderAPI.

### 2. Vault
Provides integration with Vault-compatible services.

**Features:**
- Detect Vault availability
- Access supported economy services
- Access supported permission or chat providers where applicable
- Handle unavailable service providers

**Purpose:**
Allows plugins to use common economy and related service interfaces through Vault.

### 3. LuckPerms
Provides integration with LuckPerms.

**Features:**
- Detect LuckPerms availability
- Access supported permission data and APIs
- Query user permission information
- Handle unavailable or unloaded providers

**Purpose:**
Allows plugins to use LuckPerms-specific capabilities without hard-coding the dependency into their core logic.

### 4. WorldGuard
Provides integration with WorldGuard.

**Features:**
- Detect WorldGuard availability
- Query supported region information
- Check supported region flags and membership
- Handle worlds or regions that cannot be resolved

**Purpose:**
Allows plugins to make region-aware decisions using WorldGuard when installed.

### 5. ProtocolLib
Provides integration with ProtocolLib for features that require supported packet-level access.

**Features:**
- Detect ProtocolLib availability
- Access supported packet events and utilities
- Manage integration registration and cleanup
- Handle unsupported API or protocol conditions

**Purpose:**
Makes packet-related capabilities available to plugins that explicitly require them.

### 6. Plugin Detection
Provides utilities for checking whether plugins and their required services are available.

**Features:**
- Check plugin presence
- Check plugin enabled state
- Check supported service availability
- Report dependency status

**Purpose:**
Allows plugins to determine which optional features can be enabled at runtime.

### 7. Hook Manager
Provides centralized lifecycle management for third-party integrations.

**Features:**
- Register integration hooks
- Initialize hooks when dependencies are available
- Disable or clean up hooks
- Track hook status
- Handle hook initialization failures

**Purpose:**
Keeps external plugin integration logic organized and isolated.

### 8. Dependency Checker
Provides checks for required and optional plugin dependencies.

**Features:**
- Validate required dependencies
- Detect missing optional dependencies
- Check supported dependency versions where available
- Report compatibility issues

**Purpose:**
Helps plugins identify missing or incompatible dependencies before using integration features.

## Integration

The Integrations module works with Core Components for service registration and logging. Other MaeveExpress modules can request optional integration services through the Hook Manager.

## Notes

- Third-party integrations must remain optional unless a consuming plugin explicitly declares them as required.
- Integration code must verify plugin and service availability before use.
- Missing optional dependencies should disable only the related integration feature, not the entire library.
- Supported API versions and compatibility ranges will be defined during implementation planning.

## Version 0.2.0 implementation status

**Implemented:** Optional-plugin detection, generic consumer-defined hooks, immediate initialization when a dependency is already enabled, retries on Paper plugin-enable events, and hook cleanup on dependency disable or manager shutdown.

**Still outside this release:** Bundled adapters for PlaceholderAPI, Vault, LuckPerms, WorldGuard, and ProtocolLib. The generic hook contract is the extension point for those integrations.
