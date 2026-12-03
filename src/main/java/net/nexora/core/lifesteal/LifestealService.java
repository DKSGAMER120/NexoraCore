package net.nexora.core.lifesteal;

import net.nexora.core.NexoraCore;
import net.nexora.core.data.PlayerDataStore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.sql.SQLException;
import java.util.UUID;
import java.util.logging.Level;

public final class LifestealService {
    private final NexoraCore plugin;
    private final PlayerDataStore store;
    private final NamespacedKey heartItemKey;

    public LifestealService(NexoraCore plugin, PlayerDataStore store) {
        this.plugin = plugin; this.store = store;
        this.heartItemKey = new NamespacedKey(plugin, "heart_item");
    }

    public int minimum() { return plugin.getConfig().getInt("lifesteal.minimum-hearts", 1); }
    public int maximum() { return plugin.getConfig().getInt("lifesteal.maximum-hearts", 20); }
    public int starting() { return plugin.getConfig().getInt("lifesteal.starting-hearts", 10); }

    public int hearts(Player player) {
        try {
            store.ensurePlayer(player.getUniqueId(), starting());
            return store.getHearts(player.getUniqueId(), starting());
        } catch (SQLException ex) {
            plugin.getLogger().log(Level.SEVERE, "Could not read hearts for " + player.getName(), ex);
            return starting();
        }
    }

    public void apply(Player player, int amount) {
        int bounded = Math.max(minimum(), Math.min(maximum(), amount));
        try { store.setHearts(player.getUniqueId(), bounded); }
        catch (SQLException ex) { plugin.getLogger().log(Level.SEVERE, "Could not save hearts for " + player.getName(), ex); }
        var attribute = player.getAttribute(Attribute.MAX_HEALTH);
        if (attribute != null) {
            attribute.setBaseValue(bounded * 2.0);
            if (player.getHealth() > attribute.getValue()) player.setHealth(attribute.getValue());
        }
    }

    public void load(Player player) { apply(player, hearts(player)); }

    public void onKill(Player killer, Player victim) {
        if (!plugin.getConfig().getBoolean("lifesteal.enabled", true)) return;
        int delta = Math.max(0, plugin.getConfig().getInt("lifesteal.hearts-per-kill", 1));
        if (delta == 0) return;
        int old = hearts(killer);
        apply(killer, old + delta);
        send(killer, "lifesteal.messages.gained", "{amount}", String.valueOf(Math.min(delta, maximum() - old)), "{player}", victim.getName());
        try { store.addKill(killer.getUniqueId()); store.addDeath(victim.getUniqueId()); }
        catch (SQLException ex) { plugin.getLogger().log(Level.WARNING, "Could not update combat statistics.", ex); }
    }

    public void onDeath(Player victim) {
        if (!plugin.getConfig().getBoolean("lifesteal.enabled", true)) return;
        int loss = Math.max(0, plugin.getConfig().getInt("lifesteal.hearts-lost-on-death", 1));
        int current = hearts(victim);
        apply(victim, current - loss);
        send(victim, "lifesteal.messages.lost", "{amount}", String.valueOf(Math.min(loss, current - minimum())));
        if (victim.getKiller() == null) try { store.addDeath(victim.getUniqueId()); }
        catch (SQLException ex) { plugin.getLogger().log(Level.WARNING, "Could not update death statistic.", ex); }
    }

    public ItemStack createHeartItem(int amount) {
        ItemStack item = new ItemStack(org.bukkit.Material.NETHER_STAR, amount);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(MiniMessage.miniMessage().deserialize(plugin.message("lifesteal.withdraw.item-name")));
        meta.lore(java.util.List.of(Component.text("NEXORA CORE • Right-click to consume")));
        meta.getPersistentDataContainer().set(heartItemKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    public boolean isHeartItem(ItemStack item) {
        return item != null && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(heartItemKey, PersistentDataType.BYTE);
    }

    private void send(Player player, String path, String... replacements) {
        String message = plugin.message(path);
        for (int i = 0; i + 1 < replacements.length; i += 2) message = message.replace(replacements[i], replacements[i + 1]);
        player.sendMessage(plugin.miniMessage().deserialize(message));
    }
}
