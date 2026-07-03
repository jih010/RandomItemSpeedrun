package com.lbypqp.randomitemspeedrun.game;

import com.lbypqp.randomitemspeedrun.util.ItemNameUtil;
import java.time.Duration;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class GameSession {

    private final JavaPlugin plugin;
    private final UUID playerId;
    private final Material targetMaterial;
    private final long startMillis;
    private final BossBar bossBar;
    private BukkitTask task;
    private boolean running = true;

    public GameSession(JavaPlugin plugin, Player player, Material targetMaterial) {
        this.plugin = plugin;
        this.playerId = player.getUniqueId();
        this.targetMaterial = targetMaterial;
        startMillis = System.currentTimeMillis();
        bossBar = Bukkit.createBossBar("", BarColor.GREEN, BarStyle.SOLID);
        bossBar.addPlayer(player);
        updateBossBar();
    }

    public void startTimer() {
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::updateBossBar, 20L, 20L);
    }

    public void stop() {
        running = false;
        if (task != null) {
            task.cancel();
            task = null;
        }
        bossBar.removeAll();
    }

    public boolean markCleared() {
        if (!running) {
            return false;
        }

        stop();
        return true;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Material getTargetMaterial() {
        return targetMaterial;
    }

    public String getStatusMessage() {
        return "Target: " + ItemNameUtil.toDisplayName(targetMaterial) + ", Time: " + getElapsedTime();
    }

    private void updateBossBar() {
        bossBar.setTitle(getStatusMessage());
        bossBar.setProgress(1.0D);
    }

    public String getElapsedTime() {
        long elapsedSeconds = Math.max(0L, Duration.ofMillis(System.currentTimeMillis() - startMillis).toSeconds());
        long hours = elapsedSeconds / 3600L;
        long minutes = (elapsedSeconds % 3600L) / 60L;
        long seconds = elapsedSeconds % 60L;

        if (hours > 0L) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }

        return String.format("%02d:%02d", minutes, seconds);
    }
}
