package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;
import java.util.ArrayDeque;
import java.util.Deque;

/** Affiche Keystrokes et le compteur de CPS. */
public class Hud {
    private final Deque<Long> clicks = new ArrayDeque<Long>();
    private boolean lastLmb;

    private int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        return clicks.size();
    }

    private void key(FontRenderer fr, int x, int y, int w, int h, String label, boolean down) {
        Gui.drawRect(x, y, x + w, y + h, down ? 0xAA8B3DFF : 0x88000000);
        fr.drawStringWithShadow(label, x + (w - fr.getStringWidth(label)) / 2f, y + (h - 8) / 2f, 0xFFFFFF);
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.hideGUI) return;
        boolean lmb = Mouse.isButtonDown(0), rmb = Mouse.isButtonDown(1);
        if (lmb && !lastLmb && mc.currentScreen == null) clicks.addLast(System.currentTimeMillis());
        lastLmb = lmb;

        FontRenderer fr = mc.fontRendererObj;
        int x = 10, y = 10;
        if (Config.keystrokes) {
            key(fr, x + 24, y, 22, 22, "W", mc.gameSettings.keyBindForward.isKeyDown());
            key(fr, x, y + 24, 22, 22, "A", mc.gameSettings.keyBindLeft.isKeyDown());
            key(fr, x + 24, y + 24, 22, 22, "S", mc.gameSettings.keyBindBack.isKeyDown());
            key(fr, x + 48, y + 24, 22, 22, "D", mc.gameSettings.keyBindRight.isKeyDown());
            key(fr, x, y + 48, 35, 20, "LMB", lmb);
            key(fr, x + 35, y + 48, 35, 20, "RMB", rmb);
            y += 72;
        }
        if (Config.cps) fr.drawStringWithShadow("CPS : " + cps(), x, y, 0xFFFFFF);
    }
}
