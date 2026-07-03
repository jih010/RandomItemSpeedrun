package com.lbypqp.randomitemspeedrun;

import com.lbypqp.randomitemspeedrun.animation.SlotAnimation;
import com.lbypqp.randomitemspeedrun.command.RandomItemCommand;
import com.lbypqp.randomitemspeedrun.game.GameManager;
import com.lbypqp.randomitemspeedrun.listener.GameListener;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class RandomItemSpeedrunPlugin extends JavaPlugin {

    private GameManager gameManager;
    private SlotAnimation slotAnimation;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!registerCommands()) {
            return;
        }
        getLogger().info("RandomItemSpeedrun enabled.");
    }

    @Override
    public void onDisable() {
        if (slotAnimation != null) {
            slotAnimation.cancelAll();
        }
        if (gameManager != null) {
            gameManager.shutdown();
        }
    }

    private boolean registerCommands() {
        gameManager = new GameManager(this);
        slotAnimation = new SlotAnimation(this, gameManager);
        getServer().getPluginManager().registerEvents(slotAnimation, this);
        getServer().getPluginManager().registerEvents(new GameListener(this, gameManager), this);

        PluginCommand randomItemCommand = getCommand("randomitem");
        if (randomItemCommand == null) {
            getLogger().severe("Command 'randomitem' is missing from plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return false;
        }

        RandomItemCommand executor = new RandomItemCommand(slotAnimation, gameManager);
        randomItemCommand.setExecutor(executor);
        randomItemCommand.setTabCompleter(executor);
        return true;
    }
}
