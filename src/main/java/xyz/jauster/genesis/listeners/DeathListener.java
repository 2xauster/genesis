package xyz.jauster.genesis.listeners;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class DeathListener implements Listener {

    private final JavaPlugin plugin;

    public DeathListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();

        victim.playSound(victim.getLocation(), Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 1.0f);

        Location loc = victim.getLocation();
        World world = loc.getWorld();
        if (world != null) {
            world.strikeLightningEffect(loc);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (victim.isOnline()) {
                victim.setGameMode(GameMode.SPECTATOR);
            }
        }, 20L); // Wait 1 second (20 ticks)

        victim.sendTitle(ChatColor.RED + "§lYou died...", "There is nothing else to do other spectating your comrades", 10, 70, 20);

        Bukkit.broadcastMessage(victim.getDisplayName() + ChatColor.RED + " §lwent to hell");
    }
}
