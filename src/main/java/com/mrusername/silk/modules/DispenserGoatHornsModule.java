package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.module.GameModule;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.*;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.components.UseCooldownComponent;
import org.bukkit.plugin.java.JavaPlugin;

public class DispenserGoatHornsModule extends GameModule {
    public DispenserGoatHornsModule(JavaPlugin plugin) {
        super("DispenserGoatHorns",  "This module gives goat horns the ability to play their sound from dispensers.", plugin);
    }
    @Override
    public void onEnable() {
        this.registerEvent(BlockDispenseEvent.class, this::onDispense);
    }
    @Override
    public void onDisable() {
        this.unregisterEvents();
    }
    public void onDispense(BlockDispenseEvent event){
        ItemStack itemStack = event.getItem();
        World world = event.getBlock().getWorld();
        if (itemStack.getType() == Material.GOAT_HORN) {
            MusicInstrument instrument = itemStack.getData(DataComponentTypes.INSTRUMENT);
            Sound sound = instrument.getSound();
            world.playSound(event.getBlock().getLocation(), sound, 1, 1);
            event.setCancelled(true);
        }
    }
}
