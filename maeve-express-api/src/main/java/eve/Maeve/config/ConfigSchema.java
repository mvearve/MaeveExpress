package eve.Maeve.config;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Immutable set of configuration validation rules. */
public final class ConfigSchema {
    private final Map<String, ConfigRule> rules;

    public ConfigSchema(Collection<ConfigRule> rules) {
        Map<String, ConfigRule> collected = new LinkedHashMap<>();
        if (rules != null) {
            for (ConfigRule rule : rules) {
                if (rule == null) throw new IllegalArgumentException("rules must not contain null");
                if (collected.putIfAbsent(rule.path(), rule) != null) {
                    throw new IllegalArgumentException("Duplicate configuration rule: " + rule.path());
                }
            }
        }
        this.rules = Map.copyOf(collected);
    }

    /** Returns an empty schema. */
    public static ConfigSchema empty() { return new ConfigSchema(List.of()); }

    /** Returns the immutable rules keyed by path. */
    public Map<String, ConfigRule> rules() { return rules; }
}
