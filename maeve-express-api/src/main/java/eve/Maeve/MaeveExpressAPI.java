package eve.Maeve;

import eve.Maeve.config.ConfigurationManager;
import eve.Maeve.core.MaeveLogger;
import eve.Maeve.core.ModuleInfo;
import eve.Maeve.core.ModuleManager;
import eve.Maeve.core.SemanticVersion;
import eve.Maeve.database.DatabaseManager;
import eve.Maeve.event.EventBus;
import eve.Maeve.gui.GuiManager;
import eve.Maeve.integration.IntegrationManager;
import eve.Maeve.item.ItemUtilities;
import eve.Maeve.message.MessageManager;
import eve.Maeve.player.PlayerUtilities;
import eve.Maeve.security.MaeveSecurityManager;
import org.bukkit.Bukkit;

import java.util.Collection;
import java.util.Optional;

/** Stable public service contract exposed by the MaeveExpress Paper plugin. */
public interface MaeveExpressAPI {
    /** Resolves the registered API service after the MaeveExpress plugin has enabled. */
    static Optional<MaeveExpressAPI> get() {
        return Optional.ofNullable(Bukkit.getServicesManager().load(MaeveExpressAPI.class));
    }

    /** Returns the installed plugin's version string. */
    String version();

    /** Parses and returns the installed plugin's semantic version. */
    default SemanticVersion semanticVersion() { return SemanticVersion.parse(version()); }

    /** Returns the shared logging facade. */
    MaeveLogger logger();

    /** Returns immutable metadata for the nine built-in service areas. */
    Collection<ModuleInfo> modules();

    /** Returns the registry for consumer-defined modules. */
    ModuleManager moduleManager();

    /** Returns the typed internal event bus for consumer module communication. */
    EventBus events();

    /** Returns YAML configuration loading, defaults, and validation services. */
    ConfigurationManager configurations();

    /** Returns message formatting and delivery services. */
    MessageManager messages();

    /** Returns online/offline player lookup and permission utilities. */
    PlayerUtilities players();

    /** Returns item construction, metadata, PDC, and serialization utilities. */
    ItemUtilities items();

    /** Returns the inventory GUI manager. */
    GuiManager guis();

    /** Returns asynchronous JDBC connection-pool services. */
    DatabaseManager databases();

    /** Returns optional plugin detection and integration-hook lifecycle services. */
    IntegrationManager integrations();

    /** Returns server-side validation, integrity, masking, and rate-limiting utilities. */
    MaeveSecurityManager security();
}
