package xyz.jauster.genesis.managers;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import xyz.jauster.genesis.exceptions.IllegalDataException;
import xyz.jauster.genesis.exceptions.NotFoundException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class GroupDataManager {
    private final Plugin plugin;
    private final FileConfiguration data;
    private final File dataFile;

    public GroupDataManager(Plugin plugin) {
        this.plugin = plugin;
        dataFile = new File(plugin.getDataFolder(), "groupdata.yml");

        if (!dataFile.exists()) {
            plugin.saveResource("groupdata.yml", false);
        }

        data = YamlConfiguration.loadConfiguration(dataFile);
    }

    private String getPlayerGroup(Player player) {
        String uuid = player.getUniqueId().toString();
        for (String group : data.getKeys(false)) {
            List<String> members = data.getStringList(group);
            if (members.contains(uuid)) {
                return group;
            }
        }
        return null;
    }

    public void addToGroup(Player player, String groupName) throws NotFoundException, IllegalDataException {
        if (!data.contains(groupName)) {
            throw new NotFoundException("Group not found: " + groupName);
        }

        if (getPlayerGroup(player) != null) {
            throw new IllegalDataException("Player is already in a group");
        }

        List<String> members = data.getStringList(groupName);
        String uuid = player.getUniqueId().toString();

        members.add(uuid);
        data.set(groupName, members);
        saveAsync();

        updateDisplayName(player, groupName);
    }

    public void removeFromGroup(Player player) throws NotFoundException {
        String uuid = player.getUniqueId().toString();
        String currentGroup = getPlayerGroup(player);

        if (currentGroup == null) {
            throw new NotFoundException("Player is not in any group");
        }

        List<String> members = data.getStringList(currentGroup);
        members.remove(uuid);

        data.set(currentGroup, members);

        saveAsync();

        // Reset display name.
        player.setDisplayName(player.getName());
        player.setPlayerListName(player.getName());

        Scoreboard scoreboard = Objects.requireNonNull(Bukkit.getScoreboardManager()).getMainScoreboard();
        for (Team team : scoreboard.getTeams()) {
            if (team.hasEntry(player.getName())) {
                team.removeEntry(player.getName());
            }
        }

        player.setScoreboard(scoreboard);
    }

    public void createGroup(Player player, String groupName) throws IllegalDataException {
        if (groupName.length() > 12 || groupName.contains(" ")) {
            throw new IllegalDataException("Group name must be <= 12 characters and contain no spaces");
        }
        if (data.contains(groupName)) {
            throw new IllegalDataException("Group already exists");
        }
        if (getPlayerGroup(player) != null) {
            throw new IllegalDataException("Player is already in a group");
        }

        data.set(groupName, List.of(player.getUniqueId().toString()));
        saveAsync();
        updateDisplayName(player, groupName);
    }

    public void updateDisplayName(Player player, String group) {
        String formattedName = "§6[§b" + group + "§6] §r" + player.getName();

        player.setDisplayName(formattedName);
        player.setPlayerListName(formattedName);

        Scoreboard scoreboard = Objects.requireNonNull(Bukkit.getScoreboardManager()).getMainScoreboard();
        String teamName = "grp_" + group.substring(0, Math.min(12, group.length()));

        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
        }

        team.setPrefix("\u00a76[\u00a7b" + group + "\u00a76] \u00a7r");
        team.addEntry(player.getName());

        player.setScoreboard(scoreboard);
    }

    public void setIntendedNames() {
        for (String group : data.getKeys(false)) {
            List<String> members = data.getStringList(group);
            for (String uuidStr : members) {
                UUID uuid = UUID.fromString(uuidStr);
                Player player = Bukkit.getPlayer(uuid);
                if (player != null && player.isOnline()) {
                    updateDisplayName(player, group);
                }
            }
        }
    }

    private void saveAsync() {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                data.save(dataFile);
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to save group data asynchronously --" + e.toString());
            }
        });
    }
}