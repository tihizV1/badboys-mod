package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

/** Branche les menus partagés sur Minecraft 1.20.4. */
final class FabricUi {
    private FabricUi() { }

    static final class G implements Gfx {
        private final DrawContext c;
        private final TextRenderer tr;
        private final int w, h;

        G(DrawContext c, TextRenderer tr, int w, int h) { this.c = c; this.tr = tr; this.w = w; this.h = h; }

        public int width() { return w; }
        public int height() { return h; }
        public void fill(int x1, int y1, int x2, int y2, int argb) { c.fill(x1, y1, x2, y2, argb); }
        public void text(String s, int x, int y, int argb) { c.drawTextWithShadow(tr, s, x, y, argb); }
        public int textWidth(String s) { return tr.getWidth(s); }
        public void textScaled(String s, float x, float y, float sc, int argb) {
            MatrixStack m = c.getMatrices();
            m.push();
            m.translate(x, y, 0f);
            m.scale(sc, sc, 1f);
            c.drawTextWithShadow(tr, s, 0, 0, argb);
            m.pop();
        }
    }

    static final class N implements Nav {
        private final Screen self, back;
        private final MinecraftClient mc = MinecraftClient.getInstance();

        N(Screen self, Screen back) { this.self = self; this.back = back; }

        public void singleplayer() { mc.setScreen(new SelectWorldScreen(self)); }
        public void multiplayer() { mc.setScreen(new MultiplayerScreen(self)); }
        public void options() { mc.setScreen(new OptionsScreen(self, mc.options)); }
        public void quit() { mc.scheduleStop(); }
        public void mods(int tab) { mc.setScreen(new BadboysScreen(self, tab)); }
        public void resume() { mc.setScreen(null); }
        public void back() { mc.setScreen(back); }
        public void disconnect() {
            boolean local = mc.isInSingleplayer();
            if (mc.world != null) mc.world.disconnect();
            if (local) mc.disconnect(new MessageScreen(Text.translatable("menu.savingLevel"))); else mc.disconnect();
            TitleScreen title = new TitleScreen();
            if (local) mc.setScreen(title); else mc.setScreen(new MultiplayerScreen(title));
        }
        public String username() { return mc.getSession().getUsername(); }
        public String version() { return "Badboys Client  |  Minecraft 1.20.4"; }
        public boolean inWorld() { return mc.world != null; }
    }
}
