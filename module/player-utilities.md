# Player Utilities

The Player Utilities module provides reusable tools for looking up players, managing player identities, checking permissions, communicating with players, and handling player-related data.

## Features

### 1. Player Lookup
Provides methods for finding players using supported identifiers.

**Features:**
- Find online players
- Find offline players where supported
- Lookup by UUID
- Lookup by player name
- Handle missing or unavailable player results

**Purpose:**
Gives plugins a consistent way to locate player references.

### 2. UUID Management
Provides utilities for working with player UUIDs.

**Features:**
- Retrieve player UUIDs
- Resolve supported player identifiers to UUIDs
- Validate UUID values
- Use UUIDs as stable player identifiers

**Purpose:**
Encourages reliable player identification without depending solely on changeable player names.

### 3. Permission Handling
Provides a unified interface for checking player permissions.

**Features:**
- Check permission nodes
- Check permissions for online players
- Support permission-provider integrations when available
- Handle default permission behavior

**Purpose:**
Simplifies permission checks and keeps permission logic consistent across plugins.

### 4. Player Messaging
Provides convenient access to player-facing message delivery.

**Features:**
- Send chat messages
- Send ActionBar messages
- Send titles and subtitles
- Integrate with Message Manager formatting

**Purpose:**
Allows plugins to communicate with players through a consistent API.

### 5. Online and Offline Player Support
Provides utilities for operations involving both online and offline player records.

**Features:**
- Handle online player references
- Retrieve supported offline player information
- Distinguish online state from stored player data
- Handle unavailable or incomplete player information

**Purpose:**
Allows plugins to work with player identities and stored information regardless of current connection state.

### 6. Player Data Management
Provides a common approach to managing plugin-owned player data.

**Features:**
- Retrieve and update player data
- Associate data with player UUIDs
- Support persistence through compatible storage modules
- Handle missing player data

**Purpose:**
Reduces repeated player-data handling logic across dependent plugins.

## Integration

Player Utilities can integrate with Core Components, Message Manager, Database, and optional permission providers.

## Notes

- UUIDs should be preferred over player names as persistent identifiers.
- Operations that require an online player must check their current connection state.
- Offline player support is limited to information available through the server or configured storage.
- Player data ownership and persistence rules must be defined by each feature using the module.

## Version 0.2.0 implementation status

**Implemented:** Online lookup by UUID or exact name, immutable online-player snapshots, Bukkit offline-player references by UUID or name, and permission checks.

**Still outside this release:** Persistent player-profile storage, general-purpose player-data repositories, and cross-server player data. Offline references are supplied by Bukkit and do not imply that MaeveExpress stores arbitrary player data.
