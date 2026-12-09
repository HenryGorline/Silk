package com.mrusername.silk;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mrusername.silk.command.XCommand;
import com.mrusername.silk.modules.*;
import com.mrusername.silk.modules.nightmare.NightmareModule;
import com.mrusername.silkapi.SilkServerPlugin;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.datapack.Datapack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public final class SilkPlugin extends SilkServerPlugin implements Listener {
    private final List<String> evil = List.of(
            "...",
            "...I don't understand"
    );
    private final Map<Player, net.kyori.adventure.bossbar.BossBar> bossBars = new HashMap<>();
    private int thoughtBotCounter = 0;
    private int thoughtBotCooldown = 0;
    private final int thoughtBotFreeMax = 100;
    private List<String> readThoughtsFromFile() {
        List<String> thoughts = new ArrayList<>();
        try {
            File file = new File(this.getDataFolder(), "thoughts.txt");
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.trim().isEmpty()) {
                        thoughts.add(line);
                    }
                }
                reader.close();
            }
        } catch (IOException e) {
            this.getLogger().warning("Failed to read thoughts.txt");
        }
        return thoughts;
    }

    public void registerCommands() {
        List<String> thoughts = readThoughtsFromFile();
        LiteralArgumentBuilder<CommandSourceStack> thoughtBot = Commands.literal("thoughtbot")
                .then(Commands.literal("say").executes(context -> {
                            if(thoughtBotCounter >= thoughtBotFreeMax){
                                return thoughtBotExcess();
                            }
                            int index = new Random().nextInt(thoughts.size());
                            return sendThought(thoughts, index);
                        })
                )
                .then(Commands.literal("msg").then(Commands.argument("index", IntegerArgumentType.integer(0, thoughts.size() - 1)).executes(context -> {
                        if(thoughtBotCounter >= thoughtBotFreeMax){
                            return thoughtBotExcess();
                        }
                        int index = context.getArgument("index", Integer.class);
                        return sendThought(thoughts, index);
                    })
                ))
                .then(Commands.literal("send").then(Commands.argument("player", StringArgumentType.word()).suggests((_,builder) -> {this.getServer().getOnlinePlayers().forEach(player -> builder.suggest(player.getName())); return builder.buildFuture();}).executes(context -> {
                            if(thoughtBotCounter >= thoughtBotFreeMax){
                                return thoughtBotExcess();
                            }
                            int index = new Random().nextInt(thoughts.size());
                            String playerName = StringArgumentType.getString(context,"player");
                            Player player = this.getServer().getPlayer(playerName);
                            if(player==null){
                                String message = "<red>Player "+playerName+" not found.";
                                context.getSource().getSender().sendRichMessage(message);
                                return 0;
                            }
                            String message = "<ThoughtBot> <green>" + thoughts.get(index);
                            Component miniMessage = MiniMessage.miniMessage().deserialize(message);
                            player.sendMessage(miniMessage);
                            thoughtBotCounter++;
                            return Command.SINGLE_SUCCESS;
                        })
                )
        );
        LiteralArgumentBuilder<CommandSourceStack> calc = Commands.literal("calc")
                .then(Commands.literal("add")
                        .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                        .executes(context -> {
                                            double left = DoubleArgumentType.getDouble(context,"left");
                                            double right = DoubleArgumentType.getDouble(context,"right");
                                            double result = left + right;
                                            if (context.getSource().getExecutor() != null){
                                                context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("sub")
                        .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                        .executes(context -> {
                                            double left = DoubleArgumentType.getDouble(context,"left");
                                            double right = DoubleArgumentType.getDouble(context,"right");
                                            double result = left - right;
                                            if (context.getSource().getExecutor() != null){
                                                context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("mul")
                        .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                        .executes(context -> {
                                            double left = DoubleArgumentType.getDouble(context,"left");
                                            double right = DoubleArgumentType.getDouble(context,"right");
                                            double result = left * right;
                                            if (context.getSource().getExecutor() != null){
                                                context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("div")
                        .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                        .executes(context -> {
                                            double left = DoubleArgumentType.getDouble(context,"left");
                                            double right = DoubleArgumentType.getDouble(context,"right");
                                            double result = left / right;
                                            if (context.getSource().getExecutor() != null){
                                                context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("mod")
                        .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                        .executes(context -> {
                                            double left = DoubleArgumentType.getDouble(context,"left");
                                            double right = DoubleArgumentType.getDouble(context,"right");
                                            double result = left % right;
                                            if (context.getSource().getExecutor() != null){
                                                context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("pow")
                        .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                        .executes(context -> {
                                            double left = DoubleArgumentType.getDouble(context,"left");
                                            double right = DoubleArgumentType.getDouble(context,"right");
                                            double result = Math.pow(left,right);
                                            if (context.getSource().getExecutor() != null){
                                                context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("log")
                        .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                        .executes(context -> {
                                            double left = DoubleArgumentType.getDouble(context,"left");
                                            double right = DoubleArgumentType.getDouble(context,"right");
                                            double result = Math.log(right) / Math.log(left);
                                            if (context.getSource().getExecutor() != null){
                                                context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("factor")
                        .then(Commands.literal("gcd")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = gcd(left,right);
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("lcm")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = lcm(left,right);
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                })))))
                .then(Commands.literal("bitwise")
                        .then(Commands.literal("and")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = left & right;
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("or")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = left | right;
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("xor")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = left ^ right;
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("nand")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = ~(left & right);
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("nor")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = ~(left | right);
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("nxor")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = ~(left ^ right);
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("shl")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = left << right;
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("shr")
                                .then(Commands.argument("left", IntegerArgumentType.integer())
                                        .then(Commands.argument("right", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    int left = IntegerArgumentType.getInteger(context,"left");
                                                    int right = IntegerArgumentType.getInteger(context,"right");
                                                    int result = left >> right;
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("not")
                                .then(Commands.argument("value", IntegerArgumentType.integer()).executes(context -> {
                                    int value = IntegerArgumentType.getInteger(context,"value");
                                    int result = ~value;
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                )
                .then(Commands.literal("misc")
                        .then(Commands.literal("pythagorean")
                                .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                        .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                                .executes(context -> {
                                                    double left = DoubleArgumentType.getDouble(context,"left");
                                                    double right = DoubleArgumentType.getDouble(context,"right");
                                                    double result = Math.sqrt((left*left)+(right*right));
                                                    if (context.getSource().getExecutor() != null){
                                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .then(Commands.literal("quadratic")
                                .then(Commands.argument("left", DoubleArgumentType.doubleArg())
                                        .then(Commands.argument("middle", DoubleArgumentType.doubleArg())
                                                .then(Commands.argument("right", DoubleArgumentType.doubleArg())
                                                        .executes(context -> {
                                                            double left = DoubleArgumentType.getDouble(context,"left");
                                                            double middle = DoubleArgumentType.getDouble(context,"middle");
                                                            double right = DoubleArgumentType.getDouble(context,"right");
                                                            double sqrtTerm = Math.sqrt((middle*middle) - (4 * left * right));
                                                            double resultA = (-middle + sqrtTerm)/(2*left);
                                                            double resultB = (-middle - sqrtTerm)/(2*left);
                                                            if (context.getSource().getExecutor() != null){
                                                                context.getSource().getExecutor().sendMessage(resultA + "\n");
                                                                context.getSource().getExecutor().sendMessage(String.valueOf(resultB));
                                                            }
                                                            return Command.SINGLE_SUCCESS;
                                                        })))))
                )
                .then(Commands.literal("trig")
                        .then(Commands.literal("sin")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = Math.sin(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("cos")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = Math.cos(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("tan")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = Math.tan(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("csc")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = 1 / Math.sin(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("sec")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = 1 / Math.cos(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("cot")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = 1 / Math.tan(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arcsin")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    if (value < -1 || value > 1){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. -1 <= value <= 1");
                                        }
                                        return 0;
                                    }
                                    double result = Math.toDegrees(Math.asin(value));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arccos")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    double result = Math.toDegrees(Math.acos(value));
                                    if (value < -1 || value > 1){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. -1 <= value <= 1");
                                        }
                                        return 0;
                                    }
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arctan")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    double result = Math.toDegrees(Math.atan(value));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arccsc")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    if (Math.abs(value) < 1){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. |value| >= 1");
                                        }
                                        return 0;
                                    }
                                    double result = Math.toDegrees(Math.asin(1 / value));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arcsec")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    if (Math.abs(value) < 1){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. |value| >= 1");
                                        }
                                        return 0;
                                    }
                                    double result = Math.toDegrees(Math.acos(1 / value));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arccot")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    double result = Math.toDegrees(Math.atan(1 / value));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("sinh")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = Math.sinh(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("cosh")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = Math.cosh(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("tanh")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = Math.tanh(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("csch")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    if (angle == 0){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. value != 0");
                                        }
                                        return 0;
                                    }
                                    double result = 1 / Math.sinh(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("sech")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    double result = 1 / Math.cosh(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("coth")
                                .then(Commands.argument("degrees", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double degrees = DoubleArgumentType.getDouble(context,"degrees");
                                    double angle = Math.toRadians(degrees);
                                    if (angle == 0){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. value != 0");
                                        }
                                        return 0;
                                    }
                                    double result = 1 / Math.tanh(angle);
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arcsinh")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    double result = Math.log(value + Math.sqrt((value * value) + 1));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arccosh")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    if (value < 1){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. value >= 1");
                                        }
                                        return 0;
                                    }
                                    double result = Math.log(value + Math.sqrt((value * value) - 1));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arctanh")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    if (Math.abs(value) >= 1){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. |value| < 1");
                                        }
                                        return 0;
                                    }
                                    double result = 0.5 * Math.log((1 + value)/(1 - value));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arccsch")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    if (value == 0){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. value != 0");
                                        }
                                        return 0;
                                    }
                                    double result = Math.log((1 / value)+Math.sqrt((1/(value*value)) + 1));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arcsech")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    if (value <= 0||value > 1){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. 0 < value <= 1");
                                        }
                                        return 0;
                                    }
                                    double result = Math.log((1 / value)+Math.sqrt((1/(value*value)) - 1));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("arccoth")
                                .then(Commands.argument("value", DoubleArgumentType.doubleArg()).executes(context -> {
                                    double value = DoubleArgumentType.getDouble(context,"value");
                                    if (Math.abs(value) <= 1){
                                        if (context.getSource().getExecutor() != null){
                                            context.getSource().getExecutor().sendMessage("Invalid domain. |value| > 1");
                                        }
                                        return 0;
                                    }
                                    double result = 0.5 * Math.log((value + 1)/(value - 1));
                                    if (context.getSource().getExecutor() != null){
                                        context.getSource().getExecutor().sendMessage(String.valueOf(result));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                )
                ;

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,context -> {
            context.registrar().register(thoughtBot.build());
            context.registrar().register(calc.build());
        });
    }
    public int gcd(int left, int right){
        if(right == 0){
            return left;
        }
        return gcd(right, left % right);
    }
    public int lcm(int left, int right){
        return (left * right) / gcd(left,right);
    }
    public int thoughtBotExcess(){
        if(thoughtBotCounter > thoughtBotFreeMax + 10){
            int index = thoughtBotCounter - (thoughtBotCounter + 11);
            sendEvil(index);
        }
        else if (thoughtBotCounter > thoughtBotFreeMax){
            thoughtBotCounter++;
        }
        else {
            Bukkit.broadcast(MiniMessage.miniMessage().deserialize("<red>You have completed your free trial of Thought Bot! It can no longer be invoked!"));
            thoughtBotCounter++;
            this.getServer().getScheduler().runTaskLater(this,()-> thoughtBotCounter = 0,1728000);
        }
        return 0;
    }
    public void sendEvil(int index) {
        String message = "<black>" + evil.get(index);
        Component miniMessage = MiniMessage.miniMessage().deserialize(message);
        Bukkit.broadcast(miniMessage);
    }
    public int sendThought(List<String> thoughts, int index) {
        String message = "<ThoughtBot> <green>" + thoughts.get(index);
        Component miniMessage = MiniMessage.miniMessage().deserialize(message);
        Bukkit.broadcast(miniMessage);
        thoughtBotCounter++;
        return Command.SINGLE_SUCCESS;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        saveResource("thoughts.txt", true);
        registerCommand("xcmd",new XCommand());
        registerCommands();
        modules();
        loadDatapack("extra-goat-horns");
        loadDatapack("loot-enhancements");
        loadDatapack("angry-books");
    }

    public void loadDatapack(String name) {
        Datapack pack = this.getServer().getDatapackManager().getPack(getPluginMeta().getName() + "/" + name);
        pack.setEnabled(getConfig().getBoolean(name));
    }

    public void modules() {
        registerModule(ArmedArmorStandsModule.class);
        registerModule(BoneMealSugarcaneModule.class);
        registerModule(DispenserGoatHornsModule.class);
        registerModule(ElytraCampfireBoostModule.class);
        registerModule(PlayerPlatformingModule.class);
        registerModule(ShearsCancelGrowthModule.class);
        registerModule(ShulkerPackingModule.class);
        registerModule(SnifferSelectiveHatchModule.class);
        registerModule(ThrownKnockbackModule.class);
        registerModule(VexesDieWithEvokersModule.class);
        registerModule(NightmareModule.class);
        loadModules();
    }

}
