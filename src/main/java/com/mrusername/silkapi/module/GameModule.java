package com.mrusername.silkapi.module;

import com.mrusername.silkapi.SilkServerPlugin;
import org.bukkit.event.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class GameModule implements Listener {
    private final String name;
    private final String description;
    private final ModuleState moduleState;
    protected final JavaPlugin plugin;

    public GameModule(String name, String description, JavaPlugin plugin) {
        this.name = name;
        this.description = description;
        this.plugin = plugin;
        this.moduleState = createStateFromConfig();
    }
    public ModuleState createStateFromConfig(){
        return new ModuleState(this.plugin.getConfig().getBoolean(this.name));
    }
    public final void load(){
        if(this.moduleState.isRegistered() && this.plugin.getConfig().getBoolean(this.name)){
            onLoad();
        }
    }
    public final void onLoad(){
        if(this.moduleState.isEnabled()){
            this.onEnable();
        }
        else {
            this.onDisable();
        }
    }
    public abstract void onEnable();
    public abstract void onDisable();
    public final <E extends Event> void registerEvent(Class<E> eventClass, Consumer<E> eventConsumer){
        this.plugin.getServer().getPluginManager().registerEvent(eventClass,this,EventPriority.HIGH,(listener, event) -> eventConsumer.accept((E) event),plugin);
    }
    public final void unregisterEvents(){
        HandlerList.unregisterAll(this);
    }
    public final BukkitTask registerTask(Runnable runnable,long delay){
        BukkitRunnable bukkitRunnable = new BukkitRunnable(){
            @Override
            public void run() {
                runnable.run();
            }
        };
        return bukkitRunnable.runTaskLater(plugin,delay);
    }
    public final BukkitTask registerTimerTask(Runnable runnable){
        BukkitRunnable bukkitRunnable = new BukkitRunnable(){
            @Override
            public void run() {
                runnable.run();
            }
        };
        return bukkitRunnable.runTaskTimer(plugin,1,1);
    }

    public final String getName(){
        return this.name;
    }
    public final String getDescription() {
        return this.description;
    }

    public final ModuleState getModuleState() {
        return this.moduleState;
    }
}
