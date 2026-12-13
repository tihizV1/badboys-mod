package fr.badboys.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Sauvegarde l'état (ON/OFF) et la position de chaque module dans config/badboys-client.json. */
public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("badboys-client.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static class Entry { boolean enabled; int x, y; }

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Map<String, Entry> d = GSON.fromJson(Files.readString(FILE), new TypeToken<Map<String, Entry>>() { }.getType());
            if (d == null) return;
            for (Module m : Modules.ALL) { Entry e = d.get(m.id); if (e != null) { m.enabled = e.enabled; m.x = e.x; m.y = e.y; } }
        } catch (Exception ignored) { }
    }

    public static void save() {
        Map<String, Entry> d = new LinkedHashMap<>();
        for (Module m : Modules.ALL) { Entry e = new Entry(); e.enabled = m.enabled; e.x = m.x; e.y = m.y; d.put(m.id, e); }
        try { Files.writeString(FILE, GSON.toJson(d)); } catch (Exception ignored) { }
    }
}
