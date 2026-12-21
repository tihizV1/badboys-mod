package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiWorldSelection;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GlStateManager;

/** Branche les menus partagés sur Minecraft 1.9.4. */
final class ForgeUi {
    private ForgeUi() { }

    static final class G implements Gfx {
        private final Minecraft mc;
        private final int w, h;

        G(Minecraft mc, int w, int h) { this.mc = mc; this.w = w; this.h = h; }

        public int width() { return w; }
        public int height() { return h; }
        public void fill(int x1, int y1, int x2, int y2, int argb) { Gui.drawRect(x1, y1, x2, y2, argb); }
        public void text(String s, int x, int y, int argb) { mc.fontRendererObj.drawStringWithShadow(s, x, y, argb); }
        public int textWidth(String s) { return mc.fontRendererObj.getStringWidth(s); }
        public void textScaled(String s, float x, float y, float sc, int argb) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, 0f);
            GlStateManager.scale(sc, sc, 1f);
            mc.fontRendererObj.drawStringWithShadow(s, 0, 0, argb);
            GlStateManager.popMatrix();
        }
    }

    static final class N implements Nav {
        private final GuiScreen self, back;
        private final Minecraft mc = Minecraft.getMinecraft();

        N(GuiScreen self, GuiScreen back) { this.self = self; this.back = back; }

        public void singleplayer() { mc.displayGuiScreen(new GuiWorldSelection(self)); }
        public void multiplayer() { mc.displayGuiScreen(new GuiMultiplayer(self)); }
        public void options() { mc.displayGuiScreen(new GuiOptions(self, mc.gameSettings)); }
        public void quit() { mc.shutdown(); }
        public void mods(int tab) { mc.displayGuiScreen(new BadboysScreen(self, tab)); }
        public void resume() { mc.displayGuiScreen(null); }
        public void back() { mc.displayGuiScreen(back); }
        public void disconnect() {
            boolean local = mc.isIntegratedServerRunning();
            mc.theWorld.sendQuittingDisconnectingPacket();
            mc.loadWorld((WorldClient) null);
            if (local) mc.displayGuiScreen(new GuiMainMenu()); else mc.displayGuiScreen(new GuiMultiplayer(new GuiMainMenu()));
        }
        public String username() { return mc.getSession().getUsername(); }
        public String version() { return "Badboys Client  |  Minecraft 1.9.4"; }
        public boolean inWorld() { return mc.theWorld != null; }
    }
}
