package xyz.jauster.genesis.commands;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import xyz.jauster.genesis.exceptions.IllegalDataException;
import xyz.jauster.genesis.exceptions.NotFoundException;
import xyz.jauster.genesis.managers.GroupDataManager;

public class GroupCommand implements CommandExecutor {
    private final GroupDataManager groupDataManager;
    private final Plugin plugin;

    public GroupCommand(Plugin plugin, GroupDataManager groupDataManager) {
        this.groupDataManager = groupDataManager;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String label, String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("This command is limited to players only.");
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(ChatColor.BOLD + "Correct usage: /group <create | join | leave> <groupName>");
            return true;
        }

        String sub = args[0].toLowerCase();
        String group = args[1];

        try {
            switch (sub) {
                case "create" -> {
                    groupDataManager.createGroup(player, group);

                    plugin.getServer().broadcastMessage(player.getDisplayName() + "§r §lcreated a new group §6[§b[" + group + "]! &§");
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);


                    return false;
                }
                case "join" -> {
                    groupDataManager.addToGroup(player, group);

                    plugin.getServer().broadcastMessage(player.getDisplayName() + "§r §ljoined the group §6[§b[" + group + "]! §r");
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);


                    return false;
                }
                case "leave" -> {
                    groupDataManager.removeFromGroup(player);
                    commandSender.sendMessage("§c§lYou left the group...");

                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 0.6f);
                    return false;
                }
            }
        } catch (IllegalDataException e) {
            commandSender.sendMessage("§c§l[Error : Illegal Data] §r §l§n" + e.getMessage());
            return true;
        } catch (NotFoundException e) {
            commandSender.sendMessage("§c§l[Error : Not Found]§r §l§n" + e.getMessage());
            return true;
        } catch (Exception e) {
            commandSender.sendMessage("§c§l[Error : Internal] §r §l§nSomething unexpected happened, please contact the developer");
            return true;
        }
        return false;
    }
}
