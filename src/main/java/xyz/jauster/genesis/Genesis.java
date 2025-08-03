package xyz.jauster.genesis;

import org.bukkit.plugin.java.JavaPlugin;
import xyz.jauster.genesis.commands.GroupCommand;
import xyz.jauster.genesis.commands.StopCommand;
import xyz.jauster.genesis.listeners.DeathListener;
import xyz.jauster.genesis.listeners.JoinListener;
import xyz.jauster.genesis.managers.GroupDataManager;

import java.util.Objects;

public final class Genesis extends JavaPlugin {
    private GroupDataManager groupDataManager;

    @Override
    public void onEnable() {
        getLogger().info("Genesis plugin haas been enabled!");
        registerEvents();

        groupDataManager = new GroupDataManager(this);
        groupDataManager.setIntendedNames(); // Update scoreboard.

        registerCommands();
    }

    @Override
    public void onDisable() {
        getLogger().info("Genesis plugin has been disabled.");
    }

    private void registerEvents() {
        getServer().getPluginManager().registerEvents(new JoinListener(), this);
        getServer().getPluginManager().registerEvents(new DeathListener(this), this);
    }

    private void registerCommands() {
        Objects.requireNonNull(getCommand("group")).setExecutor(new GroupCommand(this, groupDataManager));
        Objects.requireNonNull(getCommand("stop")).setExecutor(new StopCommand(this));
    }
}
