package x.Entt.ElevatorsX.Utils;

import org.bukkit.Chunk;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import x.Entt.ElevatorsX.EX;

public class ElevatorData {
    private final EX plugin;
    private final NamespacedKey elevatorKey;
    private final NamespacedKey elevatorItemKey;

    public ElevatorData(EX plugin) {
        this.plugin = plugin;
        this.elevatorKey = new NamespacedKey(plugin, "elevator");
        this.elevatorItemKey = new NamespacedKey(plugin, "elevator_item");
    }

    private NamespacedKey getBlockKey(Block block) {
        return new NamespacedKey(
                elevatorKey.getNamespace(),
                "elevator_" + (block.getX() & 15) + "_" + block.getY() + "_" + (block.getZ() & 15)
        );
    }

    public void markElevatorItem(ItemMeta meta) {
        meta.getPersistentDataContainer().set(elevatorItemKey, PersistentDataType.BYTE, (byte) 1);
    }

    public boolean isElevatorItem(ItemMeta meta) {
        return meta != null && meta.getPersistentDataContainer().has(elevatorItemKey, PersistentDataType.BYTE);
    }

    public void register(Block block) {
        Chunk chunk = block.getChunk();
        PersistentDataContainer container = chunk.getPersistentDataContainer();
        plugin.getFloorShow().register(block);
        container.set(getBlockKey(block), PersistentDataType.BYTE, (byte) 1);
    }

    public void unregister(Block block) {
        Chunk chunk = block.getChunk();
        PersistentDataContainer container = chunk.getPersistentDataContainer();
        plugin.getFloorShow().unregister(block);
        container.remove(getBlockKey(block));
    }

    public boolean isElevator(Block block) {
        PersistentDataContainer container = block.getChunk().getPersistentDataContainer();
        return container.has(getBlockKey(block), PersistentDataType.BYTE);
    }
}
