package com.pandascript.spawnfly;

import java.util.EnumSet;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public final class FlyManager {

    private final SpawnFly plugin;
    private final SpawnRegion region;
    private String flyPermission;
    private String bypassPermission;
    private String worldBypassPermission;
    private Set<GameMode> ignoredGamemodes;

    public FlyManager(SpawnFly plugin, SpawnRegion region) {
        this.plugin = plugin;
        this.region = region;
        this.ignoredGamemodes = EnumSet.noneOf(GameMode.class);
    }

    public void reload(FileConfiguration config) {
        flyPermission = config.getString("permissions.fly", "spawnfly.fly");
        bypassPermission = config.getString("permissions.bypass", "spawnfly.bypass");
        worldBypassPermission = config.getString("permissions.world-bypass", "spawnfly.flybypass");
        ignoredGamemodes = EnumSet.noneOf(GameMode.class);
        for (String value : config.getStringList("settings.ignored-gamemodes")) {
            try {
                ignoredGamemodes.add(GameMode.valueOf(value.trim().toUpperCase()));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Invalid gamemode in config: " + value);
            }
        }
    }

    public boolean canFly(Player player) {
        if (!player.isOnline() || ignoredGamemodes.contains(player.getGameMode())) {
            return false;
        }
        return shouldAllowFlight(player);
    }

    public void updateFlight(Player player) {
        if (!player.isOnline()) {
            return;
        }
        if (ignoredGamemodes.contains(player.getGameMode())) {
            return;
        }
        if (shouldAllowFlight(player)) {
            if (!player.getAllowFlight()) {
                player.setAllowFlight(true);
            }
            return;
        }
        revokeFlight(player);
    }

    public void updateAllPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getScheduler().run(plugin, task -> updateFlight(player), null);
        }
    }

    private void revokeFlight(Player player) {
        if (player.isFlying()) {
            player.setFlying(false);
        }
        if (player.getAllowFlight()) {
            player.setAllowFlight(false);
        }
    }

    private boolean shouldAllowFlight(Player player) {
        if (player.hasPermission(bypassPermission)) {
            return true;
        }
        if (player.hasPermission(worldBypassPermission) && region.isInWorld(player)) {
            return true;
        }
        return player.hasPermission(flyPermission) && region.isInRegion(player);
    }
}
