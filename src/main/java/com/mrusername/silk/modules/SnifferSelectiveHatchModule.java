package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.module.GameModule;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class SnifferSelectiveHatchModule extends GameModule {
    public SnifferSelectiveHatchModule(JavaPlugin plugin) {
        super("SnifferSelectiveHatch", 
                "Sniffer's only hatch on moss blocks",
                plugin);
    }
    @Override
    public void onEnable() {
        this.registerEvent(BlockGrowEvent.class,this::onGrow);
    }
    @Override
    public void onDisable() {
        this.unregisterEvents();
    }

    public void onGrow(BlockGrowEvent event){
        Block egg = event.getBlock();
        Block bottom = egg.getRelative(BlockFace.DOWN);
        if(egg.getBlockData().getMaterial()==Material.SNIFFER_EGG){
            if(bottom.getBlockData().getMaterial().equals(Material.MOSS_BLOCK)||bottom.getBlockData().getMaterial().equals(Material.PALE_MOSS_BLOCK)){
                return;
            }
            event.setCancelled(true);
        }
    }
}
