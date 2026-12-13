package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.Deque;

/** Dessine tous les modules HUD actifs à leur position. */
public class Hud {
    public static boolean lmb, rmb;
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean lastLmb;

    public static int cps() {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        return clicks.size();
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        long win = mc.getWindow().getHandle();
        lmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        rmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (lmb && !lastLmb && mc.currentScreen == null) clicks.addLast(System.currentTimeMillis());
        lastLmb = lmb;

        boolean editing = mc.currentScreen instanceof BadboysScreen;   // menu ouvert : on entoure les modules déplaçables
        for (Module m : Modules.ALL) {
            if (!m.hud || !m.enabled) continue;
            m.draw(c, mc);
            if (editing) c.drawBorder(m.x - 2, m.y - 2, m.w + 4, m.h + 4, 0xAAB57BFF);
        }
    }
}
