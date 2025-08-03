package xyz.jauster.genesis.listeners;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().sendTitle(
                "§6§lWelcome to New Genexis!",
                "§7Minecraft civilization simulation by ashtonx86",
                20, 70, 20
        );
        Player player = event.getPlayer();

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.8f, 1.2f);


        player.getServer().broadcastMessage("§lHello, " + player.getDisplayName());
    }
}
