package eve.Maeve.core;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Immutable semantic version with major, minor, patch, and optional prerelease. */
public record SemanticVersion(int major, int minor, int patch, String prerelease)
        implements Comparable<SemanticVersion> {
    private static final Pattern FORMAT = Pattern.compile(
            "^[vV]?(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(?:-([0-9A-Za-z.-]+))?(?:\\+[0-9A-Za-z.-]+)?$");

    public SemanticVersion {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new IllegalArgumentException("Version components must be non-negative");
        }
    }

    /** Parses a semantic version such as 1.2.3 or 1.2.3-beta.1. */
    public static SemanticVersion parse(String value) {
        Objects.requireNonNull(value, "value");
        Matcher matcher = FORMAT.matcher(value.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid semantic version: " + value);
        }
        return new SemanticVersion(
                Integer.parseInt(matcher.group(1)),
                Integer.parseInt(matcher.group(2)),
                Integer.parseInt(matcher.group(3)),
                matcher.group(4));
    }

    @Override
    public int compareTo(SemanticVersion other) {
        Objects.requireNonNull(other, "other");
        int compared = Integer.compare(major, other.major);
        if (compared == 0) compared = Integer.compare(minor, other.minor);
        if (compared == 0) compared = Integer.compare(patch, other.patch);
        if (compared != 0) return compared;
        if (prerelease == null) return other.prerelease == null ? 0 : 1;
        if (other.prerelease == null) return -1;
        String[] left = prerelease.split("\\.");
        String[] right = other.prerelease.split("\\.");
        for (int i = 0; i < Math.min(left.length, right.length); i++) {
            boolean leftNumeric = left[i].matches("\\d+");
            boolean rightNumeric = right[i].matches("\\d+");
            if (leftNumeric && rightNumeric) compared = new java.math.BigInteger(left[i]).compareTo(new java.math.BigInteger(right[i]));
            else if (leftNumeric != rightNumeric) compared = leftNumeric ? -1 : 1;
            else compared = left[i].compareTo(right[i]);
            if (compared != 0) return compared;
        }
        return Integer.compare(left.length, right.length);
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch + (prerelease == null ? "" : "-" + prerelease);
    }
}
