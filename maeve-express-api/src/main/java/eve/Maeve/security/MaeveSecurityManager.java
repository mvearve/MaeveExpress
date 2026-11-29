package eve.Maeve.security;

import org.bukkit.command.CommandSender;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

/** Server-side permission, validation, masking, integrity, and rate-limit helpers. */
public interface MaeveSecurityManager {
    /** Performs a server-side permission check. Invalid arguments return false. */
    boolean hasPermission(CommandSender sender, String permission);
    /** Checks only non-null input and inclusive character-length bounds. */
    boolean isValidText(String value, int minLength, int maxLength);
    /** Checks Java UUID syntax. */
    boolean isValidUuid(String value);
    /** Checks a conservative identifier syntax suitable for keys and labels. */
    boolean isSafeIdentifier(String value);
    /** Removes control characters and common formatting sequences, then caps the output length. */
    String sanitizePlainText(String value, int maxLength);
    /** Masks all characters except the final four. */
    String mask(String sensitiveValue);
    /** Creates an independent in-memory fixed-window limiter. */
    RateLimiter createRateLimiter(int maxActions, Duration window);
    /** Compares a file SHA-256 digest with a 64-digit hexadecimal digest. */
    boolean sha256Matches(Path file, String expectedHex) throws IOException;
}
