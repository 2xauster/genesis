package xyz.jauster.genesis.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import org.bukkit.plugin.Plugin;

public class StopCommand implements CommandExecutor {
    private final Plugin plugin;

    public StopCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String label, String[] args) {
        if (!commandSender.isOp()) {
            commandSender.sendMessage(ChatColor.RED + "§lThis is an admin only command");
            return true;
        }

        commandSender.getServer().getOnlinePlayers().forEach(player -> {
            player.sendTitle(ChatColor.RED + "Session is over" + ChatColor.BOLD, "Server will shutdown in 20 seconds");
            player.playSound(player.getLocation(), Sound.MUSIC_DISC_STRAD, 1f, 1f);
            player.sendMessage(ChatColor.GOLD + "Enjoy the music... 😌");
        });

        Bukkit.getScheduler().runTaskLater(
                plugin,
                () -> {
                    commandSender.getServer().getOnlinePlayers().forEach(player -> {
                        player.kickPlayer(ChatColor.GOLD + "Session is over, thanks for playing!" + ChatColor.BOLD);
                    });
                },
                400L // 20 seconds = 400 ticks (20 tps)
        );

        return true;
    }

}
