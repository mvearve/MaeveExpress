# MaeveExpress Repository Structure

```text
MaeveExpress/
├── maeve-express-api/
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
├── maeve-express-plugin/
│   ├── src/main/java/eve/
│   │   ├── MaeveExpress.java
│   │   └── MaeveExpressProvider.java
│   └── src/main/resources/plugin.yml
├── docs/api-reference/README.md
├── module/
├── developer-guide/
├── gradle/wrapper/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── README.md
└── CHANGELOG.md
```

## Documentation map

- [Overview](project-overview.md): purpose, architecture, compatibility, and implementation boundaries.
- [Getting Started](project-started.md): server requirements and installation.
- [Modules](module/): scope, behavior, and implementation status of all nine modules.
- [Developer Guide](developer-guide/): initialization, module registration, examples, and best practices.
- [API Reference](docs/api-reference/README.md): public types, methods, behavior, and threading contracts.
- [Changelog](CHANGELOG.md): release history and package migration notes.
