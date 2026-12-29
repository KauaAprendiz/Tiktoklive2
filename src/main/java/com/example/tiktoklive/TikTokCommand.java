package com.example.tiktoklive;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class TikTokCommand {
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("tiktok")
                .then(Commands.literal("reload").executes(ctx -> {
                    TikTokConfig.load();
                    ctx.getSource().sendSuccess(
                        () -> Component.literal("Config do TikTok recarregada."), false);
                    return 1;
                }))
                .then(Commands.literal("connect")
                    .requires(s -> s.hasPermission(2))
                    .then(Commands.argument("user", StringArgumentType.word()).executes(ctx -> {
                        String u = StringArgumentType.getString(ctx, "user");
                        TikTokLiveMod.MANAGER.connect(u);
                        ctx.getSource().sendSuccess(
                            () -> Component.literal("Conectando em " + u), false);
                        return 1;
                    })))
                .then(Commands.literal("disconnect")
                    .requires(s -> s.hasPermission(2))
                    .then(Commands.argument("user", StringArgumentType.word()).executes(ctx -> {
                        String u = StringArgumentType.getString(ctx, "user");
                        TikTokLiveMod.MANAGER.disconnect(u);
                        ctx.getSource().sendSuccess(
                            () -> Component.literal("Desconectado de " + u), false);
                        return 1;
                    })))
        );
    }
}
