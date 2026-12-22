package ru.talismanswap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Настройки в config/talismanswap.json. Клавиши хранит сам Minecraft в options.txt. */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("talismanswap.json");

    public SwapMode mode = SwapMode.TALISMAN_SPHERE;
    /** Часть названия первого предмета; пусто = любой подходящий. */
    public String firstName = "";
    /** Часть названия второго предмета; пусто = любой подходящий. */
    public String secondName = "";

    public static Config load() {
        if (Files.exists(PATH)) {
            try {
                Config config = GSON.fromJson(Files.readString(PATH, StandardCharsets.UTF_8), Config.class);
                if (config != null) {
                    if (config.mode == null) config.mode = SwapMode.TALISMAN_SPHERE;
                    if (config.firstName == null) config.firstName = "";
                    if (config.secondName == null) config.secondName = "";
                    return config;
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("[TalismanSwap] Не удалось прочитать конфиг: " + e);
            }
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(PATH, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[TalismanSwap] Не удалось сохранить конфиг: " + e);
        }
    }
}
