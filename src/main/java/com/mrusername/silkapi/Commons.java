package com.mrusername.silkapi;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class Commons {
    public static void dropItem(Location location,ItemStack itemStack){
        location.getWorld().dropItem(location, itemStack);
    }
    public static void removeItem(Player player, ItemStack itemStack){
        if (player.getGameMode()!= GameMode.CREATIVE){
            itemStack.subtract();
        }
    }
}
