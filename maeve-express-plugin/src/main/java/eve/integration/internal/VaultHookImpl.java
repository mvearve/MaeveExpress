package eve.integration.internal;

import eve.integration.VaultHook;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.Optional;

public final class VaultHookImpl implements VaultHook {
    private volatile boolean enabled;

    @Override public String pluginName() { return "Vault"; }

    @Override public boolean enable(Plugin dependency) {
        enabled = dependency != null && dependency.isEnabled()
                && dependency.getName().equalsIgnoreCase(pluginName());
        return enabled;
    }

    @Override public void disable() { enabled = false; }
    @Override public boolean isEnabled() { return enabled; }

    @Override
    public Optional<EconomyAccess> economy() {
        if (!enabled || currentEconomy() == null) return Optional.empty();
        return Optional.of(new EconomyAccess() {
            @Override public double balance(OfflinePlayer player) {
                Economy economy = requireEconomy();
                return economy.getBalance(player);
            }
            @Override public boolean deposit(OfflinePlayer player, double amount) {
                if (!valid(player, amount)) return false;
                return requireEconomy().depositPlayer(player, amount).transactionSuccess();
            }
            @Override public boolean withdraw(OfflinePlayer player, double amount) {
                if (!valid(player, amount)) return false;
                return requireEconomy().withdrawPlayer(player, amount).transactionSuccess();
            }
            @Override public String format(double amount) {
                return requireEconomy().format(amount);
            }
            @Override public String currencyNamePlural() {
                return requireEconomy().currencyNamePlural();
            }
        });
    }

    private static boolean valid(OfflinePlayer player, double amount) {
        return player != null && Double.isFinite(amount) && amount >= 0.0;
    }

    private static Economy currentEconomy() {
        RegisteredServiceProvider<Economy> registration =
                Bukkit.getServicesManager().getRegistration(Economy.class);
        return registration == null ? null : registration.getProvider();
    }

    private static Economy requireEconomy() {
        Economy economy = currentEconomy();
        if (economy == null) throw new IllegalStateException("No Vault economy provider is registered");
        return economy;
    }
}
