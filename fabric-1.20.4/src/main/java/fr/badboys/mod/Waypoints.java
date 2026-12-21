package fr.badboys.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Points de repère sauvegardés dans config/badboys-waypoints.json. */
public class Waypoints {
    public static class Wp { public String name; public int x, y, z; }
    public static final List<Wp> LIST = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("badboys-waypoints.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            List<Wp> d = GSON.fromJson(Files.readString(FILE), new TypeToken<List<Wp>>() { }.getType());
            if (d != null) { LIST.clear(); LIST.addAll(d); }
        } catch (Exception ignored) { }
    }

    public static void save() { try { Files.writeString(FILE, GSON.toJson(LIST)); } catch (Exception ignored) { } }

    public static void addHereNow() { addHere(MinecraftClient.getInstance()); }

    public static void addHere(MinecraftClient mc) {
        if (mc.player == null) return;
        Wp p = new Wp();
        p.name = "Point " + (LIST.size() + 1);
        p.x = mc.player.getBlockX(); p.y = mc.player.getBlockY(); p.z = mc.player.getBlockZ();
        LIST.add(p); save();
        mc.player.sendMessage(Text.literal("Waypoint ajouté : " + p.name), true);
    }

    /** Flèche (ASCII) indiquant où se trouve le point par rapport à ta direction. */
    public static String arrow(double dx, double dz, float yaw) {
        double rel = MathHelper.wrapDegrees((float) (Math.toDegrees(Math.atan2(-dx, dz)) - yaw));
        return Math.abs(rel) < 45 ? "^" : rel >= 45 && rel < 135 ? ">" : rel <= -45 && rel > -135 ? "<" : "v";
    }
}
