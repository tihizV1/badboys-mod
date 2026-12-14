package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;

/** Freelook : maintiens la touche (Alt gauche) pour tourner la caméra autour de toi sans changer ta direction. */
public class Freelook {
    public static boolean active;
    public static float yaw, pitch;
    private static Perspective prevView;
    private static float sy, sp, spy, spp;
    private static boolean swapped;

    public static void tick(MinecraftClient mc) {
        boolean want = mc.player != null && Modules.isOn("freelook") && BadboysMod.freelookKey.isPressed() && mc.currentScreen == null;
        if (want && !active) {
            active = true; yaw = mc.player.getYaw(); pitch = mc.player.getPitch();
            prevView = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (!want && active) {
            active = false;
            if (prevView != null) mc.options.setPerspective(prevView);
        }
    }

    /** Pendant le calcul de la caméra uniquement : on remplace temporairement la rotation du joueur. */
    public static void swapIn(Entity e) {
        sy = e.getYaw(); sp = e.getPitch(); spy = e.prevYaw; spp = e.prevPitch;
        e.setYaw(yaw); e.setPitch(pitch); e.prevYaw = yaw; e.prevPitch = pitch;
        swapped = true;
    }

    public static void swapOut(Entity e) {
        if (!swapped) return;
        e.setYaw(sy); e.setPitch(sp); e.prevYaw = spy; e.prevPitch = spp;
        swapped = false;
    }
}
