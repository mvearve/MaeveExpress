package eve.Maeve.core;

/**
 * Logging facade shared by MaeveExpress and dependent plugins.
 *
 * <p>Use the methods with a throwable when reporting exceptions so their stack
 * traces remain available to server administrators. Do not log secrets.</p>
 *
 * @since 0.2.0
 */
public interface MaeveLogger {
    /** Writes an informational message. */
    void info(String message);
    /** Writes a warning message. */
    void warning(String message);
    /** Writes a warning message with its associated cause. */
    void warning(String message, Throwable cause);
    /** Writes a severe error message. */
    void error(String message);
    /** Writes a severe error message with its associated cause. */
    void error(String message, Throwable cause);
    /** Writes a fine-level diagnostic message. */
    void debug(String message);
}
