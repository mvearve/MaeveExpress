# GUI Framework

The GUI Framework module provides tools for creating and managing interactive interfaces in Minecraft. It covers inventory-based GUIs and the native Minecraft Dialog API available in Minecraft 1.21.6 and later.

## Features

### 1. Item Builder
Provides a fluent way to create and configure GUI items.

**Features:**
- Configure item materials and amounts
- Set display names and lore
- Apply item metadata
- Build reusable GUI item definitions

**Purpose:**
Reduces repetitive item construction code when creating interfaces.

### 2. Click and Drag Handlers
Provides event handling for player interactions with inventory GUIs.

**Features:**
- Handle inventory clicks
- Handle item dragging
- Identify clicked GUI elements
- Control or cancel supported interactions

**Purpose:**
Allows GUI developers to define predictable interaction behavior.

### 3. Pagination System
Provides utilities for displaying large collections across multiple GUI pages.

**Features:**
- Split content into pages
- Navigate between pages
- Track the current page
- Handle empty and boundary pages

**Purpose:**
Makes large lists easier to browse within limited inventory space.

### 4. GUI Navigation
Provides navigation between related GUI screens.

**Features:**
- Open and close GUI screens
- Navigate between menus
- Track navigation context where needed
- Support back or return actions

**Purpose:**
Makes multi-screen interfaces easier to organize and use.

### 5. GUI Manager
Provides centralized registration and lifecycle management for inventory GUIs.

**Features:**
- Register GUI instances or definitions
- Open GUIs for players
- Track active GUI sessions
- Handle GUI cleanup

**Purpose:**
Keeps GUI creation and session management consistent across plugins.

### 6. Custom GUI Actions
Provides a way to attach custom behavior to GUI interactions.

**Features:**
- Define actions for GUI elements
- Handle player interaction context
- Support reusable action handlers
- Validate actions before execution

**Purpose:**
Separates interface layout from the behavior triggered by player interaction.

### 7. Native Minecraft Dialog API
Provides support for the native Minecraft Dialog API introduced in Minecraft 1.21.6.

**Features:**
- Create and display native dialogs
- Manage dialog lifecycle
- Support dialog input components
- Handle dialog actions and responses

**Purpose:**
Allows plugins to use native dialog interfaces alongside inventory-based GUIs.

### 8. Dialog Builder and Manager
Provides tools for constructing and managing native dialogs.

**Features:**
- Build dialog definitions
- Configure dialog layout and content
- Manage dialog registration
- Display dialogs to supported players

**Purpose:**
Makes native dialog creation reusable and organized.

### 9. Dialog Input Components
Provides supported input elements for collecting player responses.

**Features:**
- Define dialog input fields
- Configure input constraints where supported
- Retrieve submitted input values
- Handle missing or invalid input

**Purpose:**
Allows dialogs to collect structured information from players.

### 10. Dialog Action Handlers
Provides handlers for actions triggered by dialog responses.

**Features:**
- Register dialog actions
- Process submitted responses
- Execute associated callbacks
- Handle action failures

**Purpose:**
Connects dialog interactions to plugin behavior.

### 11. Dialog Navigation
Provides mechanisms for moving between related dialogs.

**Features:**
- Open follow-up dialogs
- Return to previous dialog flows where supported
- Preserve required navigation context
- Handle dialog transitions

**Purpose:**
Supports multi-step interaction flows using native dialogs.

### 12. Dialog Validation
Provides validation for dialog definitions and submitted input.

**Features:**
- Validate dialog configuration
- Validate required input
- Validate supported input constraints
- Report validation errors

**Purpose:**
Helps ensure dialog content and submitted values meet expected requirements.

### 13. Dialog Response Handling
Provides a consistent mechanism for receiving and processing dialog responses.

**Features:**
- Receive submitted response data
- Map input values to identifiers
- Dispatch response actions
- Handle invalid or incomplete responses

**Purpose:**
Allows plugins to process dialog submissions in a predictable manner.

## Integration

The GUI Framework can use Message Manager for text formatting, Player Utilities for player context, and Core Components for registration and lifecycle management.

## Notes

- Native Dialog API features require a compatible Minecraft server version and Paper API support.
- Inventory GUI and native dialog interfaces are separate interaction systems and may have different platform limitations.
- Dialog input, validation, and response behavior must follow the capabilities of the target API version.
- GUI event handlers must account for inventory lifecycle and player disconnects.

## Version 0.2.0 implementation status

**Implemented:** Owner-scoped inventory GUIs, item placement, per-slot and global click callbacks, drag callbacks, inventory interaction protection, registry lookup, global/owner-scoped close operations, and automatic cleanup when an owning plugin disables.

**Still outside this release:** Built-in pagination/navigation components, menu history stacks, and a stable native Minecraft Dialog API wrapper. GUI callbacks run on the Paper event thread.
