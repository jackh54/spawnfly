package com.pandascript.spawnfly;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class FoliaTasks {

    private FoliaTasks() {
    }

    public static void runForPlayer(JavaPlugin plugin, Player player, Runnable action) {
        if (!player.isOnline()) {
            return;
        }
        player.getScheduler().run(plugin, task -> action.run(), null);
    }

    public static void runDelayedForPlayer(JavaPlugin plugin, Player player, long delayTicks, Runnable action) {
        if (!player.isOnline()) {
            return;
        }
        player.getScheduler().runDelayed(plugin, task -> action.run(), null, delayTicks);
    }

    public static void runGlobal(JavaPlugin plugin, Runnable action) {
        Bukkit.getGlobalRegionScheduler().run(plugin, task -> action.run());
    }

    public static void runGlobalDelayed(JavaPlugin plugin, long delayTicks, Runnable action) {
        Bukkit.getGlobalRegionScheduler().runDelayed(plugin, task -> action.run(), delayTicks);
    }
}
