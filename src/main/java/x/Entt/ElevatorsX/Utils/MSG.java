package x.Entt.ElevatorsX.Utils;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

import x.Entt.ElevatorsX.EX;

import static x.Entt.ElevatorsX.EX.prefix;

public class MSG {
    private static EX plugin;

    public enum Paths {
        NO_PERMS("errors.no_perms"),
        USAGE("commands.usage"),
        PLAYER_NOT_FOUND("errors.player_not_found"),
        SPECIFY_PLAYER("errors.specify_player"),
        INVALID_ELEVATOR_BLOCK("errors.invalid_elevator_block"),
        ELEVATOR_GIVEN("commands.elevator_given"),
        ELEVATOR_RECEIVED("commands.elevator_received"),
        RELOADED("commands.reloaded");

        private final String path;

        Paths(String path) {
            this.path = path;
        }
    }

    public MSG(EX plugin) {
        MSG.plugin = plugin;
    }

    public static String send(Paths paths, String... args) {
        FileHandler fh = plugin.getFH();
        FileConfiguration msg = fh.get(FileType.MESSAGES);
        String raw = msg.getString(paths.path, "&4&lMESSAGE NOT FOUND");

        for (int i = 0; i < args.length; i++)
            raw = raw.replace("$$ph" + (i + 1) + "$$", args[i]);

        return Text.color(prefix + raw);
    }

    public static String sendWithoutPrefix(Paths paths, String... args) {
        FileHandler fh = plugin.getFH();
        FileConfiguration msg = fh.get(FileType.MESSAGES);
        String raw = msg.getString(paths.path, "&4&lMESSAGE NOT FOUND");

        for (int i = 0; i < args.length; i++)
            raw = raw.replace("$$ph" + (i + 1) + "$$", args[i]);

        return Text.color(raw);
    }

    public static List<String> sendList(Paths paths, String... args) {
        FileHandler fh = plugin.getFH();
        FileConfiguration msg = fh.get(FileType.MESSAGES);
        List<String> raw = msg.getStringList(paths.path);
        List<String> result = new ArrayList<>();

        for (String line : raw) {
            for (int i = 0; i < args.length; i++)
                line = line.replace("$$ph" + (i + 1) + "$$", args[i]);
            result.add(line);
        }

        return Text.colorList(result);
    }
}