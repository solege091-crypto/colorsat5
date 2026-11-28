package com.colorsat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SatConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("colorsat.json");
    private static SatConfig instance = new SatConfig();

    public boolean enabled = true;
    /** 0.0 = siyah-beyaz, 1.0 = normal, 2.0 = çok canlı */
    public float saturation = 1.5f;

    public static SatConfig get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                SatConfig c = GSON.fromJson(Files.readString(FILE), SatConfig.class);
                if (c != null) {
                    c.saturation = Math.max(0f, Math.min(2f, c.saturation));
                    instance = c;
                }
            } else {
                save();
            }
        } catch (Exception e) {
            ColorSatClient.LOGGER.error("Config okunamadı", e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            ColorSatClient.LOGGER.error("Config kaydedilemedi", e);
        }
    }
}
