package eve.Maeve.core;

import eve.Maeve.MaeveExpressAPI;
import java.util.Collection;
import java.util.List;

/** A consumer-defined module managed by MaeveExpress. */
public interface MaeveModule {
    /** Stable identifier containing lowercase letters, digits, dots, underscores, or hyphens. */
    String id();

    /** Human-readable description shown in module metadata. */
    default String description() { return ""; }

    /** IDs of modules that must be enabled before this module. */
    default Collection<String> dependencies() { return List.of(); }

    /** Initializes this module. Throwing marks it as failed. */
    void enable(MaeveExpressAPI api) throws Exception;

    /** Releases resources owned by this module. */
    void disable();
}
