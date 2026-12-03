package net.nexora.core.command;

import net.nexora.core.NexoraCore;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public final class NexoraCommand implements CommandExecutor {
    private final NexoraCore plugin;
    public NexoraCommand(NexoraCore plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("version")) {
            sender.sendMessage(plugin.miniMessage().deserialize("<#67D5FF><bold>NEXORA CORE</bold> <gray>v" + plugin.getPluginMeta().getVersion()));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("nexora.admin")) { sender.sendMessage(plugin.miniMessage().deserialize(plugin.message("messages.no-permission"))); return true; }
            plugin.reloadConfig();
            sender.sendMessage(plugin.miniMessage().deserialize(plugin.message("messages.reload")));
            return true;
        }
        sender.sendMessage(plugin.miniMessage().deserialize("<#67D5FF><bold>NEXORA CORE</bold> <gray>Commands: <white>/nexora version</white>, <white>/nexora reload</white>"));
        return true;
    }
}
