package com.autocandy;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class AutoCandyMod implements ModInitializer {
    public static final String MOD_ID = "autocandy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static AutoCandyConfig config;
    private final Set<String> warned = new HashSet<>();
    private int tickCounter = 0;

    @Override
    public void onInitialize() {
        config = AutoCandyConfig.load();
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> AutoCandyCommand.register(dispatcher));
        LOGGER.info("[AutoCandy] Cargado: caramelos cada {} s", config.intervalSeconds);
    }

    private void onServerTick(MinecraftServer server) {
        if (!config.enabled) return;
        tickCounter++;
        if (tickCounter < config.intervalSeconds * 20) return;
        tickCounter = 0;

        for (ServerPlayer player : new ArrayList<>(server.getPlayerList().getPlayers())) {
            if (config.disabledPlayers.contains(player.getUUID().toString())) continue;
            try {
                giveCandies(player);
            } catch (Throwable t) {
                LOGGER.error("[AutoCandy] Error entregando caramelos a {}", player.getGameProfile().getName(), t);
            }
        }
    }

    private void giveCandies(ServerPlayer player) {
        for (AutoCandyConfig.CandyEntry entry : config.candies) {
            if (entry == null || entry.item == null || entry.amount <= 0) continue;

            ResourceLocation id = ResourceLocation.tryParse(entry.item);
            Optional<Item> item = id == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(id);
            if (item.isEmpty()) {
                if (warned.add(entry.item)) {
                    LOGGER.warn("[AutoCandy] El item '{}' no existe, se ignora (revisá config/autocandy.json)", entry.item);
                }
                continue;
            }

            ItemStack stack = new ItemStack(item.get(), entry.amount);
            player.getInventory().add(stack);
            if (!stack.isEmpty() && config.dropIfInventoryFull) {
                player.drop(stack, false);
            }
        }
    }
}
