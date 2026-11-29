package eve.Maeve.config;

import java.util.Objects;

/** One validation rule for a configuration path. */
public record ConfigRule(String path, Class<?> valueType, boolean required,
                         Object defaultValue, Double minimum, Double maximum) {
    public ConfigRule {
        if (path == null || path.isBlank()) throw new IllegalArgumentException("path must not be blank");
        Objects.requireNonNull(valueType, "valueType");
        if (minimum != null && maximum != null && minimum > maximum) {
            throw new IllegalArgumentException("minimum must not exceed maximum");
        }
        if (defaultValue != null && !valueType.isInstance(defaultValue)
                && !(Number.class.isAssignableFrom(valueType) && defaultValue instanceof Number)) {
            throw new IllegalArgumentException("defaultValue does not match valueType");
        }
    }

    /** Creates a required value rule without a default or numeric bounds. */
    public static ConfigRule required(String path, Class<?> valueType) {
        return new ConfigRule(path, valueType, true, null, null, null);
    }

    /** Creates an optional value rule that supplies a default when missing. */
    public static ConfigRule withDefault(String path, Class<?> valueType, Object defaultValue) {
        return new ConfigRule(path, valueType, false, defaultValue, null, null);
    }

    /** Creates a numeric rule with inclusive minimum and maximum bounds. */
    public static ConfigRule numeric(String path, boolean required, Number defaultValue,
                                     double minimum, double maximum) {
        return new ConfigRule(path, Number.class, required, defaultValue, minimum, maximum);
    }
}
