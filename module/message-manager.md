# Message Manager

The Message Manager module provides centralized systems for formatting and sending messages to players through communication channels available in Paper.

It allows plugins using MaeveExpress to send consistently formatted messages without separately implementing parsing, placeholder processing, and message delivery.

## Features

### 1. MiniMessage and Legacy Color Support
Provides support for formatting messages with MiniMessage and legacy color codes.

**Features:**
- MiniMessage parsing
- Legacy color code support
- Processing based on the input format
- Handling invalid message formatting

**Purpose:**
Gives developers the flexibility to use modern message formatting while maintaining compatibility with commonly used legacy formats.

### 2. Placeholder Support
Provides a placeholder system that replaces tokens in messages with dynamic values.

**Features:**
- Placeholder replacement
- Built-in MaeveExpress placeholders
- Integration with external placeholder providers when available
- Placeholder processing before message delivery

**Purpose:**
Allows messages to display dynamic information, such as player names and data supplied by other plugins.

### 3. Chat Messages
Provides methods for sending messages to players through chat.

**Features:**
- Send messages to individual players
- Send messages to multiple players
- Send processed and formatted messages
- Support multi-line messages

**Purpose:**
Provides a standard chat messaging API for all plugins using MaeveExpress.

### 4. ActionBar
Provides methods for displaying short messages in a player's ActionBar.

**Features:**
- Send ActionBar messages
- Support MiniMessage and legacy color codes
- Support placeholders
- Consistent message formatting

**Purpose:**
Allows plugins to display brief information without occupying the player's chat area.

### 5. Titles and Subtitles
Provides methods for displaying titles and subtitles on a player's screen.

**Features:**
- Send titles
- Send subtitles
- Configure fade-in, stay, and fade-out durations
- Support placeholders and message formatting

**Purpose:**
Makes it easier for plugins to display important information and visual notifications.

### 6. Sound Notifications
Provides methods for playing sound effects as part of player notifications.

**Features:**
- Play sounds for players
- Configure volume and pitch
- Use built-in Minecraft sounds
- Handle invalid sound identifiers

**Purpose:**
Adds optional audio feedback that can accompany chat messages, ActionBars, or titles.

### 7. Message Formatter
Provides a message-processing system that prepares content before it is sent through a supported communication channel.

**Features:**
- Process color formats
- Resolve placeholders
- Provide a consistent formatting pipeline
- Support player context when required
- Separate formatting from message delivery

**Purpose:**
Ensures messages are processed consistently and reduces duplicated formatting logic across plugins.

## Integration

The Message Manager module is designed for use by all modules and plugins that depend on MaeveExpress.

It can use the Core Components Logger System to report parsing errors. Placeholder Support can also connect to external placeholder providers through optional integrations.

## Notes

- MiniMessage is the preferred format for new messages, while legacy color codes remain supported for compatibility.
- Placeholders must be resolved with the appropriate context, especially when messages are sent to a specific player.
- Message formatting should remain separate from message delivery so the formatter can be reused across channels.
- Sound notifications are optional and do not need to accompany every message.
- External placeholder integrations must not be mandatory dependencies of the core module.
- API details, processing order, and fallback behavior will be defined during implementation planning.

## Version 0.2.0 implementation status

**Implemented:** MiniMessage and legacy formatting, player name/UUID tokens, literal custom placeholders, chat, multi-recipient sends, online broadcast, ActionBar, title/subtitle timing, and sound notifications.

**Still outside this release:** A bundled PlaceholderAPI expansion, a broad built-in placeholder catalogue, and external-provider adapters. Custom literal placeholder resolvers are available as the extension point.
