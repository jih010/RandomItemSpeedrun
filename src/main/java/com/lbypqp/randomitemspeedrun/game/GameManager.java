package com.lbypqp.randomitemspeedrun.game;

import com.lbypqp.randomitemspeedrun.util.ItemNameUtil;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class GameManager {

    private final JavaPlugin plugin;
    private final Random random = new Random();
    private final List<Material> targetMaterials;
    private final Map<UUID, GameSession> sessions = new HashMap<>();
    private BukkitTask inventoryCheckTask;

    public GameManager(JavaPlugin plugin) {
        this.plugin = plugin;
        targetMaterials = createTargetMaterials();
        startInventoryCheckTask();
    }

    public void startSession(Player player, Material material) {
        stopSession(player);

        String itemName = ItemNameUtil.toDisplayName(material);
        plugin.getLogger().info(player.getName() + " rolled final material: " + material.name());
        showStartTitle(player, itemName);

        GameSession session = new GameSession(plugin, player, material);
        sessions.put(player.getUniqueId(), session);
        session.startTimer();
    }

    public Material getRandomTargetMaterial() {
        if (targetMaterials.isEmpty()) {
            throw new IllegalStateException("No target materials are available.");
        }

        return targetMaterials.get(random.nextInt(targetMaterials.size()));
    }

    public String getStatusMessage(Player player) {
        GameSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            return "No active session.";
        }

        return session.getStatusMessage();
    }

    public int getActiveSessionCount() {
        return sessions.size();
    }

    public boolean checkClear(Player player) {
        GameSession session = sessions.get(player.getUniqueId());
        if (session == null || !hasMaterial(player, session.getTargetMaterial())) {
            return false;
        }

        return clearSession(player, session);
    }

    public boolean stopSession(Player player) {
        GameSession session = sessions.remove(player.getUniqueId());
        if (session == null) {
            return false;
        }

        session.stop();
        return true;
    }

    public void stopAllSessions() {
        for (GameSession session : sessions.values()) {
            session.stop();
        }
        sessions.clear();
    }

    public void shutdown() {
        if (inventoryCheckTask != null) {
            inventoryCheckTask.cancel();
            inventoryCheckTask = null;
        }
        stopAllSessions();
    }

    public int getTargetMaterialCount() {
        return targetMaterials.size();
    }

    private boolean clearSession(Player player, GameSession session) {
        if (!session.markCleared()) {
            return false;
        }

        sessions.remove(player.getUniqueId());
        String itemName = ItemNameUtil.toDisplayName(session.getTargetMaterial());
        showClearTitle(player, itemName, session.getElapsedTime());
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
        player.spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0.0D, 1.0D, 0.0D), 30, 0.5D, 0.8D, 0.5D, 0.0D);
        return true;
    }

    private void showStartTitle(Player player, String itemName) {
        player.showTitle(Title.title(
                Component.text("Speedrun Start"),
                Component.text("Target: " + itemName),
                Title.Times.times(
                        java.time.Duration.ofMillis(250L),
                        java.time.Duration.ofSeconds(2L),
                        java.time.Duration.ofMillis(500L))));
    }

    private void showClearTitle(Player player, String itemName, String elapsedTime) {
        Title title = Title.title(
                Component.text("Speedrun Clear"),
                Component.text(player.getName() + " - " + itemName + " - " + elapsedTime),
                Title.Times.times(
                        java.time.Duration.ofMillis(250L),
                        java.time.Duration.ofSeconds(4L),
                        java.time.Duration.ofMillis(750L)));

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.showTitle(title);
        }
    }

    private boolean hasMaterial(Player player, Material targetMaterial) {
        return containsMaterial(player.getInventory().getContents(), targetMaterial)
                || containsMaterial(player.getInventory().getArmorContents(), targetMaterial)
                || containsMaterial(player.getInventory().getExtraContents(), targetMaterial);
    }

    private boolean containsMaterial(ItemStack[] items, Material targetMaterial) {
        for (ItemStack item : items) {
            if (item != null && item.getType() == targetMaterial && item.getAmount() > 0) {
                return true;
            }
        }

        return false;
    }

    private void startInventoryCheckTask() {
        int intervalTicks = Math.max(1, plugin.getConfig().getInt("inventory-check-interval-ticks", 20));
        inventoryCheckTask = Bukkit.getScheduler().runTaskTimer(plugin, this::checkActivePlayers, intervalTicks, intervalTicks);
    }

    private void checkActivePlayers() {
        Collection<UUID> playerIds = List.copyOf(sessions.keySet());
        for (UUID playerId : playerIds) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null && player.isOnline()) {
                checkClear(player);
            }
        }
    }

    private List<Material> createTargetMaterials() {
        Set<Material> excludedMaterials = readExcludedMaterials();
        List<Material> materials = Arrays.stream(Material.values())
                .filter(Material::isItem)
                .filter(material -> !excludedMaterials.contains(material))
                .toList();

        plugin.getLogger().info("Loaded " + materials.size() + " target material candidates.");
        return materials;
    }

    private Set<Material> readExcludedMaterials() {
        Set<Material> excludedMaterials = new HashSet<>();
        for (String materialName : plugin.getConfig().getStringList("excluded-materials")) {
            Material material = Material.matchMaterial(materialName.toUpperCase(Locale.ROOT));
            if (material == null) {
                plugin.getLogger().warning("Unknown material in excluded-materials: " + materialName);
                continue;
            }

            excludedMaterials.add(material);
        }

        return excludedMaterials;
    }
}
