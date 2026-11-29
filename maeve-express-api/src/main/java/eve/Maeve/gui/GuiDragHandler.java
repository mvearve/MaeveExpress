package eve.Maeve.gui;

/**
 * Handles a drag gesture involving a MaeveExpress inventory GUI.
 *
 * @since 0.2.0
 */
@FunctionalInterface
public interface GuiDragHandler {
    /** @param drag immutable event context */
    void onDrag(GuiDrag drag);
}
