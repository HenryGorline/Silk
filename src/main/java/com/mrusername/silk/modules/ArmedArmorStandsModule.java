package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.Commons;
import com.mrusername.silkapi.module.GameModule;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

public class ArmedArmorStandsModule extends GameModule {
    public ArmedArmorStandsModule(JavaPlugin plugin) {
        super("ArmedArmorStands",  "This module gives armor stands the ability to carry an equipment item in its main hand. Shift right click on an armor stand to toggle its arms on and off, and right click to give the armor stand an item when its arms are out.", plugin);
    }

    @Override
    public void onEnable() {
        this.registerEvent(PlayerInteractAtEntityEvent.class,this::onPlayerInteract);

    }

    @Override
    public void onDisable() {
        this.unregisterEvents();
    }


    @EventHandler
    public void onPlayerInteract(PlayerInteractAtEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND){
            return;
        }
        if (event.getRightClicked().getType() != EntityType.ARMOR_STAND) {
            return;
        }
        ArmorStand armorStand = (ArmorStand) event.getRightClicked();
        if (event.getPlayer().isSneaking()){
            event.setCancelled(true);
            armorStand.setArms(!armorStand.hasArms());
            event.getPlayer().getWorld().playSound(event.getPlayer().getLocation(), Sound.ENTITY_ARMOR_STAND_PLACE, 1, 1);
        }
        else if(!event.getPlayer().getInventory().getItemInMainHand().isEmpty() && armorStand.hasArms()){
            event.setCancelled(true);
            var oldItem = armorStand.getEquipment().getItemInMainHand();
            if (!oldItem.isEmpty()) {
                event.getPlayer().getInventory().addItem(oldItem);
            }
            armorStand.setItem(EquipmentSlot.HAND,event.getPlayer().getInventory().getItemInMainHand());
            Commons.removeItem(event.getPlayer(),event.getPlayer().getInventory().getItemInMainHand());
            event.getPlayer().getWorld().playSound(event.getPlayer().getLocation(), Sound.ENTITY_ARMOR_STAND_PLACE, 1, 1);
        }
    }
}
