package com.mrusername.silk.modules;

import com.mrusername.silk.SilkPlugin;
import com.mrusername.silkapi.module.GameModule;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Vex;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class VexesDieWithEvokersModule extends GameModule {
    private BukkitTask task;
    public VexesDieWithEvokersModule(JavaPlugin plugin) {
        super("VexesDieWithEvokers", "Vexes die alongside the Evoker who summoned them",plugin);
    }
    @Override
    public void onEnable() {
        this.task = this.registerTimerTask(this::onRun);
    }
    @Override
    public void onDisable() {
        task.cancel();
    }
    public void onRun() {
        for (World world : Bukkit.getWorlds()) {
            for (Vex vex : world.getEntitiesByClass(Vex.class)) {
                Mob summoner = vex.getSummoner();
                if (summoner!=null&&summoner.isDead() && summoner.getHealth() <= 0) {
                    vex.setLimitedLifetimeTicks(0);
                }
            }
        }
    }

}
