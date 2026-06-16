package com.pandascript.spawnfly;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public final class SpawnRegion {

    private final SpawnFly plugin;
    private String worldName;
    private Location corner1;
    private Location corner2;
    private boolean configured;

    public SpawnRegion(SpawnFly plugin) {
        this.plugin = plugin;
    }

    public void load(FileConfiguration config) {
        configured = config.getBoolean("region.configured", false);
        worldName = config.getString("region.world");
        corner1 = null;
        corner2 = null;
        if (!configured || worldName == null || worldName.isEmpty()) {
            return;
        }
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            plugin.getLogger().warning("Configured world '" + worldName + "' is not loaded.");
            return;
        }
        if (!config.contains("region.corner1") || !config.contains("region.corner2")) {
            configured = false;
            return;
        }
        corner1 = readCorner(config, world, "region.corner1");
        corner2 = readCorner(config, world, "region.corner2");
        if (corner1 == null || corner2 == null) {
            configured = false;
            corner1 = null;
            corner2 = null;
            return;
        }
        plugin.getLogger().info("SpawnFly region loaded for world '" + worldName + "'.");
    }

    public void saveCorner(String key, Location location) {
        FileConfiguration config = plugin.getConfig();
        worldName = location.getWorld().getName();
        config.set("region.world", worldName);
        config.set("region." + key + ".x", location.getX());
        config.set("region." + key + ".y", location.getY());
        config.set("region." + key + ".z", location.getZ());
        if ("corner1".equals(key)) {
            corner1 = location.clone();
        } else {
            corner2 = location.clone();
        }
        if (corner1 != null && corner2 != null) {
            configured = true;
            config.set("region.configured", true);
        }
        plugin.saveConfig();
    }

    public boolean isConfigured() {
        return configured && worldName != null && corner1 != null && corner2 != null;
    }

    public boolean isInWorld(Player player) {
        return worldName != null && player.getWorld().getName().equalsIgnoreCase(worldName);
    }

    public boolean isInRegion(Player player) {
        if (!isConfigured() || !isInWorld(player)) {
            return false;
        }
        double xMin = Math.min(corner1.getX(), corner2.getX());
        double xMax = Math.max(corner1.getX(), corner2.getX());
        double yMin = Math.min(corner1.getY(), corner2.getY());
        double yMax = Math.max(corner1.getY(), corner2.getY());
        double zMin = Math.min(corner1.getZ(), corner2.getZ());
        double zMax = Math.max(corner1.getZ(), corner2.getZ());
        Location location = player.getLocation();
        return location.getX() >= xMin && location.getX() <= xMax
                && location.getY() >= yMin && location.getY() <= yMax
                && location.getZ() >= zMin && location.getZ() <= zMax;
    }

    public String getWorldName() {
        return worldName;
    }

    public String formatCorner(Location location) {
        if (location == null) {
            return "not set";
        }
        return String.format("%.1f, %.1f, %.1f", location.getX(), location.getY(), location.getZ());
    }

    public Location getCorner1() {
        return corner1;
    }

    public Location getCorner2() {
        return corner2;
    }

    private Location readCorner(FileConfiguration config, World world, String path) {
        if (!config.isSet(path + ".x") || !config.isSet(path + ".y") || !config.isSet(path + ".z")) {
            return null;
        }
        return new Location(
                world,
                config.getDouble(path + ".x"),
                config.getDouble(path + ".y"),
                config.getDouble(path + ".z"));
    }

    public static String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
