package com.lbypqp.randomitemspeedrun.animation;

import com.lbypqp.randomitemspeedrun.game.GameManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class SlotAnimation implements Listener {

    private static final int INVENTORY_SIZE = 27;
    private static final int CENTER_SLOT = 13;
    private static final int FINAL_DISPLAY_TICKS = 20;
    private static final int MIN_DELAY_TICKS = 1;
    private static final int MAX_DELAY_TICKS = 8;
    private static final Component TITLE = Component.text("Random Item");

    private final JavaPlugin plugin;
    private final GameManager gameManager;
    private final Map<UUID, AnimationSession> sessions = new HashMap<>();

    public SlotAnimation(JavaPlugin plugin, GameManager gameManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
    }

    public void start(Player player) {
        if (gameManager.getTargetMaterialCount() == 0) {
            player.sendMessage("[RandomItemSpeedrun] No target materials are available. Check excluded-materials.");
            return;
        }

        cancelExistingSession(player);
        gameManager.stopSession(player);

        AnimationHolder holder = new AnimationHolder(player.getUniqueId());
        Inventory inventory = Bukkit.createInventory(holder, INVENTORY_SIZE, TITLE);
        holder.setInventory(inventory);
        AnimationSession session = new AnimationSession(player.getUniqueId(), inventory, durationTicks());
        sessions.put(player.getUniqueId(), session);

        player.openInventory(inventory);
        tick(player, session, 0);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (isAnimationInventory(event.getView().getTopInventory().getHolder(false))) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (isAnimationInventory(event.getView().getTopInventory().getHolder(false))) {
            event.setCancelled(true);
        }
    }

    private void tick(Player player, AnimationSession session, int elapsedTicks) {
        if (!isCurrentSession(player, session)) {
            return;
        }

        Material material = randomMaterial();
        session.inventory().setItem(CENTER_SLOT, new ItemStack(material));
        playSpinSound(player, elapsedTicks, session.durationTicks());

        int nextDelay = nextDelay(elapsedTicks, session.durationTicks());
        int nextElapsedTicks = elapsedTicks + nextDelay;
        if (nextElapsedTicks >= session.durationTicks()) {
            session.task(scheduleLater(() -> finish(player, session, material), Math.max(1, session.durationTicks() - elapsedTicks)));
            return;
        }

        session.task(scheduleLater(() -> tick(player, session, nextElapsedTicks), nextDelay));
    }

    private void finish(Player player, AnimationSession session, Material finalMaterial) {
        if (!isCurrentSession(player, session)) {
            return;
        }

        session.inventory().setItem(CENTER_SLOT, new ItemStack(finalMaterial));
        playFinalSound(player);
        gameManager.startSession(player, finalMaterial);
        session.task(scheduleLater(() -> close(player, session), FINAL_DISPLAY_TICKS));
    }

    private void close(Player player, AnimationSession session) {
        if (!isCurrentSession(player, session)) {
            return;
        }

        sessions.remove(player.getUniqueId());
        if (player.isOnline()) {
            player.closeInventory();
        }
    }

    private void cancelExistingSession(Player player) {
        AnimationSession existingSession = sessions.remove(player.getUniqueId());
        if (existingSession != null) {
            existingSession.cancelTask();
        }
    }

    public boolean cancel(Player player) {
        AnimationSession existingSession = sessions.remove(player.getUniqueId());
        if (existingSession == null) {
            return false;
        }

        existingSession.cancelTask();
        if (isAnimationInventory(player.getOpenInventory().getTopInventory().getHolder(false))) {
            player.closeInventory();
        }
        return true;
    }

    public void cancelAll() {
        for (AnimationSession session : sessions.values()) {
            session.cancelTask();
            for (org.bukkit.entity.HumanEntity viewer : List.copyOf(session.inventory().getViewers())) {
                viewer.closeInventory();
            }
        }
        sessions.clear();
    }

    private boolean isCurrentSession(Player player, AnimationSession session) {
        return player.isOnline() && sessions.get(player.getUniqueId()) == session;
    }

    private boolean isAnimationInventory(InventoryHolder holder) {
        if (!(holder instanceof AnimationHolder animationHolder)) {
            return false;
        }

        return sessions.containsKey(animationHolder.playerId());
    }

    private BukkitTask scheduleLater(Runnable runnable, int delayTicks) {
        return Bukkit.getScheduler().runTaskLater(plugin, runnable, delayTicks);
    }

    private Material randomMaterial() {
        return gameManager.getRandomTargetMaterial();
    }

    private int durationTicks() {
        double seconds = plugin.getConfig().getDouble("animation-duration-seconds", 5.0D);
        return Math.max(1, (int) Math.round(seconds * 20.0D));
    }

    private int nextDelay(int elapsedTicks, int durationTicks) {
        double progress = Math.min(1.0D, Math.max(0.0D, (double) elapsedTicks / durationTicks));
        double easedProgress = progress * progress;
        return MIN_DELAY_TICKS + (int) Math.round((MAX_DELAY_TICKS - MIN_DELAY_TICKS) * easedProgress);
    }

    private void playSpinSound(Player player, int elapsedTicks, int durationTicks) {
        float progress = (float) Math.min(1.0D, Math.max(0.0D, (double) elapsedTicks / durationTicks));
        float pitch = 1.15F + (progress * 0.45F);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.45F, pitch);
    }

    private void playFinalSound(Player player) {
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.9F, 1.0F);
    }

    private static final class AnimationHolder implements InventoryHolder {

        private final UUID playerId;
        private Inventory inventory;

        private AnimationHolder(UUID playerId) {
            this.playerId = playerId;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        private UUID playerId() {
            return playerId;
        }

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }
    }

    private final class AnimationSession {

        private final UUID playerId;
        private final Inventory inventory;
        private final int durationTicks;
        private BukkitTask task;

        private AnimationSession(UUID playerId, Inventory inventory, int durationTicks) {
            this.playerId = playerId;
            this.inventory = inventory;
            this.durationTicks = durationTicks;
        }

        private UUID playerId() {
            return playerId;
        }

        private Inventory inventory() {
            return inventory;
        }

        private int durationTicks() {
            return durationTicks;
        }

        private void cancelTask() {
            if (task != null) {
                task.cancel();
            }
        }

        private void task(BukkitTask newTask) {
            cancelTask();
            task = newTask;
        }
    }
}
