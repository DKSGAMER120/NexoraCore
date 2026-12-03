package net.nexora.core.lifesteal;

import net.nexora.core.NexoraCore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.EquipmentSlot;

public final class LifestealListener implements Listener {
    private final NexoraCore plugin;
    private final LifestealService service;
    public LifestealListener(NexoraCore plugin, LifestealService service) { this.plugin = plugin; this.service = service; }

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        if (plugin.getConfig().getBoolean("lifesteal.enabled", true)) service.load(event.getPlayer());
    }

    @EventHandler public void onDeath(PlayerDeathEvent event) {
        service.onDeath(event.getEntity());
        if (event.getEntity().getKiller() != null) service.onKill(event.getEntity().getKiller(), event.getEntity());
    }

    @EventHandler public void onUseHeart(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)) return;
        var item = event.getItem();
        if (!service.isHeartItem(item)) return;
        event.setCancelled(true);
        var player = event.getPlayer();
        if (service.hearts(player) >= service.maximum()) {
            player.sendMessage(plugin.miniMessage().deserialize(plugin.message("lifesteal.messages.max")));
            return;
        }
        service.apply(player, service.hearts(player) + 1);
        item.setAmount(item.getAmount() - 1);
        player.sendMessage(plugin.miniMessage().deserialize(plugin.message("lifesteal.messages.received")));
    }
}
