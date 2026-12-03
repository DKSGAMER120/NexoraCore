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
import java.util.logging.Level;

public final class LifestealService {
 private final NexoraCore plugin; private final PlayerDataStore store; private final NamespacedKey heartKey, amountKey;
 public LifestealService(NexoraCore plugin, PlayerDataStore store) { this.plugin=plugin; this.store=store; heartKey=new NamespacedKey(plugin,"heart_item"); amountKey=new NamespacedKey(plugin,"heart_amount"); }
 public int minimum(){return Math.max(1,plugin.getConfig().getInt("lifesteal.minimum-hearts",1));}
 public int maximum(){return Math.max(minimum(),plugin.getConfig().getInt("lifesteal.maximum-hearts",20));}
 public int starting(){return Math.max(minimum(),Math.min(maximum(),plugin.getConfig().getInt("lifesteal.starting-hearts",10)));}
 public int hearts(Player p){try{store.ensurePlayer(p.getUniqueId(),starting());return store.getHearts(p.getUniqueId(),starting());}catch(SQLException e){plugin.getLogger().log(Level.SEVERE,"Heart read failed",e);return starting();}}
 public void apply(Player p,int amount){int n=Math.max(minimum(),Math.min(maximum(),amount));try{store.setHearts(p.getUniqueId(),n);}catch(SQLException e){plugin.getLogger().log(Level.SEVERE,"Heart save failed",e);}var a=p.getAttribute(Attribute.GENERIC_MAX_HEALTH);if(a!=null){a.setBaseValue(n*2.0);if(p.getHealth()>a.getValue())p.setHealth(a.getValue());}}
 public void load(Player p){apply(p,hearts(p));}
 public void onKill(Player killer,Player victim){if(!plugin.getConfig().getBoolean("lifesteal.enabled",true))return;int d=Math.max(0,plugin.getConfig().getInt("lifesteal.hearts-per-kill",1));if(d==0)return;int old=hearts(killer);apply(killer,old+d);send(killer,"lifesteal.messages.gained","{amount}",String.valueOf(Math.max(0,Math.min(d,maximum()-old))),"{player}",victim.getName());try{store.addKill(killer.getUniqueId());}catch(SQLException e){plugin.getLogger().log(Level.WARNING,"Kill stat update failed",e);}}
 public void onDeath(Player p){if(!plugin.getConfig().getBoolean("lifesteal.enabled",true))return;int loss=Math.max(0,plugin.getConfig().getInt("lifesteal.hearts-lost-on-death",1));int old=hearts(p);apply(p,old-loss);send(p,"lifesteal.messages.lost","{amount}",String.valueOf(Math.max(0,Math.min(loss,old-minimum()))));try{store.addDeath(p.getUniqueId());}catch(SQLException e){plugin.getLogger().log(Level.WARNING,"Death stat update failed",e);}}
 public ItemStack createHeartItem(int amount){ItemStack item=new ItemStack(org.bukkit.Material.NETHER_STAR);ItemMeta meta=item.getItemMeta();meta.displayName(MiniMessage.miniMessage().deserialize(plugin.message("lifesteal.withdraw.item-name")));meta.lore(java.util.List.of(Component.text("NEXORA CORE • Right-click to consume")));meta.getPersistentDataContainer().set(heartKey,PersistentDataType.BYTE,(byte)1);meta.getPersistentDataContainer().set(amountKey,PersistentDataType.INTEGER,amount);item.setItemMeta(meta);return item;}
 public boolean isHeartItem(ItemStack i){return i!=null&&i.hasItemMeta()&&i.getItemMeta().getPersistentDataContainer().has(heartKey,PersistentDataType.BYTE);}
 public int heartItemAmount(ItemStack i){return isHeartItem(i)?i.getItemMeta().getPersistentDataContainer().getOrDefault(amountKey,PersistentDataType.INTEGER,1):0;}
 private void send(Player p,String path,String... pairs){String s=plugin.message(path);for(int i=0;i+1<pairs.length;i+=2)s=s.replace(pairs[i],pairs[i+1]);p.sendMessage(plugin.miniMessage().deserialize(s));}
}