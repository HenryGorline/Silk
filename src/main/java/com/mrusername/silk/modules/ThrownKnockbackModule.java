package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.module.GameModule;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.ThrowableProjectile;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ThrownKnockbackModule extends GameModule {
    public ThrownKnockbackModule(JavaPlugin plugin) {
        super("ThrownKnockback", 
                "Thrown projectiles now knock back opponents slightly",
                plugin);
    }

    @Override
    public void onEnable() {
        this.registerEvent(ProjectileHitEvent.class, this::onThrowKnockback);
    }
    @Override
    public void onDisable() {
        this.unregisterEvents();
    }
    public void onThrowKnockback(ProjectileHitEvent event){
        if(event.getHitEntity() instanceof LivingEntity livingEntity && event.getEntity() instanceof ThrowableProjectile throwableProjectile){
            if (throwableProjectile.getItem().getType() == Material.SPLASH_POTION){
                return;
            }
            if (throwableProjectile.getItem().getType() == Material.LINGERING_POTION){
                return;
            }
            if (throwableProjectile.getItem().getType() == Material.EXPERIENCE_BOTTLE){
                return;
            }
            livingEntity.knockback(0.2,
                -event.getEntity().getVelocity().getX(),
                -event.getEntity().getVelocity().getZ());
        }
    }
}
