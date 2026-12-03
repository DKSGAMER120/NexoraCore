package net.nexora.core.command;

import net.nexora.core.NexoraCore;
import net.nexora.core.lifesteal.LifestealService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class HeartsCommand implements CommandExecutor {
    private final NexoraCore plugin; private final LifestealService service;
    public HeartsCommand(NexoraCore plugin, LifestealService service) { this.plugin = plugin; this.service = service; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) { sender.sendMessage(plugin.miniMessage().deserialize(plugin.message("messages.player-only"))); return true; }
        if (!player.hasPermission("nexora.hearts")) { player.sendMessage(plugin.miniMessage().deserialize(plugin.message("messages.no-permission"))); return true; }
        if (args.length == 0) {
            player.sendMessage(plugin.miniMessage().deserialize("<#67D5FF>You have <white>" + service.hearts(player) + "</white> hearts."));
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("withdraw")) {
            if (!plugin.getConfig().getBoolean("lifesteal.withdraw.enabled", true) || !player.hasPermission("nexora.hearts.withdraw")) {
                player.sendMessage(plugin.miniMessage().deserialize(plugin.message("messages.no-permission"))); return true;
            }
            int amount;
            try { amount = Integer.parseInt(args[1]); } catch (NumberFormatException ex) {
                player.sendMessage(plugin.miniMessage().deserialize(plugin.message("messages.invalid-number"))); return true;
            }
            int current = service.hearts(player);
            if (amount < 1) { player.sendMessage(plugin.miniMessage().deserialize(plugin.message("messages.invalid-number"))); return true; }
            if (current - amount < service.minimum()) { player.sendMessage(plugin.miniMessage().deserialize(plugin.message("lifesteal.messages.min"))); return true; }
            if (player.getInventory().firstEmpty() == -1) { player.sendMessage(plugin.miniMessage().deserialize("<red>Your inventory is full.")); return true; }
            service.apply(player, current - amount);
            player.getInventory().addItem(service.createHeartItem(amount));
            player.sendMessage(plugin.miniMessage().deserialize(plugin.message("lifesteal.messages.withdrawn").replace("{amount}", String.valueOf(amount))));
            return true;
        }
        player.sendMessage(plugin.miniMessage().deserialize(plugin.message("messages.usage").replace("{usage}", "/" + label + " [withdraw <amount>]")));
        return true;
    }
}
