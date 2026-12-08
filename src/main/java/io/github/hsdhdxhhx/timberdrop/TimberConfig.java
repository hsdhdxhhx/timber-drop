package io.github.hsdhdxhhx.timberdrop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;

public record TimberConfig(
        boolean requireAxe,
        boolean requireSneak,
        boolean disableWhileSneaking,
        boolean ignoreCreative,
        int maxLogs,
        int minLeaves,
        boolean allowToolBreak,
        Component msgEnabled,
        Component msgDisabled,
        Component msgReloaded,
        Component msgNoPermission,
        Component msgPlayerOnly,
        Component msgUsage
) {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    public static TimberConfig fromConfig(FileConfiguration config) {
        return new TimberConfig(
                config.getBoolean("require-axe", true),
                config.getBoolean("require-sneak", false),
                config.getBoolean("disable-while-sneaking", true),
                config.getBoolean("ignore-creative", true),
                Math.max(1, config.getInt("max-logs", 128)),
                Math.max(0, config.getInt("min-leaves", 3)),
                config.getBoolean("allow-tool-break", false),
                color(config.getString("messages.enabled", "&aTimberDrop enabled.")),
                color(config.getString("messages.disabled", "&eTimberDrop disabled.")),
                color(config.getString("messages.reloaded", "&aTimberDrop configuration reloaded.")),
                color(config.getString("messages.no-permission", "&cYou do not have permission to use this command.")),
                color(config.getString("messages.player-only", "&cOnly players can toggle TimberDrop.")),
                color(config.getString("messages.usage", "&eUsage: /timber <toggle|reload>"))
        );
    }

    private static Component color(String text) {
        return LEGACY.deserialize(text == null ? "" : text);
    }
}
