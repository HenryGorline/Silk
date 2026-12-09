package com.mrusername.silkapi;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mrusername.silkapi.module.GameModule;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.InvocationTargetException;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class SilkServerPlugin extends JavaPlugin {
    private final Map<String,GameModule> registeredModules = new HashMap<>();
    @Override
    public void onEnable() {
        saveResource("config.yml", false);
        saveDefaultConfig();

        registerSilkCommands();
    }
    public final void registerModule(Class<? extends GameModule> moduleClass) {
        try {
            GameModule gameModule = moduleClass.getDeclaredConstructor(JavaPlugin.class).newInstance(this);
            this.registeredModules.put(gameModule.getName(),gameModule);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
    public final void loadModules(){
        for(var module : this.registeredModules.values()){
            module.load();
        }
    }
    private RequiredArgumentBuilder<CommandSourceStack,String> getModuleArgument(){
        return Commands.argument("module", StringArgumentType.word()).suggests((context, builder) -> {
            for(var module : this.registeredModules.values()){
                builder.suggest(module.getName());
            }
            return builder.buildFuture();
        });
    }
    private void registerSilkCommands() {
        LiteralArgumentBuilder<CommandSourceStack> module = Commands.literal("module")
                .then(Commands.literal("list").executes(this::executeModuleListCommand))
                .then(Commands.literal("enable").requires(command -> command.getSender().isOp()).then(this.getModuleArgument().executes(this::executeModuleEnableCommand)))
                .then(Commands.literal("disable").requires(command -> command.getSender().isOp()).then(this.getModuleArgument().executes(this::executeModuleDisableCommand)))
                .then(Commands.literal("info").then(this.getModuleArgument().executes(this::executeModuleInfoCommand)))
;
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, context -> {
            context.registrar().register(module.build());
        });
    }
    private void updateModule(String name, UnaryOperator<GameModule> operator){
        GameModule module = this.registeredModules.get(name);
        module = operator.apply(module);
        this.registeredModules.put(name, module);
        module.onLoad();
    }
    private int executeModuleListCommand(CommandContext<CommandSourceStack> commandContext){
        commandContext.getSource().getSender().sendMessage(Component.text("Loaded modules:"));
        for(var module : this.registeredModules.values()){
            var moduleNameComponent = Component.text(module.getName() +" (");
            var moduleStatusComponent = getModuleStatus(module);
            commandContext.getSource().getSender().sendMessage(moduleNameComponent.append(moduleStatusComponent).append(Component.text(")")));

        }
        return 0;
    }
    private int executeModuleEnableCommand(CommandContext<CommandSourceStack> commandContext){
        String name = commandContext.getArgument("module", String.class);
        if(!this.registeredModules.containsKey(name)) {
            commandContext.getSource().getSender().sendMessage(Component.text("Module '" + name + "' not found.").color(TextColor.color(220,20,60)));
            return 1;
        }
        if(this.registeredModules.get(name).getModuleState().isEnabled()){
            commandContext.getSource().getSender().sendMessage(Component.text("Module '" + name + "' is already enabled.").color(TextColor.color(220,20,60)));
            return 1;
        }
        updateModule(name, module -> {
            module.getModuleState().setEnabled(true);
            return module;
        });
        commandContext.getSource().getSender().sendMessage(Component.text("Module '" + name + "' has been enabled."));
        return 0;
    }
    private int executeModuleDisableCommand(CommandContext<CommandSourceStack> commandContext){
        String name  = commandContext.getArgument("module", String.class);
        if(!this.registeredModules.containsKey(name)) {
            commandContext.getSource().getSender().sendMessage(Component.text("Module '" + name + "' not found.").color(TextColor.color(220,20,60)));
            return 1;
        }
        if(!this.registeredModules.get(name).getModuleState().isEnabled()){
            commandContext.getSource().getSender().sendMessage(Component.text("Module '" + name + "' is already disabled.").color(TextColor.color(220,20,60)));
            return 1;
        }
        updateModule(name, module -> {
            module.getModuleState().setEnabled(false);
            return module;
        });
        commandContext.getSource().getSender().sendMessage(Component.text("Module '" + name + "' has been disabled."));
        return 0;
    }
    private int executeModuleInfoCommand(CommandContext<CommandSourceStack> commandContext){
        String name  = commandContext.getArgument("module", String.class);
        if(!this.registeredModules.containsKey(name)) {
            commandContext.getSource().getSender().sendMessage(Component.text("Module '" + name + "' not found.").color(TextColor.color(220,20,60)));
            return 1;
        }
        GameModule module = this.registeredModules.get(name);
        commandContext.getSource().getSender().sendRichMessage("<bold>Name: ");
        commandContext.getSource().getSender().sendMessage(Component.text(module.getName()));
        commandContext.getSource().getSender().sendRichMessage("<bold>Status: ");
        commandContext.getSource().getSender().sendMessage(getModuleStatus(module));
        commandContext.getSource().getSender().sendRichMessage("<bold>Description: ");
        commandContext.getSource().getSender().sendMessage(module.getDescription());
        return 0;
    }

    private Component getModuleStatus(GameModule module){
        if (module.getModuleState().isRegistered()){
            return module.getModuleState().isEnabled() ? Component.text("enabled", TextColor.color(50,205,50)) : Component.text("inactive", TextColor.color(218,165,32));

        } else{
            return Component.text("disabled", TextColor.color(220,20,60));
        }
    }
}
