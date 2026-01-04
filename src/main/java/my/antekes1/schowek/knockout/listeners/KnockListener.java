package my.antekes1.schowek.knockout.listeners;
import my.antekes1.schowek.knockout.Knockout;
import my.antekes1.schowek.knockout.utils.FloatingText;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.bukkit.potion.PotionEffectType.JUMP;

public class KnockListener implements Listener {

    private final Map<UUID, KnockedPlayer> knockedPlayers = new HashMap<>();
    private final Map<UUID, Location> layBarrier = new HashMap<>();
    private final BlockData BARRIER = Bukkit.createBlockData(Material.BARRIER);
    private final int REVIVE_TIME = Knockout.getInstance().getConfig().getInt("settings.revive_time");
    private final int KNOCKED_TIME = Knockout.getInstance().getConfig().getInt("settings.knocked_time");

    Knockout plugin = JavaPlugin.getPlugin(Knockout.class);

    private String getText(String str) {
        return Knockout.getInstance().getConfig().getString("messages."+str);
    }

    private boolean hasTotem(Player player) {
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack off = player.getInventory().getItemInOffHand();

        return (main != null && main.getType() == Material.TOTEM_OF_UNDYING)
                || (off != null && off.getType() == Material.TOTEM_OF_UNDYING);
    }


    private static class KnockedPlayer {
        ArmorStand stand;
        BukkitRunnable deathTask;
        Player lastAttacker; // zapamiętanie kto zadał ostatnie obrażenia
        boolean beingRevived;

        public KnockedPlayer(ArmorStand stand, BukkitRunnable deathTask, Player lastAttacker) {
            this.stand = stand;
            this.deathTask = deathTask;
            this.lastAttacker = lastAttacker;
        }
    }

