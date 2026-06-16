package com.pandascript.spawnfly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public final class SpawnFlyCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("setcorner1", "setcorner2", "reload", "info");

    private final SpawnFly plugin;
    private final SpawnRegion region;
    private String adminPermission;
    private String prefix;
    private String noPermissionMessage;
    private String playersOnlyMessage;
    private String usageMessage;
    private String corner1Message;
    private String corner2Message;
    private String reloadMessage;
    private String regionNotConfiguredMessage;
    private String regionInfoMessage;
    private String scheduleFailedMessage;

    public SpawnFlyCommand(SpawnFly plugin, SpawnRegion region) {
        this.plugin = plugin;
        this.region = region;
    }

    public void reloadMessages(FileConfiguration config) {
        adminPermission = config.getString("permissions.admin", "spawnfly.admin");
        prefix = config.getString("messages.prefix", "");
        noPermissionMessage = config.getString("messages.no-permission", "&cYou do not have permission.");
        playersOnlyMessage = config.getString("messages.players-only", "&cOnly players can run this command.");
        usageMessage = config.getString("messages.usage", "&eUsage: /spawnfly <setcorner1|setcorner2|reload|info>");
        corner1Message = config.getString("messages.corner1-set", "&aCorner 1 saved.");
        corner2Message = config.getString("messages.corner2-set", "&aCorner 2 saved.");
        reloadMessage = config.getString("messages.reload-success", "&aConfiguration reloaded.");
        regionNotConfiguredMessage = config.getString("messages.region-not-configured", "&cRegion is not fully configured yet.");
        regionInfoMessage = config.getString("messages.region-info", "&eWorld: &f%world% &7| &eCorner 1: &f%corner1% &7| &eCorner 2: &f%corner2%");
        scheduleFailedMessage = config.getString("messages.schedule-failed", "&cCould not complete action. Please try again.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(adminPermission)) {
            send(sender, noPermissionMessage);
            return true;
        }
        if (args.length != 1) {
            send(sender, usageMessage);
            return true;
        }
        String subcommand = args[0].toLowerCase(Locale.ROOT);
        switch (subcommand) {
            case "setcorner1", "setcorner2" -> {
                if (!(sender instanceof Player player)) {
                    send(sender, playersOnlyMessage);
                    return true;
                }
                String cornerKey = subcommand.equals("setcorner1") ? "corner1" : "corner2";
                String successMessage = subcommand.equals("setcorner1") ? corner1Message : corner2Message;
                FoliaTasks.runForPlayer(plugin, player, () -> {
                    region.saveCorner(cornerKey, player.getLocation());
                    send(player, successMessage);
                    plugin.getFlyManager().updateFlight(player);
                }, () -> send(player, scheduleFailedMessage));
            }
            case "reload" -> {
                plugin.reloadPlugin();
                send(sender, reloadMessage);
            }
            case "info" -> {
                if (!region.isConfigured()) {
                    send(sender, regionNotConfiguredMessage);
                    return true;
                }
                String message = regionInfoMessage
                        .replace("%world%", region.getWorldName())
                        .replace("%corner1%", region.formatCorner(region.getCorner1()))
                        .replace("%corner2%", region.formatCorner(region.getCorner2()));
                send(sender, message);
            }
            default -> send(sender, usageMessage);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !sender.hasPermission(adminPermission)) {
            return Collections.emptyList();
        }
        String input = args[0].toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String subcommand : SUBCOMMANDS) {
            if (subcommand.startsWith(input)) {
                matches.add(subcommand);
            }
        }
        return matches;
    }

    private void send(CommandSender sender, String message) {
        sender.sendMessage(SpawnRegion.colorize(prefix + message));
    }
}
