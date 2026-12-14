package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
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

    /** Avec F3 : liste des joueurs proches avec la couronne Badboys. */
    private void drawPlayers(Minecraft mc) {
        ScaledResolution sr = new ScaledResolution(mc);
        int x = sr.getScaledWidth() - 6, y = sr.getScaledHeight() - 14, n = 0;
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            if (n++ >= 12) break;
            String s = p.getName() + " (" + (int) p.getDistanceToEntity(mc.thePlayer) + "m)";
            int w = mc.fontRendererObj.getStringWidth(s);
            mc.fontRendererObj.drawStringWithShadow(s, x - w, y, 0xFFFFFFFF);
            GlStateManager.enableBlend();
            GlStateManager.color(1f, 1f, 1f, 1f);
            mc.getTextureManager().bindTexture(Nametag.CROWN);
            Gui.drawModalRectWithCustomSizedTexture(x - w - 12, y - 1, 0, 0, 10, 10, 10, 10);
            y -= 12;
        }
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.hideGUI) return;
        lmb = Mouse.isButtonDown(0); rmb = Mouse.isButtonDown(1);
        if (lmb && !lastLmb && mc.currentScreen == null) clicks.addLast(System.currentTimeMillis());
        lastLmb = lmb;

        if (mc.gameSettings.showDebugInfo && Modules.isOn("nametag")) drawPlayers(mc);
        boolean editing = mc.currentScreen instanceof BadboysScreen;
        for (Module m : Modules.ALL) {
            if (!m.hud || !m.enabled) continue;
            m.draw(mc);
            if (editing) BadboysScreen.border(m.x - 2, m.y - 2, m.w + 4, m.h + 4, 0xAAB57BFF);
        }
    }
}
