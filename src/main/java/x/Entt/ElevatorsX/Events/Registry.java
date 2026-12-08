package x.Entt.ElevatorsX.Events;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Objects;

import x.Entt.ElevatorsX.EX;
import x.Entt.ElevatorsX.Utils.FileHandler;
import x.Entt.ElevatorsX.Utils.Text;

import static x.Entt.ElevatorsX.EX.prefix;
import static x.Entt.ElevatorsX.Utils.FileType.CONFIG;

public class Registry implements Listener {

    private final EX plugin;

    public Registry(EX plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        FileHandler fh = plugin.getFH();
        FileConfiguration config = fh.get(CONFIG);

        if (!event.getPlayer().hasPermission("elevatorsx.use")) return;

        Block block = event.getBlockPlaced();

        String materialName = config.getString("elevator.block", "IRON_BLOCK");
        Material material = Material.matchMaterial(materialName);

        if (material == null || block.getType() != material
                || !plugin.getElevatorData().isElevatorItem(event.getItemInHand().getItemMeta())) {
            return;
        }

        plugin.getElevatorData().register(block);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (!event.getPlayer().hasPermission("elevatorsx.use")) return;

        if (!plugin.getElevatorData().isElevator(block)) {
            return;
        }

        plugin.getElevatorData().unregister(block);
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        plugin.getFloorShow().loadChunk(event.getChunk());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        FileHandler fh = plugin.getFH();
        FileConfiguration config = fh.get(CONFIG);

        Player player = event.getPlayer();

        if (config.getBoolean("updater.enabled")) {
            if (player.hasPermission(Objects.requireNonNull(config.getString("updater.advert-permission")))) {
                if (plugin.getUpdater().newUpdateAvailable()) {
                    TextComponent link = new TextComponent(Text.color("&e&l[ DOWNLOAD ]"));
                    link.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, plugin.getUpdater().getResourceURL()));

                    player.sendMessage(Text.color(""));
                    player.sendMessage(Text.color("&2======== " + prefix + "&2&l========"));
                    player.sendMessage(Text.color("&eNew Update Available!"));
                    player.sendMessage(Text.color("&eVersion: &f" + plugin.getDescription().getVersion()));
                    player.sendMessage(Text.color("&eNew Version: &f" + plugin.getUpdater().getLatestVersion()));
                    player.sendMessage(Text.color("&eDownload Here:"));
                    player.spigot().sendMessage(link);
                    player.sendMessage(Text.color("&2======== " + prefix + "&2&l========"));
                    player.sendMessage(Text.color(""));
                }
            }
        }
    }
}