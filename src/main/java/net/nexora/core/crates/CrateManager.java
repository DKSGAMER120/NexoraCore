package net.nexora.core.crates;

import net.nexora.core.NexoraCore;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;

public final class CrateManager implements Listener {
 private final NexoraCore plugin; private final NamespacedKey keyId; private final Component menuTitle=Component.text("§0NEXORA • Crates"); private final Map<Integer,String> slots=new HashMap<>();
 public CrateManager(NexoraCore plugin){this.plugin=plugin;keyId=new NamespacedKey(plugin,"crate_key");}
 public ItemStack createKey(String crate,int amount){ItemStack item=new ItemStack(Material.TRIPWIRE_HOOK,Math.max(1,Math.min(64,amount)));ItemMeta meta=item.getItemMeta();meta.displayName(Component.text("§b"+crate+" Key"));meta.lore(List.of(Component.text("§7NEXORA crate access token")));meta.getPersistentDataContainer().set(keyId,PersistentDataType.STRING,crate.toLowerCase(Locale.ROOT));item.setItemMeta(meta);return item;}
 public void openMenu(Player player){Inventory inv=Bukkit.createInventory(null,27,menuTitle);slots.clear();String[] names={"common","rare","epic","legendary","void","nexora"};Material[] icons={Material.CHEST,Material.ENDER_CHEST,Material.DIAMOND_BLOCK,Material.GOLD_BLOCK,Material.CRYING_OBSIDIAN,Material.NETHER_STAR};for(int i=0;i<names.length;i++){String id=names[i];ItemStack item=new ItemStack(icons[i]);ItemMeta meta=item.getItemMeta();meta.displayName(Component.text("§b§l"+id.toUpperCase(Locale.ROOT)+" CRATE"));meta.lore(List.of(Component.text("§7Click to open with its key")));item.setItemMeta(meta);int slot=10+i*1;if(slot>16)slot=16;inv.setItem(slot,item);slots.put(slot,id);}player.openInventory(inv);}
 @EventHandler public void click(InventoryClickEvent event){if(!event.getView().title().equals(menuTitle))return;event.setCancelled(true);if(!(event.getWhoClicked() instanceof Player player)||event.getClickedInventory()!=event.getView().getTopInventory())return;String crate=slots.get(event.getSlot());if(crate==null)return;int keySlot=-1;for(int i=0;i<player.getInventory().getSize();i++){ItemStack stack=player.getInventory().getItem(i);if(stack==null||!stack.hasItemMeta())continue;String id=stack.getItemMeta().getPersistentDataContainer().get(keyId,PersistentDataType.STRING);if(crate.equals(id)){keySlot=i;break;}}if(keySlot<0){player.sendMessage(plugin.miniMessage().deserialize("<red>You need a "+crate+" crate key."));return;}ItemStack key=player.getInventory().getItem(keySlot);if(key.getAmount()>1)key.setAmount(key.getAmount()-1);else player.getInventory().setItem(keySlot,null);List<String> rewards=plugin.getConfig().getStringList("crates."+crate+".rewards");if(rewards.isEmpty()){player.sendMessage(plugin.miniMessage().deserialize("<red>This crate has no configured rewards."));return;}String reward=rewards.get(new Random().nextInt(rewards.size()));String[] parts=reward.split(":");Material material=Material.matchMaterial(parts[0]);int amount=1;try{if(parts.length>1)amount=Integer.parseInt(parts[1]);}catch(NumberFormatException ignored){}if(material==null||amount<1||amount>material.getMaxStackSize()){player.sendMessage(plugin.miniMessage().deserialize("<red>Invalid reward configuration for "+crate+"."));return;}Map<Integer,ItemStack> overflow=player.getInventory().addItem(new ItemStack(material,amount));for(ItemStack extra:overflow.values())player.getWorld().dropItemNaturally(player.getLocation(),extra);player.sendMessage(plugin.miniMessage().deserialize("<#67D5FF>Opened <white>"+crate.toUpperCase(Locale.ROOT)+" crate</white> and received <white>"+amount+"x "+material.name()+"</white>."));}
}
