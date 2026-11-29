package eve.Maeve.database;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

/**
 * Immutable settings for a bounded JDBC connection pool.
 *
 * <p>The constructor rejects a blank JDBC URL, pool/worker counts below one,
 * and non-positive connection timeouts. A null timeout defaults to ten
 * seconds. JDBC drivers are not bundled with MaeveExpress and must be
 * available on the server runtime classpath.</p>
 *
 * @param jdbcUrl JDBC URL used by {@link java.sql.DriverManager}
 * @param username optional database username
 * @param password optional database password
 * @param maxPoolSize maximum number of concurrent connection leases
 * @param connectionTimeout maximum time to wait for a pool permit
 * @param workerThreads number of asynchronous database worker threads
 * @since 0.2.0
 */
public record DatabaseConfig(String jdbcUrl, String username, String password,
        int maxPoolSize, Duration connectionTimeout, int workerThreads) {
    public DatabaseConfig {
        if (jdbcUrl == null || jdbcUrl.isBlank()) throw new IllegalArgumentException("jdbcUrl must not be blank");
        if (maxPoolSize < 1) throw new IllegalArgumentException("maxPoolSize must be at least 1");
        if (workerThreads < 1) throw new IllegalArgumentException("workerThreads must be at least 1");
        connectionTimeout = Objects.requireNonNullElse(connectionTimeout, Duration.ofSeconds(10));
        if (connectionTimeout.isNegative() || connectionTimeout.isZero()) throw new IllegalArgumentException("connectionTimeout must be positive");
    }

    /**
     * Creates a basic SQLite configuration.
     *
     * @param file database file path
     * @return configuration with a four-connection pool and two worker threads
     */
    public static DatabaseConfig sqlite(Path file) {
        Objects.requireNonNull(file, "file");
        return new DatabaseConfig("jdbc:sqlite:" + file.toAbsolutePath(), null, null, 4, Duration.ofSeconds(10), 2);
    }

    /** Redacts the password when this value is written to logs. */
    @Override
    public String toString() {
        return "DatabaseConfig[jdbcUrl=" + jdbcUrl + ", username=" + username
                + ", password=" + (password == null ? "null" : "<redacted>")
                + ", maxPoolSize=" + maxPoolSize + ", connectionTimeout=" + connectionTimeout
                + ", workerThreads=" + workerThreads + "]";
    }
}
