package com.mrusername.silkapi.command;

import com.mrusername.silk.SilkPlugin;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;

public abstract class SilkCommand implements BasicCommand {
    private final String name;
    private final SilkPlugin plugin;
    public SilkCommand(String name,SilkPlugin plugin){
        this.name = name;
        this.plugin = plugin;
    }

    public String getName() {
        return name;
    }

    public SilkPlugin getPlugin() {
        return plugin;
    }

    @Override
    public final void execute(CommandSourceStack commandSourceStack, String[] args) {
        if(plugin.getConfig().getBoolean(name)){
            onExecute(commandSourceStack,args);
        } else{
            commandSourceStack.getSender().sendRichMessage("<red>The server owner has disabled this command");
        }
    }
    public boolean checkArguments(CommandSourceStack commandSourceStack, String[] args,int argc){
        if(args.length != argc){
            commandSourceStack.getSender().sendRichMessage("<red>Expected "+argc+" arguments but found "+args.length);
        }
        return args.length != argc;
    }
    public abstract void onExecute(CommandSourceStack commandSourceStack, String[] args);
}
