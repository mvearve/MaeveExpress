package eve.Maeve.database;

import java.sql.Connection;

/**
 * A unit of JDBC work executed with a leased connection.
 *
 * <p>The connection is managed by MaeveExpress and is closed/returned after
 * the callback finishes. Do not retain it for use after the callback.</p>
 *
 * @param <T> callback result type
 * @since 0.2.0
 */
@FunctionalInterface
public interface SqlWork<T> {
    /**
     * Performs work using the supplied transaction connection.
     *
     * @param connection active leased connection
     * @return callback result
     * @throws Exception any failure; transaction work is rolled back when this throws
     */
    T execute(Connection connection) throws Exception;
}
