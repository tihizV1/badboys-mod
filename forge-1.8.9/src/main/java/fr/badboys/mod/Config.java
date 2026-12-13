package fr.badboys.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Réglages des modules, sauvegardés dans config/badboys.json. */
public class Config {
    public static boolean keystrokes = true, cps = true, toggleSprint = true, fullbright = false;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Data { boolean keystrokes = true, cps = true, toggleSprint = true, fullbright = false; }

    private static File file() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        dir.mkdirs();
        return new File(dir, "badboys.json");
    }

    public static void load() {
        try {
            File f = file();
            if (!f.exists()) return;
            Data d = GSON.fromJson(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8), Data.class);
            keystrokes = d.keystrokes; cps = d.cps; toggleSprint = d.toggleSprint; fullbright = d.fullbright;
        } catch (Exception ignored) { }
    }

    public static void save() {
        Data d = new Data();
        d.keystrokes = keystrokes; d.cps = cps; d.toggleSprint = toggleSprint; d.fullbright = fullbright;
        try { Files.write(file().toPath(), GSON.toJson(d).getBytes(StandardCharsets.UTF_8)); } catch (Exception ignored) { }
    }
}
