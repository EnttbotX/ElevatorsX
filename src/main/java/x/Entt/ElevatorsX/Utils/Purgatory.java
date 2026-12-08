package x.Entt.ElevatorsX.Utils;

import com.cryptomorin.xseries.XSound;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.bukkit.configuration.file.FileConfiguration;

import x.Entt.ElevatorsX.EX;

import static x.Entt.ElevatorsX.Utils.FileType.*;

public class Purgatory {
    private final EX plugin;

    public Purgatory(EX plugin) {
        this.plugin = plugin;
    }

    public boolean checkIfElevator(Block block) {
        return plugin.getElevatorData().isElevator(block);
    }

    public void goUpstairs(Player player) {
        FileHandler fh = plugin.getFH();
        FileConfiguration config = fh.get(FileType.CONFIG);

        if (!player.hasPermission("elevatorsx.use")) return;

        String soundConfig = config.getString(
                "elevator.sound.up",
                "ENTITY_EXPERIENCE_ORB_PICKUP, 1.0, 1.0"
        );

        int maxDistance = config.getInt("elevator.max-vertical-distance", 32);

        Location loc = player.getLocation();

        for (int y = loc.getBlockY() + 1;
             y <= loc.getBlockY() + maxDistance && y < Objects.requireNonNull(loc.getWorld()).getMaxHeight();
             y++) {

            Block block = loc.getWorld().getBlockAt(
                    loc.getBlockX(),
                    y,
                    loc.getBlockZ()
            );

            if (!(checkIfElevator(block))) {
                continue;
            }

            Location destination = block.getLocation().add(0.5, 1, 0.5);
            destination.setYaw(loc.getYaw());
            destination.setPitch(loc.getPitch());

            if (!destination.getBlock().isPassable()
                    || !destination.clone().add(0, 1, 0).getBlock().isPassable()) {
                return;
            }

            player.teleport(destination);

            if (!soundConfig.trim().isEmpty()) {
                XSound.play(soundConfig, soundPlayer -> soundPlayer.forPlayers(player));
            }

            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) {
                    plugin.getFloorShow().updatePlayer(player);
                }
            });

            return;
        }
    }

    public void goDownstairs(Player player) {
        FileHandler fh = plugin.getFH();
        FileConfiguration config = fh.get(FileType.CONFIG);

        if (!player.hasPermission("elevatorsx.use")) return;

        String soundConfig = config.getString(
                "elevator.sound.down",
                "ENTITY_EXPERIENCE_ORB_PICKUP, 1.0, 1.0"
        );

        int maxDistance = config.getInt("elevator.max-vertical-distance", 32);

        Location loc = player.getLocation();

        for (int y = loc.getBlockY() - 2;
             y >= loc.getBlockY() - maxDistance && y >= Objects.requireNonNull(loc.getWorld()).getMinHeight();
             y--) {

            Block block = loc.getWorld().getBlockAt(
                    loc.getBlockX(),
                    y,
                    loc.getBlockZ()
            );

            if (!checkIfElevator(block)) {
                continue;
            }

            Location destination = block.getLocation().add(0.5, 1, 0.5);
            destination.setYaw(loc.getYaw());
            destination.setPitch(loc.getPitch());

            if (!destination.getBlock().isPassable()
                    || !destination.clone().add(0, 1, 0).getBlock().isPassable()) {
                return;
            }

            player.teleport(destination);

            if (!soundConfig.trim().isEmpty()) {
                XSound.play(soundConfig, soundPlayer -> soundPlayer.forPlayers(player));
            }

            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) {
                    plugin.getFloorShow().updatePlayer(player);
                }
            });

            return;
        }
    }

    public Block getBlockUnderPlayer(Player player) {
        if (!player.hasPermission("elevatorsx.use")) return null;
        return getBlockUnderPlayer(player.getLocation());
    }

    public Block getBlockUnderPlayer(Location location) {
        if (location.getWorld() == null) return null;

        double feetY = location.getY();

        int minX = (int) Math.floor(location.getX() - 0.3);
        int maxX = (int) Math.floor(location.getX() + 0.3);
        int minZ = (int) Math.floor(location.getZ() - 0.3);
        int maxZ = (int) Math.floor(location.getZ() + 0.3);

        Block closest = null;
        double closestY = Double.NEGATIVE_INFINITY;

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = (int) Math.floor(feetY); y >= (int) Math.floor(feetY) - 1; y--) {
                    Block block = Objects.requireNonNull(location.getWorld()).getBlockAt(x, y, z);

                    if (block.getType().isAir()) continue;

                    BoundingBox box = block.getBoundingBox();

                    if (box.getMaxY() > feetY + 0.05) continue;
                    if (box.getMaxY() < feetY - 0.5) continue;

                    if (location.getX() + 0.3 <= box.getMinX() ||
                            location.getX() - 0.3 >= box.getMaxX() ||
                            location.getZ() + 0.3 <= box.getMinZ() ||
                            location.getZ() - 0.3 >= box.getMaxZ()) continue;

                    if (box.getMaxY() > closestY) {
                        closestY = box.getMaxY();
                        closest = block;
                    }
                }
            }
        }

        return closest;
    }
}