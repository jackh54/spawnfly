package com.pandascript.spawnfly;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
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
    private ScheduledTask safetyTask;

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
        FoliaTasks.runGlobalDelayed(this, 1L, () -> {
            region.load(getConfig());
            flyManager.updateAllPlayers();
        });
        startSafetyTask();
        getLogger().info("SpawnFly enabled by PandaScript.");
    }

    @Override
    public void onDisable() {
        stopSafetyTask();
        if (flyManager != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.hasPermission(getConfig().getString("permissions.bypass", "spawnfly.bypass"))) {
                    FoliaTasks.runForPlayer(this, player, () -> {
                        if (player.isFlying()) {
                            player.setFlying(false);
                        }
                        if (player.getAllowFlight()) {
                            player.setAllowFlight(false);
                        }
                    });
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
        startSafetyTask();
    }

    public FlyManager getFlyManager() {
        return flyManager;
    }

    private void startSafetyTask() {
        stopSafetyTask();
        long interval = getConfig().getLong("settings.check-interval-ticks", 20L);
        if (interval <= 0L) {
            return;
        }
        safetyTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(this, task -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                FoliaTasks.runForPlayer(this, player, () -> flyManager.updateFlight(player));
            }
        }, interval, interval);
    }

    private void stopSafetyTask() {
        if (safetyTask != null) {
            safetyTask.cancel();
            safetyTask = null;
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJoin(PlayerJoinEvent event) {
        FoliaTasks.runForPlayer(this, event.getPlayer(), () -> flyManager.updateFlight(event.getPlayer()));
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
        FoliaTasks.runDelayedForPlayer(this, event.getPlayer(), 1L, () -> flyManager.updateFlight(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        FoliaTasks.runForPlayer(this, event.getPlayer(), () -> flyManager.updateFlight(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRespawn(PlayerRespawnEvent event) {
        FoliaTasks.runDelayedForPlayer(this, event.getPlayer(), 1L, () -> flyManager.updateFlight(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        FoliaTasks.runForPlayer(this, event.getPlayer(), () -> flyManager.updateFlight(event.getPlayer()));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        if (event.isFlying() && !flyManager.canFly(event.getPlayer())) {
            event.setCancelled(true);
            flyManager.updateFlight(event.getPlayer());
        }
    }
}
