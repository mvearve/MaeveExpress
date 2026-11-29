package eve.Maeve.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Bounded JDBC pool with synchronous leases and asynchronous query helpers. */
public interface DatabaseConnection extends AutoCloseable {
    /** Acquires a pooled connection lease. Never call this on the Paper main thread. */
    Connection getConnection() throws SQLException;
    /** Executes a parameterized update asynchronously. */
    CompletableFuture<Integer> update(String sql, Object... parameters);
    /** Executes a parameterized query asynchronously and returns immutable row maps. */
    CompletableFuture<List<Map<String, Object>>> query(String sql, Object... parameters);
    /** Runs work in a transaction and rolls back when it fails. */
    <T> CompletableFuture<T> transaction(SqlWork<T> work);
    /** Applies ordered migrations using a validated history-table identifier. */
    CompletableFuture<Integer> migrate(String historyTable, Collection<DatabaseMigration> migrations);
    /** Reports whether the pool has been closed. */
    boolean isClosed();
    /** Rejects new work, closes idle connections, and closes active leases on return. */
    @Override void close();
}
