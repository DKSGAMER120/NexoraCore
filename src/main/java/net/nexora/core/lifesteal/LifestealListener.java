package net.nexora.core.lifesteal;
import net.nexora.core.NexoraCore;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;

public final class LifestealListener implements Listener {
 private final NexoraCore plugin; private final LifestealService service;
 public LifestealListener(NexoraCore p,LifestealService s){plugin=p;service=s;}
 @EventHandler public void join(PlayerJoinEvent e){if(plugin.getConfig().getBoolean("lifesteal.enabled",true))service.load(e.getPlayer());}
 @EventHandler public void death(PlayerDeathEvent e){service.onDeath(e.getEntity());if(e.getEntity().getKiller()!=null)service.onKill(e.getEntity().getKiller(),e.getEntity());}
 @EventHandler public void useHeart(PlayerInteractEvent e){if(e.getHand()!=EquipmentSlot.HAND||(e.getAction()!=Action.RIGHT_CLICK_AIR&&e.getAction()!=Action.RIGHT_CLICK_BLOCK))return;var item=e.getItem();if(!service.isHeartItem(item))return;e.setCancelled(true);var p=e.getPlayer();int gain=service.heartItemAmount(item);if(service.hearts(p)+gain>service.maximum()){p.sendMessage(plugin.miniMessage().deserialize(plugin.message("lifesteal.messages.max")));return;}service.apply(p,service.hearts(p)+gain);item.setAmount(item.getAmount()-1);p.sendMessage(plugin.miniMessage().deserialize(plugin.message("lifesteal.messages.received").replace("{amount}",String.valueOf(gain))));}
}