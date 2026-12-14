package com.realjr.simpleunban;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class SimpleUnban extends JavaPlugin {
    @Override
    public void onEnable() {
        getLogger().info("SimpleUnban enabled. Use /unban <player>.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("unban")) return false;

        if (args.length != 1) {
            sender.sendMessage("§cUsage: /unban <player>");
            return true;
        }

        String playerName = args[0];
        boolean removed = Bukkit.getBanList(BanList.Type.NAME).pardon(playerName);

        if (removed) {
            sender.sendMessage("§aSuccessfully unbanned " + playerName + ".");
            getLogger().info(sender.getName() + " unbanned " + playerName + ".");
        } else {
            sender.sendMessage("§e" + playerName + " is not on the player-name ban list.");
        }
        return true;
    }
}
