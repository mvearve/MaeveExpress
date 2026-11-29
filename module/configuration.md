# Configuration

The Configuration module provides centralized systems for loading, managing, generating, validating, and reloading configuration files used by MaeveExpress and its dependent plugins.

It is designed to let developers configure plugin behavior through YAML files without manually implementing configuration handling for every plugin.

## Features

### 1. YAML Configuration Loader
Provides a system for reading and loading YAML configuration files.

**Features:**
- Load YAML configuration files
- Retrieve values by key or path
- Support nested configuration structures
- Handle missing configuration files
- Handle YAML parsing errors

**Purpose:**
Provides a consistent way for plugins to read YAML configuration data.

### 2. Configuration Manager
Provides a centralized manager for accessing and managing loaded configuration data.

**Features:**
- Retrieve configuration values
- Modify configuration values at runtime
- Check whether a key exists
- Manage multiple configuration files
- Save configuration changes to disk

**Purpose:**
Allows components and plugins to access configuration data without implementing separate managers.

### 3. Configuration Generation
Provides a system for creating configuration files from predefined defaults.

**Features:**
- Create configuration files when missing
- Generate initial configuration data
- Preserve existing configuration files
- Provide default configuration structures

**Purpose:**
Ensures that plugins have the required initial configuration without overwriting user settings.

### 4. Configuration Reload
Provides a mechanism for reloading configuration files without restarting the server.

**Features:**
- Reload configuration data from disk
- Update active configuration data
- Handle reload failures
- Report reload results and status

**Purpose:**
Allows configuration changes to be applied while the server is running, provided the affected components support runtime updates.

### 5. Configuration Validation
Provides a system for checking configuration data against predefined rules.

**Features:**
- Data type validation
- Required value validation
- Range and boundary validation
- Configuration structure validation
- Configuration error reporting

**Purpose:**
Reduces errors caused by invalid configuration and helps developers identify settings that need correction.

### 6. Default Values
Provides fallback values when configuration keys are missing or contain invalid values.

**Features:**
- Define default values
- Retrieve values with fallbacks
- Supply defaults for incomplete configurations
- Define defaults by configuration key

**Purpose:**
Ensures that plugins have usable configuration values when some settings have not been explicitly defined.

### 7. Configuration Sections
Provides a way to organize configuration data into sections based on plugin features or responsibilities.

**Features:**
- Access specific configuration sections
- Manage keys within a section
- Support nested sections
- Separate configuration by context

**Purpose:**
Keeps configuration structures organized and maintainable as the number of settings grows.

## Integration

The Configuration module is designed for use by all modules and plugins that depend on MaeveExpress.

It can use the Core Components Logger System to report configuration loading, validation, and reload events.

## Notes

- YAML is the primary configuration format.
- A failed reload must not replace the active configuration with data that could not be loaded or validated.
- Default configuration generation must not overwrite an existing user configuration.
- Runtime configuration changes depend on whether the affected components can apply updated values.
- API details, validation rules, and persistence strategies will be defined during implementation planning.

## Version 0.2.0 implementation status

**Implemented:** Plugin-owned YAML loading, safe relative-path checks, resource copy-if-missing, empty-file creation, mutable configuration access, save, reload with preservation on parse failure, default values, immutable validation schemas, required/type checks, and inclusive numeric bounds.

**Still outside this release:** Cross-file transactions, automated configuration migration between versions, and a centralized secret-management/key store. Schema validation reports problems but does not silently rewrite invalid values.
