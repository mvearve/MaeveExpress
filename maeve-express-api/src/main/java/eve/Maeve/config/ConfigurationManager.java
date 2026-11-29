package eve.Maeve.config;

import org.bukkit.plugin.Plugin;
import java.io.IOException;

/**
 * Loads and tracks YAML configuration files owned by Paper plugins.
 *
 * @since 0.2.0
 */
public interface ConfigurationManager {
    /**
     * Loads a YAML file relative to the owner's data folder.
     *
     * <p>An existing file is not overwritten. If a matching resource exists in
     * the owner's plugin JAR, it is copied only when the destination is
     * missing. The implementation rejects absolute paths and normalized paths
     * that escape the plugin data folder.</p>
     *
     * @param owner plugin that owns the configuration file
     * @param fileName relative path to the YAML file
     * @return a managed configuration; repeated loads for the same owner/path
     *         return the cached instance
     * @throws IOException if the file cannot be created or initially parsed
     * @throws IllegalArgumentException if the path is blank, absolute, or escapes the data folder
     * @throws NullPointerException if owner is null
     */
    ManagedConfiguration load(Plugin owner, String fileName) throws IOException;
}
