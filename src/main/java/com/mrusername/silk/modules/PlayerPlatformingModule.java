package com.mrusername.silk.modules;

import com.mrusername.silkapi.module.GameModule;
import io.papermc.paper.event.entity.EntityMoveEvent;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityAirChangeEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.eclipse.sisu.Typed;

public class PlayerPlatformingModule extends GameModule {
    public final NamespacedKey spinJumpingKey = new NamespacedKey(plugin, "spinJumping");
    private BukkitTask task;
    public PlayerPlatformingModule(JavaPlugin plugin) {
        super("PlayerPlatforming",  "This module turns Minecraft into a very undesirable platformer.", plugin);
    }
    @Override
    public void onEnable() {
        this.registerEvent(PlayerInputEvent.class, this::onPlayerInput);
        this.registerEvent(EntityDamageEvent.class, this::onFallDamage);
        this.task = this.registerTimerTask(this::onSpinJumping);
    }

    @Override
    public void onDisable() {
        this.unregisterEvents();
    }
    public void beginSpinJumping(LivingEntity entity){
        entity.getPersistentDataContainer().set(spinJumpingKey, PersistentDataType.BOOLEAN,true);
        this.registerTask(() -> entity.getPersistentDataContainer().set(spinJumpingKey, PersistentDataType.BOOLEAN,false),60);
    }
    public void onPlayerInput(PlayerInputEvent event){
        Player player = event.getPlayer();
        if(event.getInput().isJump()){
            beginSpinJumping(player);
        }
    }
    public void onFallDamage(EntityDamageEvent event){
        if(event.getDamageSource().getDamageType() == DamageType.FALL) {
            Entity entity = event.getEntity();
            boolean spinJumping = entity.getPersistentDataContainer().get(spinJumpingKey, PersistentDataType.BOOLEAN);
            if(spinJumping){
                entity.getPersistentDataContainer().set(spinJumpingKey, PersistentDataType.BOOLEAN,false);
            }
        }
    }
    public void onSpinJumping(){
        for(var player : this.plugin.getServer().getOnlinePlayers()){
            boolean spinJumping = player.getPersistentDataContainer().get(spinJumpingKey, PersistentDataType.BOOLEAN);
            if(spinJumping){
                player.getWorld().spawnParticle(Particle.FIREWORK,player.getLocation(),1);
                var location = player.getLocation().add(0,-3,0);
                if(!player.getWorld().getBlockAt(location).getType().isAir()){
                    return;
                }
                var entities = player.getWorld().getNearbyEntities(location,3,3,3);
                for(var entity : entities){
                    if(entity != player && entity instanceof LivingEntity livingEntity){
                        if(player.getVelocity().getY() <= -0.25){
                            var damage = this.getSpinJumpDamage(player,player.getVelocity().getY());
                            livingEntity.damage(damage,player);
                            var boots = player.getEquipment().getBoots();
                            var enchantments = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
                            var imperialism = enchantments.getOrThrow(TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("angry_books:imperialism")));
                            if (boots.containsEnchantment(imperialism)){
                                player.getWorld().spawnParticle(Particle.SMOKE,player.getLocation(),16);
                                player.getWorld().playSound(location, Sound.ENTITY_BREEZE_WIND_BURST,1f,1f);
                                livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,600,1));
                            }
                            if(!livingEntity.isDead()){
                                player.getWorld().spawnParticle(Particle.GUST,player.getLocation(),2);
                                player.getWorld().playSound(location, Sound.ITEM_SHIELD_BREAK,1f,1f);
                                var newVelocity = player.getVelocity().setY(-1* player.getVelocity().getY());
                                player.setVelocity(newVelocity);
                            }
                            else {
                                player.getWorld().playSound(location, Sound.ENTITY_PLAYER_ATTACK_CRIT,1f,1f);
                            }
                        }
                    }
                }
            }

        }
    }
    public double getSpinJumpDamage(Player player,double velocity){
        var boots = player.getEquipment().getBoots();
        var enchantments = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
        var imperialism = enchantments.getOrThrow(TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("angry_books","imperialism")));
        var baseDamage = Math.abs(velocity) * 6;
        if (boots.containsEnchantment(imperialism)){
            var level = boots.getEnchantmentLevel(imperialism);
            baseDamage *= Math.pow(4/3.0,level);
        }
        return baseDamage;
    }
}
