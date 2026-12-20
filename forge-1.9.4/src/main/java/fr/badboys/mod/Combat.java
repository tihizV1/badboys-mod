package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Suivi des coups : combo et reach. */
public class Combat {
    public static int combo;
    public static double reach;
    private static int lastHurt;
    private static long lastHit;

    @SubscribeEvent
    public void onAttack(AttackEntityEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.getEntityPlayer() != mc.thePlayer) return;
        combo++; lastHit = System.currentTimeMillis();
        reach = (mc.objectMouseOver != null && mc.objectMouseOver.hitVec != null)
            ? mc.objectMouseOver.hitVec.distanceTo(mc.thePlayer.getPositionEyes(1f)) : e.getTarget().getDistanceToEntity(mc.thePlayer);
    }

    public static void tick(Minecraft mc) {
        if (mc.thePlayer == null) return;
        int h = mc.thePlayer.hurtTime;
        if (h > 0 && lastHurt == 0) combo = 0;          // tu as été touché : le combo retombe
        lastHurt = h;
        if (combo > 0 && System.currentTimeMillis() - lastHit > 4000) combo = 0;
    }
}
