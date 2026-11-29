package eve.Maeve.core;

/**
 * Immutable public description of a MaeveExpress module.
 *
 * <p>The constructor rejects a null or blank ID and a null state. A null
 * description is normalized to an empty string.</p>
 *
 * @param id stable module identifier
 * @param description human-readable module description
 * @param state current module availability state
 * @since 0.2.0
 */
public record ModuleInfo(String id, String description, ModuleState state) {
    public ModuleInfo {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        if (description == null) description = "";
        if (state == null) throw new IllegalArgumentException("state must not be null");
    }
}
