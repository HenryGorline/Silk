package com.mrusername.silk.modules.nightmare;

import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.module.GameModule;
import io.papermc.paper.event.player.PlayerDeepSleepEvent;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

public class NightmareModule extends GameModule {
    public boolean isNightmare = false;
    public boolean isPostNightmare = false;
    public Player player = null;
    public int killedPhantoms = 0;
    public int spawnedPhantoms = 0;
    public int tick = 0;
    public BossBar bossBar = BossBar.bossBar(Component.text("Nightmare"),1.0f, BossBar.Color.PURPLE, BossBar.Overlay.NOTCHED_20);

    public NightmareModule(JavaPlugin plugin) {
        super("Nightmare",  "Spooky...", plugin);
    }

    @Override
    public void onEnable() {
        this.registerEvent(PlayerDeepSleepEvent.class, this::onSleep);
        this.registerEvent(EntityDamageEvent.class, this::onHurt);
        this.registerEvent(EntityDeathEvent.class, this::onDeath);

        this.registerEvent(ServerTickStartEvent.class, this::onTick);

        this.registerEvent(PlayerJoinEvent.class, this::onJoin);
    }
    @Override
    public void onDisable() {
        this.unregisterEvents();
    }
    public void onJoin(PlayerJoinEvent event){
        if(isNightmare){
            this.player = event.getPlayer();
            for(var onlinePlayer : Bukkit.getOnlinePlayers()){
                onlinePlayer.showBossBar(bossBar);
            }
        }
    }

    public void onSleep(PlayerDeepSleepEvent event){
        Player player = event.getPlayer();
        if(isNightmare){
            event.setCancelled(true);
            return;
        }
        if(player.hasPotionEffect(PotionEffectType.BAD_OMEN)){
            if(this.player!=null&&player!=this.player){
                return;
            }
            event.setCancelled(true);
            isNightmare = true;
            this.player = player;
            bossBar.progress((float) (100 - killedPhantoms) / 100);
            for(var onlinePlayer : Bukkit.getOnlinePlayers()){
                onlinePlayer.showBossBar(bossBar);
            }

        }
    }

    public void onHurt(EntityDamageEvent event){
        if(event.getDamageSource().getDirectEntity()!=null&&event.getDamageSource().getDirectEntity().getType() == EntityType.PHANTOM){
            if(!isNightmare){
                return;
            }
            Phantom phantom = (Phantom) event.getDamageSource().getDirectEntity();
            event.setDamage(event.getDamage()*(0.125f*(phantom.getSize()-1)));
        }
    }

    public void onDeath(EntityDeathEvent event){
        if(event.getEntity().getType() == EntityType.PHANTOM){
            if(!isNightmare){
                return;
            }
            killedPhantoms++;
            bossBar.progress((float) (100 - killedPhantoms) / 100);
            if(killedPhantoms != 0 && killedPhantoms % 20 == 0){
                spawnedPhantoms = 0;
                tick = 40;
            }
            if(killedPhantoms >= 100){
                bossBar.name(Component.text("The Nightmare is over..."));
                isNightmare = false;
                isPostNightmare = true;
                killedPhantoms = 0;
                plugin.getServer().getScheduler().runTaskLater(plugin,()->{
                    for(var onlinePlayer : Bukkit.getOnlinePlayers()){
                        onlinePlayer.hideBossBar(bossBar);
                        this.player = null;
                    }
                },600);
                plugin.getServer().getScheduler().runTaskLater(plugin,()-> isPostNightmare = false,6000);
            }
        }
    }

    public void onTick(ServerTickStartEvent event) {
        if (player == null) {
            return;
        }
        if(isNightmare || isPostNightmare){
            if(tick == 40){
                tick = 0;
                if (!isPostNightmare && spawnedPhantoms <= 20){
                    Location player_location = player.getLocation();
                    int distance = 200;
                    Location location = player_location.clone().add(Math.random() * distance - distance / 2, Math.random() * distance - distance / 2, Math.random() * distance - distance / 2);
                    if(location.getY()<player.getY()){
                        return;
                    }
                    int spawn_count = (int) ((Math.random() + 1)*5);
                    for(int i = 0; i < spawn_count; i++){
                        Phantom phantom = (Phantom) location.getWorld().spawnEntity(location, EntityType.PHANTOM);
                        phantom.setPersistent(true);
                        phantom.setSize((i + 1) % 5);
                        phantom.setAggressive(true);
                        phantom.setTarget(player);
                        spawnedPhantoms++;
                    }
                }
            }
            else {
                tick++;
            }
        }
    }
}