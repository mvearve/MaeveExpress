package eve.Maeve.database;

import java.util.List;

/** Ordered, versioned group of SQL statements applied as one transaction. */
public record DatabaseMigration(int version, String description, List<String> statements) {
    public DatabaseMigration {
        if (version < 1) throw new IllegalArgumentException("version must be at least 1");
        if (description == null) description = "";
        statements = List.copyOf(statements == null ? List.of() : statements);
        if (statements.stream().anyMatch(sql -> sql == null || sql.isBlank())) {
            throw new IllegalArgumentException("migration statements must not be blank");
        }
    }
}
