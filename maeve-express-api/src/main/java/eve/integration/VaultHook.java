package eve.integration;

import org.bukkit.OfflinePlayer;

import java.util.Optional;

/** Optional bridge to a Vault-compatible economy provider. */
public interface VaultHook extends IntegrationHook {
    /** Returns the current Vault economy service, if a provider has registered one. */
    Optional<EconomyAccess> economy();

    /** Small provider-neutral economy contract for consumer plugins. */
    interface EconomyAccess {
        double balance(OfflinePlayer player);
        boolean deposit(OfflinePlayer player, double amount);
        boolean withdraw(OfflinePlayer player, double amount);
        String format(double amount);
        String currencyNamePlural();
    }
}
