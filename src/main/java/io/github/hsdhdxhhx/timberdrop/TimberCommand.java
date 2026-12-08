package io.github.hsdhdxhhx.timberdrop;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TimberCommand implements CommandExecutor, TabCompleter {

    private final TimberDropPlugin plugin;

    public TimberCommand(TimberDropPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        TimberConfig config = plugin.getTimberConfig();

        if (args.length != 1) {
            sender.sendMessage(config.msgUsage());
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "toggle" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(config.msgPlayerOnly());
                    return true;
                }
                if (!player.hasPermission("timberdrop.use")) {
                    player.sendMessage(config.msgNoPermission());
                    return true;
                }
                boolean enabled = plugin.togglePlayer(player.getUniqueId());
                player.sendMessage(enabled ? config.msgEnabled() : config.msgDisabled());
            }
            case "reload" -> {
                if (!sender.hasPermission("timberdrop.admin")) {
                    sender.sendMessage(config.msgNoPermission());
                    return true;
                }
                plugin.reloadTimberConfig();
                sender.sendMessage(plugin.getTimberConfig().msgReloaded());
            }
            default -> sender.sendMessage(config.msgUsage());
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> completions = new ArrayList<>();
        if (sender instanceof Player && sender.hasPermission("timberdrop.use") && "toggle".startsWith(prefix)) {
            completions.add("toggle");
        }
        if (sender.hasPermission("timberdrop.admin") && "reload".startsWith(prefix)) {
            completions.add("reload");
        }
        return completions;
    }
}
