package net.nexora.core.bounty;
import net.nexora.core.NexoraCore;import org.bukkit.Bukkit;import org.bukkit.entity.Player;import org.bukkit.event.*;import org.bukkit.event.entity.PlayerDeathEvent;import java.sql.SQLException;
public final class BountyManager implements Listener {
 private final NexoraCore plugin;public BountyManager(NexoraCore p){plugin=p;}
 public void onKill(Player killer,Player victim){try{long reward=plugin.dataStore().claimBounty(victim.getUniqueId(),killer.getUniqueId());if(reward>0){killer.sendMessage(plugin.miniMessage().deserialize("<#67D5FF>BOUNTY CLAIMED: <white>"+reward+" coins</white> for eliminating "+victim.getName()));victim.sendMessage(plugin.miniMessage().deserialize("<#8B5CF6>Your bounty was claimed by <white>"+killer.getName()+"</white>."));}}catch(SQLException e){plugin.getLogger().severe("Bounty claim failed: "+e.getMessage());}}
 @EventHandler public void death(PlayerDeathEvent e){Player killer=e.getEntity().getKiller();if(killer!=null)onKill(killer,e.getEntity());}
}