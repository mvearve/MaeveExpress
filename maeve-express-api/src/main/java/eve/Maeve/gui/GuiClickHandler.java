package eve.Maeve.gui;

/**
 * Handles a click on a slot owned by a MaeveExpress GUI.
 *
 * @since 0.2.0
 */
@FunctionalInterface
public interface GuiClickHandler {
    /** @param click immutable event context */
    void onClick(GuiClick click);
}
