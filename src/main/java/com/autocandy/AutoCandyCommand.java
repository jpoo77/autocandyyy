package com.autocandy;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class AutoCandyCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("autocandy")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("status").executes(ctx -> status(ctx.getSource())))
                .then(Commands.literal("on").executes(ctx -> setSelf(ctx.getSource(), true)))
                .then(Commands.literal("off").executes(ctx -> setSelf(ctx.getSource(), false)))
                .then(Commands.literal("reload").requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            AutoCandyMod.config = AutoCandyConfig.load();
                            ctx.getSource().sendSuccess(() -> Component.literal("[AutoCandy] Config recargada."), true);
                            return 1;
                        }))
                .then(Commands.literal("server").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("on").executes(ctx -> setServer(ctx.getSource(), true)))
                        .then(Commands.literal("off").executes(ctx -> setServer(ctx.getSource(), false)))));
    }

    private static int status(CommandSourceStack src) {
        AutoCandyConfig c = AutoCandyMod.config;
        boolean self = true;
        if (src.getEntity() != null) {
            self = !c.disabledPlayers.contains(src.getEntity().getUUID().toString());
        }
        StringBuilder list = new StringBuilder();
        for (AutoCandyConfig.CandyEntry e : c.candies) {
            if (e == null) continue;
            if (list.length() > 0) list.append(", ");
            list.append(e.amount).append("x ").append(e.item);
        }
        String msg = "[AutoCandy] Servidor: " + (c.enabled ? "ACTIVO" : "DESACTIVADO")
                + " | Tú: " + (self ? "activo" : "desactivado")
                + " | Cada " + c.intervalSeconds + " s: " + (list.length() == 0 ? "(nada configurado)" : list);
        src.sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    private static int setSelf(CommandSourceStack src, boolean on) throws CommandSyntaxException {
        String id = src.getPlayerOrException().getUUID().toString();
        if (on) AutoCandyMod.config.disabledPlayers.remove(id);
        else if (!AutoCandyMod.config.disabledPlayers.contains(id)) AutoCandyMod.config.disabledPlayers.add(id);
        AutoCandyMod.config.save();
        src.sendSuccess(() -> Component.literal("[AutoCandy] Para ti: " + (on ? "ACTIVADO" : "DESACTIVADO")), false);
        return 1;
    }

    private static int setServer(CommandSourceStack src, boolean on) {
        AutoCandyMod.config.enabled = on;
        AutoCandyMod.config.save();
        src.sendSuccess(() -> Component.literal("[AutoCandy] Sistema global: " + (on ? "ACTIVADO" : "DESACTIVADO")), true);
        return 1;
    }
}
