package io.github.hsdhdxhhx.timberdrop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public final class TreeFellerListener implements Listener {

    private static final EnumSet<Material> AXES = EnumSet.of(
            Material.WOODEN_AXE,
            Material.STONE_AXE,
            Material.IRON_AXE,
            Material.GOLDEN_AXE,
            Material.DIAMOND_AXE,
            Material.NETHERITE_AXE
    );

    private final TimberDropPlugin plugin;

    public TreeFellerListener(TimberDropPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        TimberConfig config = plugin.getTimberConfig();

        if (config.ignoreCreative() && player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        if (!player.hasPermission("timberdrop.use")) {
            return;
        }
        if (!plugin.isTimberEnabledFor(player.getUniqueId())) {
            return;
        }
        if (config.requireSneak() && !player.isSneaking()) {
            return;
        }
        if (config.disableWhileSneaking() && player.isSneaking()) {
            return;
        }

        Block origin = event.getBlock();
        Material logType = origin.getType();
        if (!isNaturalLog(logType)) {
            return;
        }

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (config.requireAxe() && !isAxe(tool.getType())) {
            return;
        }

        List<Block> connectedLogs = collectConnectedLogs(origin, logType, config.maxLogs());
        if (connectedLogs.size() <= 1) {
            return;
        }

        if (config.minLeaves() > 0 && !hasEnoughNaturalLeaves(connectedLogs, origin.getY(), config.minLeaves())) {
            return;
        }

        // Remove the origin block; vanilla handles breaking it and applying 1 durability damage.
        List<Block> extraLogs = new ArrayList<>(connectedLogs.size() - 1);
        for (Block block : connectedLogs) {
            if (!block.equals(origin)) {
                extraLogs.add(block);
            }
        }
        extraLogs.sort(Comparator.comparingInt(Block::getY));

        fellLogs(player, tool, extraLogs, config.allowToolBreak());
    }

    private boolean isNaturalLog(Material material) {
        if (!Tag.LOGS.isTagged(material)) {
            return false;
        }
        String name = material.name();
        return !name.startsWith("STRIPPED_")
                && !name.endsWith("_WOOD")
                && !name.endsWith("_HYPHAE");
    }

    private boolean isAxe(Material material) {
        return AXES.contains(material);
    }

    private List<Block> collectConnectedLogs(Block origin, Material logType, int maxLogs) {
        List<Block> collected = new ArrayList<>();
        Set<Block> visited = new HashSet<>();
        Queue<Block> queue = new ArrayDeque<>();

        int minY = origin.getY();
        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && collected.size() < maxLogs) {
            Block current = queue.poll();
            collected.add(current);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        Block neighbor = current.getRelative(dx, dy, dz);
                        if (neighbor.getY() < minY) {
                            continue;
                        }
                        if (neighbor.getType() == logType && visited.add(neighbor)) {
                            queue.add(neighbor);
                        }
                    }
                }
            }
        }
        return collected;
    }

    private boolean hasEnoughNaturalLeaves(List<Block> logs, int originY, int minLeaves) {
        Set<Block> naturalLeaves = new HashSet<>();

        for (Block log : logs) {
            if (log.getY() <= originY) {
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        Block neighbor = log.getRelative(dx, dy, dz);
                        if (neighbor.getBlockData() instanceof Leaves leaves && !leaves.isPersistent()) {
                            naturalLeaves.add(neighbor);
                            if (naturalLeaves.size() >= minLeaves) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    private void fellLogs(Player player, ItemStack tool, List<Block> extraLogs, boolean allowToolBreak) {
        boolean applyDurability = player.getGameMode() != GameMode.CREATIVE
                && tool.getType().getMaxDurability() > 0;

        ItemMeta meta = applyDurability ? tool.getItemMeta() : null;
        Damageable damageable = (meta instanceof Damageable d && !meta.isUnbreakable()) ? d : null;
        int maxDurability = tool.getType().getMaxDurability();
        int unbreakingLevel = damageable != null ? tool.getEnchantmentLevel(Enchantment.UNBREAKING) : 0;
        int currentDamage = damageable != null ? damageable.getDamage() : 0;
        boolean toolBroken = false;

        for (Block log : extraLogs) {
            if (damageable != null) {
                int remaining = maxDurability - currentDamage;
                // Reserve 1 durability for the origin block vanilla will damage right after this event.
                if (!allowToolBreak && remaining <= 2) {
                    break;
                }
                if (remaining <= 0) {
                    break;
                }
            }

            log.breakNaturally(tool);

            if (damageable != null) {
                if (shouldConsumeDurability(unbreakingLevel)) {
                    currentDamage++;
                    if (currentDamage >= maxDurability) {
                        if (allowToolBreak) {
                            toolBroken = true;
                            break;
                        } else {
                            currentDamage = maxDurability - 1;
                            break;
                        }
                    }
                }
            }
        }

        if (damageable != null) {
            if (toolBroken) {
                player.getInventory().setItemInMainHand(null);
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0f, 1.0f);
            } else {
                damageable.setDamage(currentDamage);
                tool.setItemMeta(meta);
            }
        }
    }

    private boolean shouldConsumeDurability(int unbreakingLevel) {
        if (unbreakingLevel <= 0) {
            return true;
        }
        return ThreadLocalRandom.current().nextInt(unbreakingLevel + 1) == 0;
    }
}
