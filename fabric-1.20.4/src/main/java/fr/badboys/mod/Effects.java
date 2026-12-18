package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.joml.Vector3f;
import java.util.Random;

/** Effets de particules autour de ton joueur (visibles par toi seulement). */
public class Effects {
    private static final Random R = new Random();
    private static int t;

    private static void dust(MinecraftClient mc, float r, float g, float b, double x, double y, double z, double vy) {
        mc.world.addParticle(new DustParticleEffect(new Vector3f(r, g, b), 1.1f), x, y, z, 0, vy, 0);
    }

    public static void tick(MinecraftClient mc) {
        String e = Cosmetics.get().effect;
        if (!Cosmetics.has(e) || mc.player == null || mc.world == null || !Modules.isOn("cosmetics")) return;
        ClientPlayerEntity p = mc.player;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        t++;
        if (e.startsWith("flame")) {
            boolean purple = e.equals("flame_purple");
            for (int i = 0; i < 2; i++) {
                double a = R.nextDouble() * Math.PI * 2, rad = 0.35 + R.nextDouble() * 0.15;
                dust(mc, purple ? 0.55f : 0.16f, purple ? 0.24f : 0.6f, 1f, x + Math.cos(a) * rad, y + R.nextDouble() * 1.7, z + Math.sin(a) * rad, 0.04);
            }
        } else if (e.equals("sparkles")) {
            if (t % 3 == 0) mc.world.addParticle(ParticleTypes.END_ROD, x + (R.nextDouble() - .5) * 1.6, y + R.nextDouble() * 2, z + (R.nextDouble() - .5) * 1.6, 0, 0.01, 0);
        } else if (e.equals("spiral")) {
            double a = t * 0.35, h = (t * 0.04) % 1.8;
            dust(mc, 0.55f, 0.24f, 1f, x + Math.cos(a) * 0.7, y + h, z + Math.sin(a) * 0.7, 0);
            dust(mc, 0.16f, 0.6f, 1f, x + Math.cos(a + Math.PI) * 0.7, y + h, z + Math.sin(a + Math.PI) * 0.7, 0);
        }
    }
}
