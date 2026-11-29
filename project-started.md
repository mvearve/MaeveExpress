# Getting Started

## Requirements

- Java 21 or newer.
- A Paper server compatible with the Paper API 1.21.11 compile target.
- MaeveExpress `0.4.0` plugin JAR.

## Install the runtime plugin

1. Build the project with `./gradlew clean build`, or obtain the release JAR.
2. Copy `maeve-express-plugin/build/libs/MaeveExpress-0.4.0.jar` into the server's `plugins/` directory.
3. Start or restart the Paper server and check the server log for the MaeveExpress enable message.
4. Declare `depend: [MaeveExpress]` in every consumer plugin that requires the API.

## Use the API from another plugin

Add `maeve-express-api` as a compile-only dependency (`compileOnly` in Gradle or `provided` in Maven), then resolve `MaeveExpressAPI` from `MaeveExpressAPI.get()` during the consumer plugin's `onEnable()` method. Do not shade or bundle another copy of the API classes. See [Developer Guide](developer-guide/initialization.md) for complete setup and examples.

## Database and integrations

MaeveExpress does not bundle JDBC drivers. Install the appropriate driver when using SQLite, MySQL, or MariaDB. Built-in optional adapters are available for Vault, PlaceholderAPI, LuckPerms, ProtocolLib, PacketEvents, and WorldGuard. Install only the third-party plugins the server needs; MaeveExpress does not bundle their JARs.

## Build and documentation

Run `./gradlew clean build` from the repository root with JDK 21. See [API Reference](docs/api-reference/README.md), [module specifications](module/), and the [Developer Guide](developer-guide/).

## Compatibility note

The build targets Paper API `1.21.11-R0.1-SNAPSHOT` and Java 21. Compatibility with Paper 26.1+ is not claimed.
