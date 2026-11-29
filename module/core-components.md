# Core Components

The Core Components module provides foundational systems used throughout the MaeveExpress library. It serves as the basis for plugin lifecycle coordination, service and module registration, version management, logging, and internal communication.

It is designed to provide a consistent structure for all plugins integrated with MaeveExpress.

## Features

### 1. Plugin Lifecycle Management
Provides a centralized system for managing the initialization and shutdown processes of plugins using MaeveExpress.

**Features:**
- Lifecycle event handling
- Initialization process management
- Plugin shutdown handling
- Resource cleanup
- Lifecycle state tracking

**Purpose:**
Ensures that plugin components are initialized and shut down in a structured and consistent manner.

### 2. Service and Module Registration
Provides a centralized registry for registering, accessing, and managing services and modules.

**Features:**
- Service registration and retrieval
- Module registration
- Module initialization management
- Duplicate registration handling
- Module availability checks

**Purpose:**
Allows plugins to register and access shared services and modules without repeatedly implementing their own registration systems.

### 3. Version Management
Provides systems for managing and checking the versions of MaeveExpress and its dependent plugins.

**Features:**
- Library version information
- Plugin version information
- Version comparison
- Compatibility checks
- Version requirement validation

**Purpose:**
Helps plugins identify the active library version and verify compatibility with their requirements.

### 4. Logger System
Provides a standardized logging system for MaeveExpress and all integrated plugins.

**Features:**
- Informational messages
- Warning messages
- Error messages
- Debug messages
- Custom logger formatting
- Plugin-specific logging context

**Purpose:**
Keeps logging across the MaeveLabs plugin ecosystem consistent and easy to read.

### 5. Internal Event System
Provides an internal event mechanism for communication between MaeveExpress components and integrated plugins.

**Features:**
- Custom event registration
- Event listener management
- Event dispatching
- Event priority handling
- Event cancellation support
- Decoupled communication between components

**Purpose:**
Allows components and plugins to communicate through events without unnecessary direct dependencies.

## Integration

The Core Components module is designed to be used by all modules and plugins that depend on MaeveExpress. It provides shared systems that other modules can reuse.

## Notes

- Paper's built-in plugin lifecycle remains responsible for loading and unloading plugins.
- MaeveExpress provides additional lifecycle management on top of Paper's native lifecycle.
- Plugin load order and dependencies are handled through Paper configuration, such as `depend` and `softdepend` in `plugin.yml`.
- Internal services and modules must be registered before other components attempt to access them.

## Version 0.2.0 implementation status

**Implemented:** Paper plugin entry point, Bukkit ServicesManager registration, semantic-version parsing/comparison, shared logging, consumer-defined module registration, recursive dependency activation, reverse dependency shutdown, module state reporting, and a typed event bus with priorities and removable subscriptions.

**Still outside this release:** A separate plugin lifecycle scheduler and cancellable event semantics. Paper remains responsible for the actual plugin load order and lifecycle.
