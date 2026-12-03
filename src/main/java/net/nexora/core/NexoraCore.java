package net.nexora.core;

import net.nexora.core.command.HeartsCommand;
import net.nexora.core.command.NexoraCommand;
import net.nexora.core.data.PlayerDataStore;
import net.nexora.core.lifesteal.LifestealListener;
import net.nexora.core.lifesteal.LifestealService;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;
import java.util.Objects;
import java.util.logging.Level;

public final class NexoraCore extends JavaPlugin {
    private PlayerDataStore dataStore;
    private LifestealService lifesteal;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    @Override public void onEnable() {
        saveDefaultConfig();
        try {
            dataStore = new PlayerDataStore(this);
            dataStore.open();
        } catch (SQLException ex) {
            getLogger().log(Level.SEVERE, "Could not initialize player storage; disabling plugin.", ex);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        lifesteal = new LifestealService(this, dataStore);
        getServer().getPluginManager().registerEvents(new LifestealListener(this, lifesteal), this);
        Objects.requireNonNull(getCommand("nexora")).setExecutor(new NexoraCommand(this));
        Objects.requireNonNull(getCommand("hearts")).setExecutor(new HeartsCommand(this, lifesteal));
        getLogger().info("NEXORA CORE enabled. NEXORA VOID systems initialized.");
    }

    @Override public void onDisable() {
        if (dataStore != null) dataStore.close();
        getLogger().info("NEXORA CORE disabled.");
    }

    public MiniMessage miniMessage() { return miniMessage; }
    public PlayerDataStore dataStore() { return dataStore; }
    public LifestealService lifesteal() { return lifesteal; }
    public String message(String path) { return getConfig().getString(path, "<red>Missing message: " + path); }
}
