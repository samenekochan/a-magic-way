package com.github.samenekochan.amagicway.command;

import java.util.Collection;
import java.util.Locale;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.soul.SoulService;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = AMagicWay.MODID)
public final class SoulCommand {
    private SoulCommand() {
    }

    // #anchor Command : Soul
    @SubscribeEvent
    @SuppressWarnings("null") // Brigadier callback arguments and Minecraft factories are not fully annotated.
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("amw:soul").requires(source -> source.hasPermission(2)).then(
            Commands.argument("players", EntityArgument.players()).then(Commands.literal("get").executes(context -> {
                Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
                for (ServerPlayer player : players) {
                    context.getSource()
                        .sendSuccess(() -> Component.translatable("commands.amw.soul.get", player.getDisplayName(),
                            format(SoulService.current(player)), format(SoulService.capacity(player))), false);
                }
                return players.size();
            })).then(Commands.literal("set")
                .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.0))
                    .executes(context -> change(context.getSource(), EntityArgument.getPlayers(context, "players"),
                        DoubleArgumentType.getDouble(context, "value"), false))))
                .then(Commands.literal("add")
                    .then(Commands.argument("value", DoubleArgumentType.doubleArg())
                        .executes(context -> change(context.getSource(), EntityArgument.getPlayers(context, "players"),
                            DoubleArgumentType.getDouble(context, "value"), true))))));
    }

    @SuppressWarnings("null") // Component.translatable always returns a component.
    private static int change(CommandSourceStack source, Collection<ServerPlayer> players, double value, boolean add) {
        if (!Double.isFinite(value)) {
            source.sendFailure(Component.translatable("commands.amw.soul.invalid"));
            return 0;
        }
        for (ServerPlayer player : players) {
            double result = add ? SoulService.add(player, value) : SoulService.set(player, value);
            source.sendSuccess(
                () -> Component.translatable("commands.amw.soul.changed", player.getDisplayName(), format(result)),
                true);
        }
        return players.size();
    }

    public static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