    // ============================
    // POWALENIE GRACZA (DAMAGE)
    // ============================
    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player player)) return;

        double finalHealth = player.getHealth() - e.getFinalDamage();

        boolean hasTotem = hasTotem(player);

        if (finalHealth <= 0 && !knockedPlayers.containsKey(player.getUniqueId()) && !hasTotem) {
            e.setCancelled(true);
            player.setHealth(2);

            int knockDurationSeconds = KNOCKED_TIME;
            player.setWalkSpeed(0f);
            player.setFlySpeed(0f);
            player.setInvulnerable(true);

            // efekty powalenia
            player.addPotionEffect(PotionEffectType.SLOW.createEffect(20 * knockDurationSeconds, 10));
            player.addPotionEffect(PotionEffectType.WEAKNESS.createEffect(20 * knockDurationSeconds, 255));
            player.addPotionEffect(PotionEffectType.BLINDNESS.createEffect(20 * knockDurationSeconds, 1));
            player.addPotionEffect(JUMP.createEffect(20 * knockDurationSeconds, 250));

            //animacja
            player.performCommand("lay");

            // title powalenia
            player.showTitle(Title.title(
                    Component.text("§c" + getText("knocked_text")),
                    Component.text("§7" + getText("wait_for_help")),
                    Title.Times.times(
                            Duration.ofMillis(500),
                            Duration.ofSeconds(knockDurationSeconds),
                            Duration.ofMillis(500)
                    )
            ));
            // floating text
            ArmorStand stand = FloatingText.showAbovePlayer(player, "§c§l " + getText("knocked_text") + "§7" + knockDurationSeconds, 20 * knockDurationSeconds);

            Player lastAttacker = null;
            if (e instanceof EntityDamageByEntityEvent ede) {
                if (ede.getDamager() instanceof Player p) {
                    lastAttacker = p;
                }
            }

            // zapis w mapie knockedPlayers od razu
            KnockedPlayer kp = new KnockedPlayer(stand, null, lastAttacker);
            knockedPlayers.put(player.getUniqueId(), kp);

            // scheduler odliczania i automatycznej śmierci
            BukkitRunnable deathTask = new BukkitRunnable() {
                int counter = knockDurationSeconds;

                @Override
                public void run() {
                    KnockedPlayer kpLive = knockedPlayers.get(player.getUniqueId());
                    if (kpLive == null) {
                        cancel();
                        return;
                    }

                    if (kpLive.beingRevived) return;

                    counter--;
                    if (counter > 0) {
                        FloatingText.updateFloatingText(stand, "§c§l" + getText("knocked_text") + " §7" + counter);
                    } else {
                        // śmierć
                        if (kp.lastAttacker != null) {
                            player.setHealth(0);
                            player.sendMessage("§c" + getText("killed_by") + kp.lastAttacker.getName() + "!");
                            kp.lastAttacker.sendMessage("§a " + getText("killed") + player.getName() + "!");
                        } else {
                            player.setHealth(0);
                            player.sendMessage("§c" + getText("dead"));
                        }
                        player.setWalkSpeed(0.2f);
                        player.setFlySpeed(0.1f);
                        player.setInvulnerable(false);
                        player.setSwimming(false);
                        player.removePotionEffect(JUMP);
                        player.performCommand("lay");
                        FloatingText.removeFloatingText(stand);
                        knockedPlayers.remove(player.getUniqueId());
                        this.cancel();
                    }
                }
            };

            kp.deathTask = deathTask;
            deathTask.runTaskTimer(Bukkit.getPluginManager().getPlugin("knockout"), 20, 20);
        }
        else if (finalHealth <= 0 && knockedPlayers.containsKey(player.getUniqueId())) {
            e.setCancelled(true);
        }
    }

    // ============================
    // PODNOSZENIE GRACZA (SHIFT + PRAWY)
    // ============================
    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent e) {
        Player interactor = e.getPlayer();

        if (!interactor.isSneaking()) return;
        if (!(e.getRightClicked() instanceof Player target)) return;
        if (interactor.getLocation().distance(target.getLocation()) > 3) return;

        UUID id = target.getUniqueId();

        KnockedPlayer kp = knockedPlayers.get(id);
        if (kp == null) return;

        if (kp.beingRevived) return;
        kp.beingRevived = true;

        int liftTime = REVIVE_TIME;
        interactor.sendMessage("§a " + getText("reviving") + " " + target.getName() + "...");
        target.sendMessage("§a " + getText("reviving_by") + " " + interactor.getName() + "...");

        new BukkitRunnable() {
            int counter = liftTime;

            @Override
            public void run() {
                if (!interactor.isOnline() || !interactor.isSneaking()) {
                    kp.beingRevived = false;
                    interactor.sendMessage(getText("reviving_canceled"));
                    cancel();
                    return;
                }

                // (opcjonalnie) jeśli target zniknął albo już nie jest powalony:
                if (!target.isOnline() || !knockedPlayers.containsKey(id)) {
                    kp.beingRevived = false;
                    cancel();
                    return;
                }

                counter--;
                if (counter > 0) {
                    interactor.sendActionBar(Component.text("§a" +  getText("reviving") + "§7 " + target.getName() + " §8[" + counter + "s]"));
                    target.sendActionBar(Component.text(getText("reviving_by") + " " + "§a" + interactor.getName() + " §8[" + counter + "s]"));
                    return;
                }

                // SUKCES
                kp.beingRevived = false;
                knockedPlayers.remove(id);
                if (kp.deathTask != null) kp.deathTask.cancel();
                cancel();
                target.performCommand("lay");
                target.setWalkSpeed(0.2f);
                target.setFlySpeed(0.1f);
                target.setInvulnerable(false);

                target.removePotionEffect(PotionEffectType.SLOW);
                target.removePotionEffect(PotionEffectType.WEAKNESS);
                target.removePotionEffect(PotionEffectType.BLINDNESS);
                target.removePotionEffect(JUMP);

                FloatingText.removeFloatingText(kp.stand);
                target.clearTitle();

                target.sendMessage(getText("revived_by") + " " + interactor.getName() + "!");
                interactor.sendMessage(getText("revived") + " " + target.getName() + "!");
            }
        }.runTaskTimer(Bukkit.getPluginManager().getPlugin("knockout"), 0, 20);
    }


    // ============================
    // USUWANIE FLOATING TEXT PRZY ŚMIERCI
    // ============================
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        e.deathMessage(null);

        UUID id = e.getEntity().getUniqueId();
        KnockedPlayer kp = knockedPlayers.remove(id);

        // --- PRZYCZYNA ŚMIERCI ---
        String causeText = getText("dead_3d");
        EntityDamageEvent last = e.getEntity().getLastDamageCause();

        if (last != null) {
            switch (last.getCause()) {
                case FALL -> causeText = "spadł z wysokości";
                case LAVA -> causeText = "wpadł do lawy";
                case DROWNING -> causeText = "utonął";
                case FIRE -> causeText = "spłonął";
                case FIRE_TICK -> causeText = "spłonął żywcem";
                case VOID -> causeText = "wpadł w przepaść";
                case SUICIDE -> causeText = "popełnił samobójstwo";
                case STARVATION -> causeText = "umierał z głodu";
                case POISON -> causeText = "zmarł od trucizny";
                case WITHER -> causeText = "zmarł od efektu Wither";
                case ENTITY_EXPLOSION, BLOCK_EXPLOSION -> causeText = "zginął w wybuchu";
                default -> causeText = getText("dead_3d");
            }
        }

        if (kp != null) {
            FloatingText.removeFloatingText(kp.stand);

            if (kp.lastAttacker != null) {
                Bukkit.broadcast(Component.text(
                        "§c" + e.getEntity().getName() +
                                " został zabity przez " + kp.lastAttacker.getName() + "!"
                ));
            } else {
                Bukkit.broadcast(Component.text(
                        "§c" + e.getEntity().getName() + " " + causeText + "!"
                ));
            }
        }
    }

    // ============================
    // Smierć przy wyjsciu
    // ============================
    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        UUID id = p.getUniqueId();

        if (!knockedPlayers.containsKey(id)) return;

        KnockedPlayer kp = knockedPlayers.remove(id);
        // zatrzymaj licznik
        if (kp.deathTask != null) kp.deathTask.cancel();

        // usuń floating text
        FloatingText.removeFloatingText(kp.stand);
        // zabij gracza
        p.setWalkSpeed(0.2f);
        p.setFlySpeed(0.1f);
        p.performCommand("lay");
        p.setInvulnerable(false);
        p.removePotionEffect(PotionEffectType.SLOW);
        p.removePotionEffect(PotionEffectType.WEAKNESS);
        p.removePotionEffect(PotionEffectType.BLINDNESS);
        p.removePotionEffect(JUMP);
        p.setHealth(0.0);
        Bukkit.broadcast(Component.text("§c" + p.getName() + " " + getText("dead_by_quit")));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();

        // hard reset UI klienta
        Bukkit.getScheduler().runTask(
                Bukkit.getPluginManager().getPlugin("knockout"),
                p::clearTitle
        );
    }
}
