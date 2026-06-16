package com.pandascript.spawnfly;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class FoliaTasks {

    private FoliaTasks() {
    }

    public static boolean runForPlayer(JavaPlugin plugin, Player player, Runnable action) {
        return runForPlayer(plugin, player, action, null);
    }

    public static boolean runForPlayer(JavaPlugin plugin, Player player, Runnable action, Runnable onRetired) {
        if (!player.isOnline()) {
            notifyRetired(onRetired);
            return false;
        }
        ScheduledTask task = player.getScheduler().run(plugin, scheduledTask -> action.run(), onRetired);
        if (task == null) {
            notifyRetired(onRetired);
            return false;
        }
        return true;
    }

    public static boolean runDelayedForPlayer(JavaPlugin plugin, Player player, long delayTicks, Runnable action) {
        return runDelayedForPlayer(plugin, player, delayTicks, action, null);
    }

    public static boolean runDelayedForPlayer(
            JavaPlugin plugin, Player player, long delayTicks, Runnable action, Runnable onRetired) {
        if (!player.isOnline()) {
            notifyRetired(onRetired);
            return false;
        }
        ScheduledTask task = player.getScheduler().runDelayed(
                plugin, scheduledTask -> action.run(), onRetired, delayTicks);
        if (task == null) {
            notifyRetired(onRetired);
            return false;
        }
        return true;
    }

    public static void runGlobal(JavaPlugin plugin, Runnable action) {
        Bukkit.getGlobalRegionScheduler().run(plugin, task -> action.run());
    }

    public static void runGlobalDelayed(JavaPlugin plugin, long delayTicks, Runnable action) {
        Bukkit.getGlobalRegionScheduler().runDelayed(plugin, task -> action.run(), delayTicks);
    }

    private static void notifyRetired(Runnable onRetired) {
        if (onRetired != null) {
            onRetired.run();
        }
    }
}
