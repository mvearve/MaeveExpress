# Database

The Database module provides a unified database access layer for MaeveExpress and plugins that depend on it. It is designed to support local and remote database engines through a consistent API.

## Features

### 1. SQLite, MySQL, and MariaDB Support
Provides database connectivity for supported database engines.

**Features:**
- SQLite support
- MySQL support
- MariaDB support
- Database-specific connection configuration
- Consistent access patterns across supported engines

**Purpose:**
Allows developers to select a database engine that fits their plugin deployment and data requirements.

### 2. Connection Pooling
Provides managed database connection pools.

**Features:**
- Connection pool creation and lifecycle management
- Configurable pool limits
- Connection acquisition and release
- Connection health and timeout handling

**Purpose:**
Reuses database connections efficiently and avoids creating a new connection for every operation.

### 3. Query Executor
Provides a centralized mechanism for executing database queries.

**Features:**
- Execute parameterized queries
- Retrieve query results
- Execute update and insert operations
- Handle query errors
- Consistent query execution interfaces

**Purpose:**
Simplifies database operations and promotes safe, reusable query handling.

### 4. Transaction Management
Provides mechanisms for grouping database operations into transactions.

**Features:**
- Begin transactions
- Commit transactions
- Roll back transactions
- Handle transaction failures

**Purpose:**
Helps maintain data consistency when multiple database operations must succeed or fail together.

### 5. Data Serialization
Provides mechanisms for converting supported data types into database-compatible representations and restoring them.

**Features:**
- Serialize supported data types
- Deserialize stored values
- Consistent data representation
- Extensible serialization handlers

**Purpose:**
Makes it easier for plugins to store and retrieve structured data.

### 6. Asynchronous Operations
Provides asynchronous execution for database tasks.

**Features:**
- Execute database operations asynchronously
- Return results through supported asynchronous APIs
- Handle asynchronous failures
- Keep blocking database work off the server's main thread

**Purpose:**
Helps prevent database operations from blocking the server's main thread.

### 7. Database Encryption
Provides protection for sensitive database-related data where encryption is applicable.

**Features:**
- Encryption support for selected sensitive data
- Secure handling of encryption keys
- Configurable encryption strategies
- Clear separation between encrypted and ordinary data

**Purpose:**
Reduces exposure of sensitive information stored by plugins.

## Integration

The Database module is designed for use by other MaeveExpress modules and dependent plugins. It can use Configuration for connection settings and Logger System for diagnostics.

## Notes

- Database credentials must not be logged or exposed in error messages.
- Queries must use parameter binding rather than unsafe string concatenation.
- Database operations should not block Paper's main server thread.
- Encryption key storage and rotation requirements must be defined before implementation.
- Connection pooling behavior may differ between database drivers.
- Database drivers and pooling libraries should be managed as explicit dependencies.

## Version 0.2.0 implementation status

**Implemented:** Bounded JDBC connection leases, asynchronous parameterized update/query methods, transaction callbacks with commit/rollback, ordered versioned SQL migrations recorded in a history table, and pool lifecycle management. Database configuration string output redacts the password.

**Still outside this release:** Driver bundling, encrypted credential storage/key rotation, cross-database dialect abstraction, and migration discovery from classpath resources. Driver and SQL dialect compatibility remain the consumer's responsibility.
