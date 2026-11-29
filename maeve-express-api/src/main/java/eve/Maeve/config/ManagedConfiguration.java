package eve.Maeve.config;

import org.bukkit.configuration.file.FileConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.List;

/** Represents a loaded YAML configuration and its backing file. */
public interface ManagedConfiguration {
    /** Returns the current active mutable Bukkit configuration. */
    FileConfiguration get();

    /** Returns the configuration file on disk. */
    File file();

    /** Returns whether a path currently has a configured value. */
    boolean contains(String path);

    /** Adds a default only when the path is currently absent. */
    void setDefault(String path, Object value);

    /** Applies the non-null defaults declared by a schema without overwriting existing values. */
    void applyDefaults(ConfigSchema schema);

    /** Validates the active configuration and returns an immutable list of problems. */
    List<String> validate(ConfigSchema schema);

    /** Reloads the backing file, retaining previous active values on parse failure. */
    boolean reload();

    /** Saves the active configuration to disk. */
    void save() throws IOException;
}
