package com.mrusername.silk.command;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;

public class XCommand implements BasicCommand {
    @Override
    public void execute(CommandSourceStack commandSourceStack, String[] args) {
        commandSourceStack.getSender()
                .sendRichMessage("<red>This command does nothing for comedic effect, you may as well ignore it");
        if (commandSourceStack.getExecutor() instanceof Player player) {
            if (Objects.equals(args[0], "add.item")) {
                var items = RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM);
                var item = items.get(NamespacedKey.minecraft(args[1]));
                if (item == null) {
                    return;
                }
                int amount = Integer.parseInt(args[2]);
                player.getInventory().addItem(item.createItemStack(amount));
            }
            if (Objects.equals(args[0], "add.xp")) {
                int amount = Integer.parseInt(args[1]);
                player.giveExpLevels(amount);
            }
            if (Objects.equals(args[0], "break")) {
                Block block = player.getTargetBlockExact(64);
                if (block != null && block.getType() != Material.AIR) {
                    int maxRadius = 256;
                    Material targetType = block.getType();
                    Queue<Block> queue = new LinkedList<>();
                    queue.add(block);
                    Set<Location> visited = new HashSet<>();
                    visited.add(block.getLocation());
                    int[] dx = { 0, 0, 0, 0, -1, 1 };
                    int[] dy = { -1, 1, 0, 0, 0, 0 };
                    int[] dz = { 0, 0, -1, 1, 0, 0 };
                    int blockCount = 0;
                    int maxBlocks = 1000;
                    while (!queue.isEmpty() && blockCount < maxBlocks) {
                        Block currentBlock = queue.poll();
                        currentBlock.breakNaturally();
                        blockCount++;
                        for (int i = 0; i < 6; i++) {
                            Block adjacentBlock = currentBlock.getRelative(dx[i], dy[i], dz[i]);
                            if (adjacentBlock.getLocation().distanceSquared(block.getLocation()) <= maxRadius * maxRadius
                                    && adjacentBlock.getType() == targetType
                                    && !visited.contains(adjacentBlock.getLocation())) {
                                visited.add(adjacentBlock.getLocation());
                                queue.add(adjacentBlock);
                            }
                        }
                    }
                }
            }
        }
    }
}
