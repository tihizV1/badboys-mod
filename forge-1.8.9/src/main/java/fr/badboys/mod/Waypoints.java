package fr.badboys.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Points de repère sauvegardés dans config/badboys-waypoints.json. */
public class Waypoints {
    public static class Wp { public String name; public int x, y, z; }
    public static final List<Wp> LIST = new ArrayList<Wp>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static File file() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        dir.mkdirs();
        return new File(dir, "badboys-waypoints.json");
    }

    public static void load() {
        try {
            File f = file();
            if (!f.exists()) return;
            List<Wp> d = GSON.fromJson(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8), new TypeToken<List<Wp>>() { }.getType());
            if (d != null) { LIST.clear(); LIST.addAll(d); }
        } catch (Exception ignored) { }
    }

    public static void save() {
        try { Files.write(file().toPath(), GSON.toJson(LIST).getBytes(StandardCharsets.UTF_8)); } catch (Exception ignored) { }
    }

    public static void addHereNow() { addHere(Minecraft.getMinecraft()); }

    public static void addHere(Minecraft mc) {
        if (mc.thePlayer == null) return;
        Wp p = new Wp();
        p.name = "Point " + (LIST.size() + 1);
        p.x = (int) Math.floor(mc.thePlayer.posX); p.y = (int) Math.floor(mc.thePlayer.posY); p.z = (int) Math.floor(mc.thePlayer.posZ);
        LIST.add(p); save();
        mc.thePlayer.addChatMessage(new ChatComponentText("Waypoint ajoute : " + p.name));
    }

    /** Flèche (ASCII) indiquant où se trouve le point par rapport à ta direction. */
    public static String arrow(double dx, double dz, float yaw) {
        double rel = MathHelper.wrapAngleTo180_float((float) (Math.toDegrees(Math.atan2(-dx, dz)) - yaw));
        return Math.abs(rel) < 45 ? "^" : rel >= 45 && rel < 135 ? ">" : rel <= -45 && rel > -135 ? "<" : "v";
    }
}
