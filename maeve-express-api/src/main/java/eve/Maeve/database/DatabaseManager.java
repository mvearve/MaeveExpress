package eve.Maeve.database;

import java.sql.SQLException;

/**
 * Creates and tracks JDBC connection pools owned by MaeveExpress.
 *
 * @since 0.2.0
 */
public interface DatabaseManager extends AutoCloseable {
    /**
     * Opens a pool using the supplied settings. Actual JDBC connections are
     * created lazily when first acquired.
     *
     * @param config pool settings
     * @return managed pool
     * @throws SQLException if the manager cannot create the pool
     */
    DatabaseConnection open(DatabaseConfig config) throws SQLException;

    /** Closes all pools currently tracked by this manager. */
    @Override
    void close();
}
