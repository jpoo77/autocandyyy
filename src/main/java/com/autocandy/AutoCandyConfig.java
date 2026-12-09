package com.autocandy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Configuración guardada en config/autocandy.json */
public class AutoCandyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autocandy.json");

    public static class CandyEntry {
        /** ID del item, por ejemplo cobblemon:exp_candy_m */
        public String item;
        /** Cantidad que se entrega en cada intervalo. */
        public int amount;

        public CandyEntry() {}
        public CandyEntry(String item, int amount) { this.item = item; this.amount = amount; }
    }

    /** Interruptor global (solo ops: /autocandy server on|off). */
    public boolean enabled = true;
    /** Cada cuántos segundos se entregan los caramelos. */
    public int intervalSeconds = 60;
    /** Si el inventario está lleno, tirar los caramelos al suelo junto al jugador. */
    public boolean dropIfInventoryFull = true;
    /** Qué caramelos se entregan en cada intervalo. */
    public List<CandyEntry> candies = new ArrayList<>(List.of(new CandyEntry("cobblemon:exp_candy_m", 1)));
    /** UUID de jugadores que lo desactivaron para sí mismos (/autocandy off). */
    public List<String> disabledPlayers = new ArrayList<>();

    public static AutoCandyConfig load() {
        AutoCandyConfig cfg = null;
        try {
            if (Files.exists(FILE)) {
                cfg = GSON.fromJson(Files.readString(FILE), AutoCandyConfig.class);
            }
        } catch (Exception e) {
            AutoCandyMod.LOGGER.error("[AutoCandy] No se pudo leer la config, uso valores por defecto", e);
        }
        if (cfg == null) cfg = new AutoCandyConfig();
        if (cfg.disabledPlayers == null) cfg.disabledPlayers = new ArrayList<>();
        if (cfg.candies == null) cfg.candies = new ArrayList<>();
        if (cfg.intervalSeconds < 1) cfg.intervalSeconds = 1;
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            AutoCandyMod.LOGGER.error("[AutoCandy] No se pudo guardar la config", e);
        }
    }
}
