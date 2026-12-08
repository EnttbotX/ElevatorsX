
package x.Entt.ElevatorsX.Utils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;

import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import x.Entt.ElevatorsX.EX;

import static x.Entt.ElevatorsX.Utils.FileType.MESSAGES;

public class ShowFloor {

    private static final Pattern ELEVATOR_PATTERN =
            Pattern.compile("elevator_(\\d+)_(-?\\d+)_(\\d+)");

    private final EX plugin;
    private final Set<Location> elevators = new HashSet<>();
    private final Map<UUID, String> playerFloors = new HashMap<>();

    public ShowFloor(EX plugin) {
        this.plugin = plugin;
    }

    public void loadElevators() {
        elevators.clear();

        for (World world : plugin.getServer().getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                loadChunk(chunk);
            }
        }
    }

    public void loadChunk(Chunk chunk) {
        PersistentDataContainer container =
                chunk.getPersistentDataContainer();

        for (NamespacedKey key : container.getKeys()) {
            Matcher matcher = ELEVATOR_PATTERN.matcher(key.getKey());

            if (!matcher.matches()) {
                continue;
            }

            if (!container.has(key, PersistentDataType.BYTE)) {
                continue;
            }

            int x = Integer.parseInt(matcher.group(1));
            int y = Integer.parseInt(matcher.group(2));
            int z = Integer.parseInt(matcher.group(3));

            elevators.add(new Location(
                    chunk.getWorld(),
                    (chunk.getX() << 4) + x,
                    y,
                    (chunk.getZ() << 4) + z
            ));
        }
    }

    public void register(Block block) {
        elevators.add(block.getLocation());
    }

    public void unregister(Block block) {
        elevators.remove(block.getLocation());
    }

    public boolean isElevator(Block block) {
        return elevators.contains(block.getLocation());
    }

    public Set<Location> getElevators() {
        return elevators;
    }

    public String showFloor(int totalFloors, int currentFloor) {
        FileHandler fh = plugin.getFH();
        FileConfiguration messages = fh.get(MESSAGES);

        String order = messages.getString(
                "flooring.action-bar",
                "&e[%D%%C%%U%]"
        );

        int underFloors = currentFloor - 1;
        int upperFloors = totalFloors - currentFloor;

        String upperIcon = messages.getString("flooring.upper", "▲");
        String currentIcon = messages.getString("flooring.current", "⌂");
        String downIcon = messages.getString("flooring.lower", "▼");

        String lower = downIcon.repeat(Math.max(0, underFloors));
        String upper = upperIcon.repeat(Math.max(0, upperFloors));

        return Text.color(order
                .replace("D", lower)
                .replace("C", currentIcon)
                .replace("U", upper));
    }

    public void updatePlayer(Player player) {
        Block block = plugin.getPurgatory().getBlockUnderPlayer(player);

        UUID uuid = player.getUniqueId();

        if (block == null || !isElevator(block)) {
            playerFloors.remove(uuid);
            return;
        }

        List<Location> floors = new ArrayList<>();
        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        int maxDistance = config.getInt("elevator.max-vertical-distance", 32);

        for (Location location : elevators) {
            if (Objects.equals(location.getWorld(), block.getWorld())
                    && location.getBlockX() == block.getX()
                    && location.getBlockZ() == block.getZ()
                    && Math.abs(location.getBlockY() - block.getY()) <= maxDistance) {
                floors.add(location);
            }
        }

        floors.sort(Comparator.comparingInt(Location::getBlockY));

        int currentFloor = -1;

        for (int i = 0; i < floors.size(); i++) {
            if (floors.get(i).getBlockY() == block.getY()) {
                currentFloor = i + 1;
                break;
            }
        }

        if (currentFloor == -1) {
            return;
        }

        String floorId = block.getWorld().getUID()
                + ":" + block.getX()
                + ":" + block.getZ()
                + ":" + currentFloor;

        if (floorId.equals(playerFloors.get(uuid))) {
            return;
        }

        playerFloors.put(uuid, floorId);

        player.spigot().sendMessage(
                ChatMessageType.ACTION_BAR,
                TextComponent.fromLegacyText(showFloor(floors.size(), currentFloor))
        );
    }
}