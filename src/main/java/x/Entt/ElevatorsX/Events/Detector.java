
package x.Entt.ElevatorsX.Events;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

import x.Entt.ElevatorsX.EX;

public class Detector implements Listener {
    private final EX plugin;
    private final Set<UUID> cooldown = new HashSet<>();

    public Detector(EX plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJump(PlayerMoveEvent event) {
        if (event.getTo() == null) return;

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (!player.hasPermission("elevatorsx.use")) return;

        if (player.isFlying() || player.isSwimming() || player.isInsideVehicle()) return;

        if (event.getTo().getY() <= event.getFrom().getY()) return;
        if (cooldown.contains(uuid)) return;

        Block block = plugin.getPurgatory()
                .getBlockUnderPlayer(event.getFrom());

        if (block == null || !plugin.getPurgatory().checkIfElevator(block)) return;

        cooldown.add(uuid);
        plugin.getPurgatory().goUpstairs(player);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            cooldown.remove(uuid);
        }, 8L);
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) return;

        Player player = event.getPlayer();

        if (!player.hasPermission("elevatorsx.use")) return;

        Block block = plugin.getPurgatory().getBlockUnderPlayer(player);

        if (block == null || !plugin.getPurgatory().checkIfElevator(block)) return;

        plugin.getPurgatory().goDownstairs(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cooldown.remove(event.getPlayer().getUniqueId());
    }
}