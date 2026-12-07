package com.bubie.command;

import com.bubie.Bubie;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * {@code /bubie demo}: says what the demo does to the world around you; {@code /bubie demo confirm} builds it
 * ({@link DemoScene}). Needs cheats (permission level 2), like other world-changing commands.
 */
@Mod.EventBusSubscriber(modid = Bubie.MOD_ID)
public final class BubieCommands {
    private BubieCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("bubie")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("demo")
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.translatable("bubie.demo.confirm", DemoScene.RADIUS * 2 + 1), false);
                            return 1;
                        })
                        .then(Commands.literal("confirm")
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    Component result = DemoScene.build(player);
                                    context.getSource().sendSuccess(() -> result, false);
                                    return 1;
                                }))));
    }
}
