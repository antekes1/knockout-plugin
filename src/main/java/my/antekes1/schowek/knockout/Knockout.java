package my.antekes1.schowek.knockout;

import my.antekes1.schowek.knockout.listeners.KnockListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class Knockout extends JavaPlugin {
    public static Logger LOGGER = LogManager.getLogger("Schowek");
    private KnockListener knockListener;
    private static Knockout instance;

    @Override
    public void onEnable() {
        // Plugin startup logic
        LOGGER.info("=======================");
        LOGGER.info("Knockback plugin started!");
        LOGGER.info("=======================");
        if (getServer().getPluginManager().getPlugin("GSit") == null) {
            getLogger().severe("Brak GSit!");
        }
        instance = this;

        getCommand("testcommand").setExecutor((sender, command, label, args) -> {
            if (sender instanceof Player) {
                sender.sendMessage(Component.text("This is the test command").color(TextColor.color(0x16FF7F)));
                return true;
            } else {
                sender.sendMessage(Component.text("Only players cant execute this command").color(TextColor.color(0xFF0017)));
                return true;
            }
        });

        //config
        saveDefaultConfig();

        //event listeners
        knockListener = new KnockListener();
        getServer().getPluginManager().registerEvents(knockListener, this);

    }

    public static Knockout getInstance() {
        return instance;
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        LOGGER.info("plugin shut down!");
    }
}
