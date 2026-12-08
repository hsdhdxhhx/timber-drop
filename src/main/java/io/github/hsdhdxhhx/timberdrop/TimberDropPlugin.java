package io.github.hsdhdxhhx.timberdrop;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class TimberDropPlugin extends JavaPlugin {

    private final Set<UUID> disabledPlayers = new HashSet<>();
    private TimberConfig timberConfig;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadTimberConfig();

        getServer().getPluginManager().registerEvents(new TreeFellerListener(this), this);

        TimberCommand commandExecutor = new TimberCommand(this);
        PluginCommand timberCommand = Objects.requireNonNull(getCommand("timber"), "Command 'timber' not defined in plugin.yml");
        timberCommand.setExecutor(commandExecutor);
        timberCommand.setTabCompleter(commandExecutor);
    }

    public void reloadTimberConfig() {
        reloadConfig();
        this.timberConfig = TimberConfig.fromConfig(getConfig());
    }

    public TimberConfig getTimberConfig() {
        return timberConfig;
    }

    public boolean isTimberEnabledFor(UUID playerId) {
        return !disabledPlayers.contains(playerId);
    }

    public boolean togglePlayer(UUID playerId) {
        if (disabledPlayers.contains(playerId)) {
            disabledPlayers.remove(playerId);
            return true;
        }
        disabledPlayers.add(playerId);
        return false;
    }
}
