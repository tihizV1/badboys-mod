package fr.badboys.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Réglages des modules, sauvegardés dans config/badboys.json. */
public class Config {
    public static boolean keystrokes = true, cps = true, toggleSprint = true, fullbright = false;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("badboys.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Data { boolean keystrokes = true, cps = true, toggleSprint = true, fullbright = false; }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            keystrokes = d.keystrokes; cps = d.cps; toggleSprint = d.toggleSprint; fullbright = d.fullbright;
        } catch (Exception ignored) { }
    }

    public static void save() {
        Data d = new Data();
        d.keystrokes = keystrokes; d.cps = cps; d.toggleSprint = toggleSprint; d.fullbright = fullbright;
        try { Files.writeString(FILE, GSON.toJson(d)); } catch (IOException ignored) { }
    }
}
