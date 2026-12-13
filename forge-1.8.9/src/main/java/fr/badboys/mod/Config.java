package fr.badboys.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

/** Sauvegarde l'état (ON/OFF) et la position de chaque module dans config/badboys-client.json. */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static class Entry { boolean enabled; int x, y; }

    private static File file() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        dir.mkdirs();
        return new File(dir, "badboys-client.json");
    }

    public static void load() {
        try {
            File f = file();
            if (!f.exists()) return;
            Map<String, Entry> d = GSON.fromJson(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8),
                new TypeToken<Map<String, Entry>>() { }.getType());
            if (d == null) return;
            for (Module m : Modules.ALL) { Entry e = d.get(m.id); if (e != null) { m.enabled = e.enabled; m.x = e.x; m.y = e.y; } }
        } catch (Exception ignored) { }
    }

    public static void save() {
        Map<String, Entry> d = new LinkedHashMap<String, Entry>();
        for (Module m : Modules.ALL) { Entry e = new Entry(); e.enabled = m.enabled; e.x = m.x; e.y = m.y; d.put(m.id, e); }
        try { Files.write(file().toPath(), GSON.toJson(d).getBytes(StandardCharsets.UTF_8)); } catch (Exception ignored) { }
    }
}
