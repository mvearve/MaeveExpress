# Initialization

This guide explains how a consumer plugin installs and resolves the typed MaeveExpress API.

## 1. Install the runtime plugin

Place `MaeveExpress-1.0.0.jar` in the Paper server's `plugins/` directory. MaeveExpress must be installed on the same server as every plugin that declares it as a hard dependency.

## 2. Declare the runtime dependency

Add MaeveExpress to the consumer plugin's `plugin.yml`:

```yaml
name: ExamplePlugin
version: 1.0.0
main: com.example.plugin.ExamplePlugin
api-version: '1.21'
depend:
  - MaeveExpress
```

Use `depend` when the consumer cannot operate without MaeveExpress. Paper loads MaeveExpress first and does not enable the consumer if the dependency is unavailable. Use `softdepend` only when a real fallback implementation exists.

## 3. Add the compile-time API dependency

The `plugin.yml` entry controls runtime load order; it does not add Java classes to the compiler classpath. If consumer source imports `MaeveExpressAPI`, include the API artifact at compile time.

Gradle:

```gradle
repositories {
    maven { url = uri('https://jitpack.io') }
    maven { url = uri('https://repo.papermc.io/repository/maven-public/') }
}

dependencies {
    compileOnly 'io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT'
    compileOnly 'com.github.mvearve.MaeveExpress:maeve-express-api:v1.0.0'
}
```

Maven:

```xml
<repositories>
    <repository>
        <id>jitpack</id>
        <url>https://jitpack.io</url>
    </repository>
    <repository>
        <id>papermc</id>
        <url>https://repo.papermc.io/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.21.11-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>com.github.mvearve.MaeveExpress</groupId>
        <artifactId>maeve-express-api</artifactId>
        <version>v1.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

The JitPack coordinates below resolve from the public `mvearve/MaeveExpress` repository and the `v1.0.0` tag. Check the [JitPack build page](https://jitpack.io/#mvearve/MaeveExpress/v1.0.0) if the artifact has not been built yet. Do not shade the API artifact into the consumer JAR.

## 4. Resolve the service during startup

```java
package com.example.plugin;

import eve.MaeveExpressAPI;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExamplePlugin extends JavaPlugin {
    private MaeveExpressAPI maeve;

    @Override
    public void onEnable() {
        maeve = MaeveExpressAPI.get().orElse(null);
        if (maeve == null) {
            getLogger().severe("MaeveExpress API service is unavailable.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        maeve.logger().info("ExamplePlugin connected to MaeveExpress " + maeve.version());
    }

    @Override
    public void onDisable() {
        // Close resources owned by ExamplePlugin here.
        maeve = null;
    }
}
```

The API service is registered by the `eve.MaeveExpress` main plugin class. Consumers should import only `eve.*` types and must not depend on internal implementation classes.

## 5. Optional integrations

MaeveExpress declares Vault, PlaceholderAPI, LuckPerms, ProtocolLib, PacketEvents, and WorldGuard as soft dependencies. Access an available adapter directly through maeve.integrations(); consumer plugins do not need to write their own hook classes. See the integration examples in code-examples.md.

## 6. Lifecycle rules

- Resolve the service in `onEnable()`, after Paper loads declared dependencies.
- Do not access the API from static initialization.
- Keep API references only while the provider is enabled.
- Close consumer-owned database pools and other resources in the consumer's `onDisable()`.
- Do not manually enable, disable, or reload MaeveExpress.
- Check availability of optional integrations before using them.

For the exact interface and method contracts, see the [API Reference](../docs/api-reference/README.md).
