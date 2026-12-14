package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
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

    /** Avec F3 : liste des joueurs proches avec la couronne Badboys. */
    private static void drawPlayers(DrawContext c, MinecraftClient mc) {
        int x = c.getScaledWindowWidth() - 6, y = c.getScaledWindowHeight() - 14, n = 0;
        Text crown = Text.literal("\uE000").setStyle(Style.EMPTY.withFont(new Identifier("badboys", "icons")));
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (n++ >= 12) break;
            Text line = Text.empty().append(crown).append(Text.literal(" " + p.getName().getString() + " (" + (int) mc.player.distanceTo(p) + "m)"));
            c.drawTextWithShadow(mc.textRenderer, line, x - mc.textRenderer.getWidth(line), y, 0xFFFFFFFF);
            y -= 12;
        }
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        long win = mc.getWindow().getHandle();
        lmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        rmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (lmb && !lastLmb && mc.currentScreen == null) clicks.addLast(System.currentTimeMillis());
        lastLmb = lmb;

        if (mc.inGameHud.getDebugHud().shouldShowDebugHud() && Modules.isOn("nametag")) drawPlayers(c, mc);
        boolean editing = mc.currentScreen instanceof BadboysScreen;   // menu ouvert : on entoure les modules déplaçables
        for (Module m : Modules.ALL) {
            if (!m.hud || !m.enabled) continue;
            m.draw(c, mc);
            if (editing) c.drawBorder(m.x - 2, m.y - 2, m.w + 4, m.h + 4, 0xAAB57BFF);
        }
    }
}
