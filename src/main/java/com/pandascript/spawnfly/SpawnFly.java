package com.pandascript.spawnfly;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class SpawnFly extends JavaPlugin implements Listener {

    private SpawnRegion region;
    private FlyManager flyManager;
    private SpawnFlyCommand spawnFlyCommand;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        region = new SpawnRegion(this);
        flyManager = new FlyManager(this, region);
        spawnFlyCommand = new SpawnFlyCommand(this, region);
        reloadPlugin();
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("spawnfly") != null) {
            getCommand("spawnfly").setExecutor(spawnFlyCommand);
            getCommand("spawnfly").setTabCompleter(spawnFlyCommand);
        } else {
            getLogger().severe("Command 'spawnfly' is missing from plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        Bukkit.getGlobalRegionScheduler().runDelayed(this, task -> {
            region.load(getConfig());
            flyManager.updateAllPlayers();
        }, 1L);
        startSafetyTask();
        getLogger().info("SpawnFly enabled by PandaScript.");
    }

    @Override
    public void onDisable() {
        if (flyManager != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.hasPermission(getConfig().getString("permissions.bypass", "spawnfly.bypass"))) {
                    player.getScheduler().run(this, task -> {
                        if (player.isFlying()) {
                            player.setFlying(false);
                        }
                        if (player.getAllowFlight()) {
                            player.setAllowFlight(false);
                        }
                    }, null);
                }
            }
        }
    }

    public void reloadPlugin() {
        reloadConfig();
        flyManager.reload(getConfig());
        spawnFlyCommand.reloadMessages(getConfig());
        region.load(getConfig());
        flyManager.updateAllPlayers();
    }

    public FlyManager getFlyManager() {
        return flyManager;
    }

    private void startSafetyTask() {
        long interval = getConfig().getLong("settings.check-interval-ticks", 20L);
        if (interval <= 0L) {
            return;
        }
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(this, task -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.getScheduler().run(this, scheduledTask -> flyManager.updateFlight(player), null);
            }
        }, interval, interval);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJoin(PlayerJoinEvent event) {
        flyManager.updateFlight(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (player.isFlying()) {
            player.setFlying(false);
        }
        if (player.getAllowFlight() && !player.hasPermission(getConfig().getString("permissions.bypass", "spawnfly.bypass"))) {
            player.setAllowFlight(false);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event.getFrom().getWorld() == event.getTo().getWorld()
                && event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockY() == event.getTo().getBlockY()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }
        flyManager.updateFlight(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        event.getPlayer().getScheduler().run(this, task -> flyManager.updateFlight(event.getPlayer()), null);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        flyManager.updateFlight(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRespawn(PlayerRespawnEvent event) {
        event.getPlayer().getScheduler().runDelayed(this, task -> flyManager.updateFlight(event.getPlayer()), null, 1L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        event.getPlayer().getScheduler().run(this, task -> flyManager.updateFlight(event.getPlayer()), null);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        if (event.isFlying() && !flyManager.canFly(event.getPlayer())) {
            event.setCancelled(true);
            flyManager.updateFlight(event.getPlayer());
        }
    }
}
