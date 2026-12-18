package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumParticleTypes;
import java.util.Random;

/** Effets de particules autour de ton joueur (visibles par toi seulement). */
public class Effects {
    private static final Random R = new Random();
    private static int t;

    private static void dust(Minecraft mc, float r, float g, float b, double x, double y, double z) {
        mc.theWorld.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, r, g, b);   // en 1.8, la vitesse sert de couleur
    }

    public static void tick(Minecraft mc) {
        String e = Cosmetics.get().effect;
        if (!Cosmetics.has(e) || mc.thePlayer == null || mc.theWorld == null || !Modules.isOn("cosmetics")) return;
        double x = mc.thePlayer.posX, y = mc.thePlayer.posY, z = mc.thePlayer.posZ;
        t++;
        if (e.startsWith("flame")) {
            boolean purple = e.equals("flame_purple");
            for (int i = 0; i < 2; i++) {
                double a = R.nextDouble() * Math.PI * 2, rad = 0.35 + R.nextDouble() * 0.15;
                dust(mc, purple ? 0.55f : 0.16f, purple ? 0.24f : 0.6f, 1f, x + Math.cos(a) * rad, y + R.nextDouble() * 1.7, z + Math.sin(a) * rad);
            }
        } else if (e.equals("sparkles")) {
            if (t % 3 == 0) mc.theWorld.spawnParticle(EnumParticleTypes.CRIT_MAGIC, x + (R.nextDouble() - .5) * 1.6, y + R.nextDouble() * 2, z + (R.nextDouble() - .5) * 1.6, 0, 0.05, 0);
        } else if (e.equals("spiral")) {
            double a = t * 0.35, h = (t * 0.04) % 1.8;
            dust(mc, 0.55f, 0.24f, 1f, x + Math.cos(a) * 0.7, y + h, z + Math.sin(a) * 0.7);
            dust(mc, 0.16f, 0.6f, 1f, x + Math.cos(a + Math.PI) * 0.7, y + h, z + Math.sin(a + Math.PI) * 0.7);
        }
    }
}
