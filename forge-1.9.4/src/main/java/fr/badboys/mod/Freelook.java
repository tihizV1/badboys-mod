package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Freelook : maintiens Alt gauche pour tourner la caméra autour de toi sans changer ta direction.
 * Astuce : au début de chaque image on échange la rotation du joueur avec celle de la caméra
 * (la souris modifie donc la caméra), et on remet la vraie rotation à la fin de l'image.
 */
public class Freelook {
    private boolean active, swapped;
    private float camYaw, camPitch, ry, rp, pry, prp;
    private int prevView;

    @SubscribeEvent
    public void onRender(TickEvent.RenderTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        if (e.phase == TickEvent.Phase.START) {
            boolean want = p != null && Modules.isOn("freelook") && BadboysMod.FREELOOK_KEY.isKeyDown() && mc.currentScreen == null;
            if (want && !active) {
                active = true; camYaw = p.rotationYaw; camPitch = p.rotationPitch;
                prevView = mc.gameSettings.thirdPersonView; mc.gameSettings.thirdPersonView = 1;
            } else if (!want && active) {
                active = false; mc.gameSettings.thirdPersonView = prevView;
            }
            if (active && p != null) {
                ry = p.rotationYaw; rp = p.rotationPitch; pry = p.prevRotationYaw; prp = p.prevRotationPitch;
                p.rotationYaw = p.prevRotationYaw = camYaw;
                p.rotationPitch = p.prevRotationPitch = camPitch;
                swapped = true;
            }
        } else if (swapped) {
            swapped = false;
            if (p == null) return;
            camYaw = p.rotationYaw; camPitch = p.rotationPitch;
            p.rotationYaw = ry; p.rotationPitch = rp; p.prevRotationYaw = pry; p.prevRotationPitch = prp;
        }
    }
}
