package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.Deque;

/** Affiche Keystrokes et le compteur de CPS. */
public class Hud {
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean lastLmb;

    private static int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        return clicks.size();
    }

    private static void key(DrawContext c, TextRenderer tr, int x, int y, int w, int h, String label, boolean down) {
        c.fill(x, y, x + w, y + h, down ? 0xAA8B3DFF : 0x88000000);
        c.drawCenteredTextWithShadow(tr, label, x + w / 2, y + (h - 8) / 2, 0xFFFFFF);
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        long win = mc.getWindow().getHandle();
        boolean lmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (lmb && !lastLmb && mc.currentScreen == null) clicks.addLast(System.currentTimeMillis());
        lastLmb = lmb;

        TextRenderer tr = mc.textRenderer;
        int x = 10, y = 10;
        if (Config.keystrokes) {
            key(c, tr, x + 24, y, 22, 22, "W", mc.options.forwardKey.isPressed());
            key(c, tr, x, y + 24, 22, 22, "A", mc.options.leftKey.isPressed());
            key(c, tr, x + 24, y + 24, 22, 22, "S", mc.options.backKey.isPressed());
            key(c, tr, x + 48, y + 24, 22, 22, "D", mc.options.rightKey.isPressed());
            key(c, tr, x, y + 48, 35, 20, "LMB", lmb);
            key(c, tr, x + 35, y + 48, 35, 20, "RMB", rmb);
            y += 72;
        }
        if (Config.cps) c.drawTextWithShadow(tr, "CPS : " + cps(), x, y, 0xFFFFFF);
    }
}
