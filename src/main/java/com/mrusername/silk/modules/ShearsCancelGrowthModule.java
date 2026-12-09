package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;

import com.mrusername.silkapi.module.GameModule;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class ShearsCancelGrowthModule extends GameModule {

    public ShearsCancelGrowthModule(JavaPlugin plugin) {
        super("ShearsCancelGrowth",
                "Right clicking a growable plant with shears will prevent it from growing past its current stage, thereby extending weeping and twisting vines functionality to other blocks.",
                plugin);
    }
    @Override
    public void onEnable() {
        registerEvent(BlockGrowEvent.class, this::onGrow);
        registerEvent(BlockBreakEvent.class, this::onDestroy);
        registerEvent(PlayerInteractEvent.class, this::onShear);
    }
    @Override
    public void onDisable() {
        this.unregisterEvents();
    }
    @EventHandler
    public void onGrow(BlockGrowEvent event) {
        Block block = event.getBlock();
        if (isGrowthCancelled(block)) {
            event.setCancelled(true);
        }
    }
    @EventHandler
    public void onDestroy(BlockBreakEvent event){
        Block block = event.getBlock();
        if (isGrowthCancelled(block)) {
            block.getChunk().getPersistentDataContainer().remove(
                    new NamespacedKey(plugin, "no_grow_" + block.getX() + "_" + block.getY() + "_" + block.getZ()));
        }
    }
    private boolean isGrowthCancelled(Block block) {
        return block.getChunk().getPersistentDataContainer().has(
                new NamespacedKey(plugin, "no_grow_" + block.getX() + "_" + block.getY() + "_" + block.getZ()),
                PersistentDataType.BYTE);
    }

    @EventHandler
    public void onShear(PlayerInteractEvent event) {
        if (event.getHand() == null || event.getItem() == null || event.getItem().getType() != Material.SHEARS 
                || event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        Block targetBlock = event.getClickedBlock();
        if (!(targetBlock.getBlockData() instanceof Ageable)) {
            return;
        }
        if(targetBlock.getBlockData().getMaterial() == Material.CAVE_VINES||targetBlock.getBlockData().getMaterial() == Material.WEEPING_VINES||targetBlock.getBlockData().getMaterial() == Material.TWISTING_VINES||targetBlock.getBlockData().getMaterial() == Material.KELP){
            return;
        }
        if (isGrowthCancelled(targetBlock)) {
            return;
        }
        NamespacedKey blockKey = new NamespacedKey(plugin,
                "no_grow_" + targetBlock.getX() + "_" + targetBlock.getY() + "_" + targetBlock.getZ());
        targetBlock.getChunk().getPersistentDataContainer().set(blockKey, PersistentDataType.BYTE, (byte) 1);
        event.getPlayer().getWorld().playSound(targetBlock.getLocation(), Sound.ITEM_SHEARS_SNIP, 1, 1);
        event.getPlayer().swingHand(EquipmentSlot.HAND);
    }
}
