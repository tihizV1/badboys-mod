package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;
import java.util.ArrayDeque;
import java.util.Deque;

/** Dessine tous les modules HUD actifs à leur position. */
public class Hud {
    public static boolean lmb, rmb;
    private static final Deque<Long> clicks = new ArrayDeque<Long>();
    private static boolean lastLmb;

    public static int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        return clicks.size();
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.hideGUI) return;
        lmb = Mouse.isButtonDown(0); rmb = Mouse.isButtonDown(1);
        if (lmb && !lastLmb && mc.currentScreen == null) clicks.addLast(System.currentTimeMillis());
        lastLmb = lmb;

        boolean editing = mc.currentScreen instanceof BadboysScreen;
        for (Module m : Modules.ALL) {
            if (!m.hud || !m.enabled) continue;
            m.draw(mc);
            if (editing) BadboysScreen.border(m.x - 2, m.y - 2, m.w + 4, m.h + 4, 0xAAB57BFF);
        }
    }
}
