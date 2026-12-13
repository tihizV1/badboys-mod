package fr.badboys.mod;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.HitResult;

/** Suivi des coups : combo et reach. */
public class Combat {
    public static int combo;
    public static double reach;
    private static int lastHurt;
    private static long lastHit;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (world.isClient && player == mc.player) {
                combo++; lastHit = System.currentTimeMillis();
                reach = (mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.ENTITY)
                    ? mc.crosshairTarget.getPos().distanceTo(player.getCameraPosVec(1f)) : player.distanceTo(entity);
            }
            return ActionResult.PASS;
        });
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) return;
        int h = mc.player.hurtTime;
        if (h > 0 && lastHurt == 0) combo = 0;          // tu as été touché : le combo retombe
        lastHurt = h;
        if (combo > 0 && System.currentTimeMillis() - lastHit > 4000) combo = 0;
    }
}
