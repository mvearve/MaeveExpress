package eve.Maeve.core;

import java.util.Collection;
import java.util.Optional;

/** Registers, resolves, and controls consumer-defined MaeveExpress modules. */
public interface ModuleManager {
    /** Registers a module without enabling it. Duplicate IDs are rejected. */
    void register(MaeveModule module);

    /** Unregisters a module. Returns false if it is enabled or has enabled dependents. */
    boolean unregister(String id);

    /** Enables a module and recursively enables its dependencies first. */
    boolean enable(String id);

    /** Disables a module. Returns false while an enabled dependent requires it. */
    boolean disable(String id);

    /** Returns true when the module is currently enabled. */
    boolean isEnabled(String id);

    /** Resolves a snapshot of one module's metadata. */
    Optional<ModuleInfo> module(String id);

    /** Returns an immutable snapshot of all registered module metadata. */
    Collection<ModuleInfo> modules();

    /** Enables all registered modules in dependency order. */
    void enableAll();

    /** Disables enabled modules in reverse dependency order. */
    void disableAll();
}
