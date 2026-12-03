package net.nexora.core.command;
import net.nexora.core.auction.AuctionManager;import org.bukkit.command.*;import org.bukkit.entity.Player;
public final class AuctionCommand implements CommandExecutor {
 private final AuctionManager auctions;public AuctionCommand(AuctionManager a){auctions=a;}
 @Override public boolean onCommand(CommandSender s,Command c,String l,String[] a){if(!(s instanceof Player p)){s.sendMessage("Players only.");return true;}if(a.length==2&&a[0].equalsIgnoreCase("sell")){long price;try{price=Long.parseLong(a[1]);}catch(NumberFormatException ex){price=-1;}if(price<1||price>1_000_000_000_000L){p.sendMessage("Usage: /ah sell <price>");return true;}auctions.sell(p,price);return true;}if(a.length==0){auctions.open(p);return true;}p.sendMessage("Usage: /ah or /ah sell <price>");return true;}
}