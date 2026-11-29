package eve.Maeve.core;

/**
 * Runtime availability state reported for a MaeveExpress module.
 *
 * @since 0.2.0
 */
public enum ModuleState {
    /** The module is currently available. */
    ENABLED,
    /** The module has been intentionally disabled. */
    DISABLED,
    /** The module failed to initialize or operate. */
    FAILED
}
