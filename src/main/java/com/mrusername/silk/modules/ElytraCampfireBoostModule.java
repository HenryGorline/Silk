package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.module.GameModule;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public class ElytraCampfireBoostModule extends GameModule {
    private static final double BOOST_STRENGTH = 1.5;

    public ElytraCampfireBoostModule(JavaPlugin plugin) {
        super("ElytraCampfireBoost",  "Campfires with hay bales below provide elytra boosts - normal for up, soul for down",
                plugin);
    }
    @Override
    public void onEnable() {
        this.registerEvent(PlayerMoveEvent.class, this::onPlayerMove);
    }
    @Override
    public void onDisable() {
        this.unregisterEvents();
    }
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!player.isGliding() || player.isOnGround()) {
            return;
        }
        for (int i = 1; i <= 8; i++) {
            Block currentBlock = player.getLocation().subtract(0, i, 0).getBlock();
            if (currentBlock.getType() == Material.CAMPFIRE || currentBlock.getType() == Material.SOUL_CAMPFIRE) {
                Block blockBelowCampfire = currentBlock.getRelative(0, -1, 0);
                if (blockBelowCampfire.getType() == Material.HAY_BLOCK) {
                    double distance = player.getLocation().getY() - currentBlock.getY();
                    if (distance >= 0 && distance <= 8) {
                        if (currentBlock.getType() == Material.CAMPFIRE) {
                            Vector velocity = player.getVelocity();
                            player.setVelocity(new Vector(velocity.getX(), velocity.getY() + BOOST_STRENGTH, velocity.getZ()));
                            player.getWorld().spawnParticle(org.bukkit.Particle.FLAME,
                                player.getLocation(), 10, 0.5, 0.5, 0.5, 0.1);
                        } else if (currentBlock.getType() == Material.SOUL_CAMPFIRE) {
                            Vector velocity = player.getVelocity();
                            player.setVelocity(new Vector(velocity.getX(), velocity.getY() - BOOST_STRENGTH, velocity.getZ()));
                            player.getWorld().spawnParticle(org.bukkit.Particle.SOUL_FIRE_FLAME,
                                player.getLocation(), 10, 0.5, 0.5, 0.5, 0.1);
                        }
                        break;
                    }
                }
            }
        }
    }
}
