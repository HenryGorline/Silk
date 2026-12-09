package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.module.GameModule;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class ShulkerPackingModule extends GameModule {
    public ShulkerPackingModule(JavaPlugin plugin) {
        super("ShulkerPacking", 
                "Right-click a chest with shulker shells in both hands while sneaking to convert it to a shulker box with the same inventory",
                plugin);
    }
    @Override
    public void onEnable() {
        this.registerEvent(PlayerInteractEvent.class, this::onPlayerInteract);
    }
    @Override
    public void onDisable() {
        this.unregisterEvents();
    }
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null || clickedBlock.getType() != Material.CHEST) {
            return;
        }

        if (!event.getPlayer().isSneaking()) {
            return;
        }

        ItemStack mainHand = event.getPlayer().getInventory().getItemInMainHand();
        ItemStack offHand = event.getPlayer().getInventory().getItemInOffHand();

        if (mainHand.getType() != Material.SHULKER_SHELL || offHand.getType() != Material.SHULKER_SHELL) {
            return;
        }
        event.setCancelled(true);

        Chest chest = (Chest) clickedBlock.getState();
        Inventory chestInventory = chest.getInventory();

        ItemStack shulkerBox = new ItemStack(Material.SHULKER_BOX, 1);
        BlockStateMeta meta = (BlockStateMeta) shulkerBox.getItemMeta();
        if (meta == null) {
            return;
        }

        org.bukkit.block.ShulkerBox shulkerBoxState = (org.bukkit.block.ShulkerBox) meta.getBlockState();
        Inventory shulkerInventory = shulkerBoxState.getInventory();

        for (int i = 0; i < chestInventory.getSize(); i++) {
            ItemStack item = chestInventory.getItem(i);
            if (item != null) {
                shulkerInventory.setItem(i, item.clone());
            }
        }

        shulkerBoxState.update();
        meta.setBlockState(shulkerBoxState);
        shulkerBox.setItemMeta(meta);

        clickedBlock.setType(Material.AIR);
        if (event.getPlayer().getGameMode() != org.bukkit.GameMode.CREATIVE) {
            mainHand.setAmount(mainHand.getAmount() - 1);
            offHand.setAmount(offHand.getAmount() - 1);
        }

        clickedBlock.getWorld().dropItemNaturally(clickedBlock.getLocation().add(0.5, 0.5, 0.5), shulkerBox);

        clickedBlock.getWorld().playSound(clickedBlock.getLocation(), Sound.BLOCK_SHULKER_BOX_OPEN, 1.0f, 1.0f);
    }
}
