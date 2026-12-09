package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.Commons;
import com.mrusername.silkapi.module.GameModule;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class BoneMealSugarcaneModule extends GameModule {
    public BoneMealSugarcaneModule(JavaPlugin plugin) {
        super("BoneMealSugarcane",  "This module allows sugarcane to be bone-mealed to extend its height, just as it can in bedrock. The height caps at three blocks.",plugin);
    }
    @Override
    public void onEnable() {
        this.registerEvent(PlayerInteractEvent.class, this::onBoneMeal);
    }
    @Override
    public void onDisable() {
        this.unregisterEvents();
    }
    @EventHandler
    public void onBoneMeal(PlayerInteractEvent event){
        Block block = event.getClickedBlock();
        if(block != null && block.getType() == Material.SUGAR_CANE && event.getItem() != null && event.getItem().getType() == Material.BONE_MEAL&&event.getAction()== Action.RIGHT_CLICK_BLOCK){
            apply(block,event.getPlayer().getWorld(),event.getPlayer(),event.getItem());
        }
    }
    public void apply(Block block, World world, Player player, ItemStack stack) {
        Block bottomBlock = block;
        while (bottomBlock.getRelative(0, -1, 0).getType() == Material.SUGAR_CANE) {
            bottomBlock = bottomBlock.getRelative(0, -1, 0);
        }
        int height = 1;
        Block current = bottomBlock;
        while (current.getRelative(0, 1, 0).getType() == Material.SUGAR_CANE) {
            current = current.getRelative(0, 1, 0);
            height++;
            if (height >= 3) {
                return;
            }
        }
        Block above = current.getRelative(0, 1, 0);
        if (above.getType() == Material.AIR) {
            above.setType(Material.SUGAR_CANE);
            world.playEffect(block.getLocation(), Effect.BONE_MEAL_USE, 8);
            Commons.removeItem(player,stack);
        }
    }
}
