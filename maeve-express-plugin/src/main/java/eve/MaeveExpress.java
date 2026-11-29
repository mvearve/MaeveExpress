package eve;

import eve.Maeve.MaeveExpressAPI;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main Paper entry point for MaeveExpress.
 *
 * <p>The implementation is registered as the public {@link MaeveExpressAPI}
 * service so dependent plugins can resolve the stable API through Bukkit's
 * ServicesManager.</p>
 */
public final class MaeveExpress extends JavaPlugin {
    private MaeveExpressProvider provider;

    @Override
    public void onEnable() {
        provider = new MaeveExpressProvider(this);
        getServer().getServicesManager().register(
                MaeveExpressAPI.class, provider, this, ServicePriority.Normal);
        getLogger().info("MaeveExpress " + provider.version() + " enabled.");
    }

    @Override
    public void onDisable() {
        if (provider != null) {
            getServer().getServicesManager().unregister(MaeveExpressAPI.class, provider);
            provider.close();
            provider = null;
        }
        getLogger().info("MaeveExpress disabled.");
    }
}
