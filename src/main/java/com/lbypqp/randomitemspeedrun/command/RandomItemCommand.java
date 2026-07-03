package com.lbypqp.randomitemspeedrun.command;

import com.lbypqp.randomitemspeedrun.animation.SlotAnimation;
import com.lbypqp.randomitemspeedrun.game.GameManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

public final class RandomItemCommand implements TabExecutor {

    private static final String PREFIX = "[RandomItemSpeedrun] ";
    private static final List<String> SUBCOMMANDS = List.of("start", "stop", "reroll", "status");

    private final SlotAnimation slotAnimation;
    private final GameManager gameManager;

    public RandomItemCommand(SlotAnimation slotAnimation, GameManager gameManager) {
        this.slotAnimation = slotAnimation;
        this.gameManager = gameManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender, label);
            return true;
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        switch (subcommand) {
            case "start" -> start(sender);
            case "stop" -> stop(sender);
            case "reroll" -> sender.sendMessage(PREFIX + "Reroll command received. Game logic is not implemented yet.");
            case "status" -> status(sender);
            default -> {
                sender.sendMessage(PREFIX + "Unknown subcommand: " + args[0]);
                sendUsage(sender, label);
            }
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> completions = new ArrayList<>();
        for (String subcommand : SUBCOMMANDS) {
            if (subcommand.startsWith(prefix)) {
                completions.add(subcommand);
            }
        }
        return completions;
    }

    private void sendUsage(CommandSender sender, String label) {
        sender.sendMessage(PREFIX + "Usage: /" + label + " <start|stop|reroll|status>");
    }

    private void start(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PREFIX + "Only players can start the slot animation.");
            return;
        }

        slotAnimation.start(player);
    }

    private void stop(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            slotAnimation.cancelAll();
            gameManager.stopAllSessions();
            sender.sendMessage(PREFIX + "Stopped all active sessions.");
            return;
        }

        boolean stoppedAnimation = slotAnimation.cancel(player);
        boolean stoppedSession = gameManager.stopSession(player);
        if (stoppedAnimation || stoppedSession) {
            player.sendMessage(PREFIX + "Stopped your active session.");
            return;
        }

        player.sendMessage(PREFIX + "No active session to stop.");
    }

    private void status(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PREFIX + "Active sessions: " + gameManager.getActiveSessionCount());
            return;
        }

        player.sendMessage(PREFIX + gameManager.getStatusMessage(player));
    }
}
