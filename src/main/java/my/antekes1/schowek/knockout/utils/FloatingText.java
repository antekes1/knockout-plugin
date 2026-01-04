package my.antekes1.schowek.knockout.utils;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class FloatingText {

    // pokazanie tekstu nad graczem
    public static ArmorStand showAbovePlayer(Player player, String text, int durationTicks) {
        Location loc = player.getLocation().clone().add(0, 1, 0); // 1 blok nad głową
        ArmorStand stand = player.getWorld().spawn(loc, ArmorStand.class, as -> {
            as.setVisible(false);
            as.customName(Component.text(text));
            as.setCustomNameVisible(true);
            as.setGravity(false);
            as.setSmall(true);      // zamiast deprecated setMarker
            as.setInvulnerable(true);
        });

        // automatyczne usunięcie po czasie
        new BukkitRunnable() {
            @Override
            public void run() {
                if (stand != null && !stand.isDead()) {
                    stand.remove();
                }
            }
        }.runTaskLater(Bukkit.getPluginManager().getPlugin("knockout"), durationTicks);

        return stand;
    }

    // usuwanie ArmorStand
    public static void removeFloatingText(ArmorStand stand) {
        if (stand != null && !stand.isDead()) {
            stand.remove();
        }
    }

    // NOWE: aktualizacja tekstu nad graczem (licznik)
    public static void updateFloatingText(ArmorStand stand, String text) {
        if (stand != null && !stand.isDead()) {
            stand.customName(Component.text(text));
        }
    }
}