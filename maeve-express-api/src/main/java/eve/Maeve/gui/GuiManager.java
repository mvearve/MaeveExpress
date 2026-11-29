package eve.Maeve.gui;

import org.bukkit.plugin.Plugin;
import java.util.Optional;

/** Creates and manages inventory GUIs owned by dependent plugins. */
public interface GuiManager {
    /** Creates a GUI with 1–6 rows and an ID unique to its owner. */
    Gui create(Plugin owner, String id, String title, int rows);

    /** Resolves a GUI by owner and ID. */
    Optional<Gui> get(Plugin owner, String id);

    /** Closes all MaeveExpress GUIs and clears the registry. */
    void closeAll();

    /** Closes and unregisters GUIs owned by one plugin. */
    void closeAll(Plugin owner);
}
