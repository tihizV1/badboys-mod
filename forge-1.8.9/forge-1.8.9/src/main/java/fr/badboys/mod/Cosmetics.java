package fr.badboys.mod;

import com.google.gson.Gson;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Sélection de cosmétiques, lue dans config/badboys-cosmetics.json (écrit par le launcher) et rechargée toutes les 2 s. */
public class Cosmetics {
    public static class Sel { public String cape = "", hat = "", wings = "", effect = ""; }

    private static File file;
    private static long lastCheck, lastMod = -1;
    private static Sel sel = new Sel();

    public static void init(File f) { file = f; reload(); }

    public static Sel get() {
        long now = System.currentTimeMillis();
        if (file != null && now - lastCheck > 2000) {
            lastCheck = now;
            if (file.lastModified() != lastMod) reload();
        }
        return sel;
    }

    public static boolean has(String id) { return id != null && id.length() > 0; }

    private static void reload() {
        try {
            if (!file.exists()) { sel = new Sel(); lastMod = -1; return; }
            lastMod = file.lastModified();
            Sel s = new Gson().fromJson(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8), Sel.class);
            sel = s == null ? new Sel() : s;
        } catch (Exception ignored) { }
    }
}
