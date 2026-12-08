package x.Entt.ElevatorsX.CMDs;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;

import x.Entt.ElevatorsX.EX;
import x.Entt.ElevatorsX.Utils.FileHandler;
import x.Entt.ElevatorsX.Utils.MSG;
import x.Entt.ElevatorsX.Utils.Text;

import java.util.ArrayList;
import java.util.List;

import static x.Entt.ElevatorsX.Utils.FileType.CONFIG;
import static x.Entt.ElevatorsX.Utils.FileType.MESSAGES;

public class mCMD implements CommandExecutor, TabCompleter {

    private final EX plugin;

    public mCMD(EX plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            @NonNull CommandSender sender,
            @NonNull Command cmd,
            @NonNull String s,
            @NonNull String[] args
    ) {
        if (!sender.hasPermission("elevatorsx.admin")) {
            sender.sendMessage(MSG.send(MSG.Paths.NO_PERMS));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(MSG.send(MSG.Paths.USAGE));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give" -> giveElevator(sender, args);
            case "reload" -> reload(sender);
            default -> sender.sendMessage(MSG.send(MSG.Paths.USAGE));
        }

        return true;
    }

    private void giveElevator(CommandSender sender, String[] args) {
        Player target;

        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);

            if (target == null) {
                sender.sendMessage(MSG.send(MSG.Paths.PLAYER_NOT_FOUND, args[1]));
                return;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            sender.sendMessage(MSG.send(MSG.Paths.SPECIFY_PLAYER));
            return;
        }

        FileConfiguration config = plugin.getFH().get(CONFIG);

        Material material = Material.matchMaterial(
                config.getString("elevator.block", "IRON_BLOCK")
        );

        if (material == null || !material.isItem()) {
            sender.sendMessage(MSG.send(MSG.Paths.INVALID_ELEVATOR_BLOCK));
            return;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(Text.color(config.getString("elevator.name", "&2Elevator")));
            meta.setLore(Text.colorList(config.getStringList("elevator.lore")));
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.values());
            plugin.getElevatorData().markElevatorItem(meta);
            item.setItemMeta(meta);
        }

        target.getInventory().addItem(item).values().forEach(
                leftover -> target.getWorld().dropItemNaturally(target.getLocation(), leftover)
        );

        sender.sendMessage(MSG.send(MSG.Paths.ELEVATOR_GIVEN, target.getName()));

        if (!sender.equals(target)) {
            target.sendMessage(MSG.send(MSG.Paths.ELEVATOR_RECEIVED));
        }
    }

    private void reload(CommandSender sender) {
        FileHandler fh = plugin.getFH();

        fh.load(CONFIG);
        fh.load(MESSAGES);

        sender.sendMessage(MSG.send(MSG.Paths.RELOADED));
    }

    @Override
    public List<String> onTabComplete(
            @NonNull CommandSender sender,
            @NonNull Command command,
            @NonNull String alias,
            @NonNull String[] args
    ) {
        if (!sender.hasPermission("elevatorsx.admin")) {
            return List.of();
        }

        if (args.length == 1) {
            return filter(List.of("give", "reload"), args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            return filter(
                    Bukkit.getOnlinePlayers().stream()
                            .map(Player::getName)
                            .toList(),
                    args[1]
            );
        }

        return List.of();
    }

    private List<String> filter(List<String> values, String input) {
        List<String> result = new ArrayList<>();

        for (String value : values) {
            if (value.toLowerCase().startsWith(input.toLowerCase())) {
                result.add(value);
            }
        }

        return result;
    }
}