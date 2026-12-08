package x.Entt.ElevatorsX;

import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

import x.Entt.ElevatorsX.CMDs.mCMD;
import x.Entt.ElevatorsX.Events.Detector;
import x.Entt.ElevatorsX.Events.Registry;
import x.Entt.ElevatorsX.Utils.*;

import java.util.Objects;

import static x.Entt.ElevatorsX.Utils.FileType.*;

public class EX extends JavaPlugin {
    public static String prefix;
    public final String version = this.getDescription().getVersion();

    private FileHandler fh;
    private Updater updater;
    private Metrics metrics;
    private ShowFloor shwFlr;
    private Purgatory purgatory;
    private ElevatorData elevatorData;

    @Override
    public void onEnable() {
        fh = new FileHandler(this);
        fh.saveDefaults();

        prefix = fh.get(MESSAGES).getString("prefix",
                "&x&f&f&4&8&0&0&l→&x&f&3&4&6&0&4&lᴇ&x&e&8&4&4&0&8&lʟ&x&d&c&4&2&0&c&lᴇ&x&d&0&4&0&1&0&lᴠ&x&c&5&3&e&1&4&lᴀ&x&b&9&3&c&1&8&lᴛ&x&a&d&3&9&1&b&lᴏ&x&a&2&3&7&1&f&lʀ&x&9&6&3&5&2&3&lѕ&x&8&a&3&3&2&7X&X&7&f&3&1&2&b&l← &r"
        );

        metrics = new Metrics(this, 28918);
        updater = new Updater(this, 141339);

        elevatorData = new ElevatorData(this);
        purgatory = new Purgatory(this);
        shwFlr = new ShowFloor(this);

        MSG msg = new MSG(this);

        shwFlr.loadElevators();

        registerCommands();
        registerEvents();

        Text.log(prefix + "&av" + version + " &2Enabled!");
    }

    @Override
    public void onDisable() {
        if (metrics != null) {
            metrics.shutdown();
        }

        Text.log(prefix + "&av" + getDescription().getVersion() + " &cDisabled");
    }

    public void registerCommands() {
        Objects.requireNonNull(getCommand("elevatorsx")).setExecutor(new mCMD(this));
    }

    public void registerEvents() {
        getServer().getPluginManager().registerEvents(new Detector(this), this);
        getServer().getPluginManager().registerEvents(new Registry(this), this);
    }

    public FileHandler getFH() {
        return fh;
    }

    public Updater getUpdater() {
        return updater;
    }

    public Purgatory getPurgatory() {
        return purgatory;
    }

    public ElevatorData getElevatorData() {
        return elevatorData;
    }

    public ShowFloor getFloorShow() {
        return shwFlr;
    }
}