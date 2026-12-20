package fr.badboys.mod;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiWorldSelection;
import net.minecraft.client.renderer.GlStateManager;
import java.io.IOException;

/** Écran d'accueil Badboys : fond animé violet, couronne, boutons personnalisés. Remplace le menu principal de Minecraft. */
public class BadboysTitle extends GuiScreen {
    private static final String[] CROWN = {
        "X......X......X", "XX....XXX....XX", "XX...XXXXX...XX", "XXX.XXXXXXX.XXX", "XXXXXXXXXXXXXXX",
        "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX", "...............", "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX" };
    private static final String[] LABELS = { "Solo", "Multijoueur", "Options", "Badboys Client", "Quitter" };
    private static final int BW = 220, BH = 22, GAP = 6;

    private int top() { return Math.max(8, height / 2 - 112); }
    private int bx() { return (width - BW) / 2; }
    private int by(int i) { return top() + 82 + i * (BH + GAP); }
    private static boolean in(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        for (int y = 0; y < height; y += 4) {                       // dégradé vertical
            float t = y / (float) height;
            Gui.drawRect(0, y, width, y + 4, 0xFF000000 | ((int) (7 + 30 * t) << 16) | ((int) (5 + 8 * t) << 8) | (int) (18 + 70 * t));
        }
        long now = System.currentTimeMillis();                       // particules qui montent
        for (int i = 0; i < 36; i++) {
            long period = 6000L + i * 150L;
            float t = ((now + i * 1234L) % period) / (float) period;
            int x = Math.floorMod(i * 97 + (int) (Math.sin(now / 1500.0 + i) * 12), Math.max(1, width));
            int y = height - (int) (t * height), s = 2 + (i % 3), a = (int) ((1f - t) * 140);
            Gui.drawRect(x, y, x + s, y + s, (a << 24) | 0x8B3DFF);
        }
        int px = 3, x0 = (width - 15 * px) / 2, y0 = top();
        for (int r = 0; r < CROWN.length; r++)
            for (int col = 0; col < 15; col++)
                if (CROWN[r].charAt(col) == 'X') Gui.drawRect(x0 + col * px, y0 + r * px, x0 + (col + 1) * px, y0 + (r + 1) * px, 0xFF8B3DFF);
        GlStateManager.pushMatrix();
        GlStateManager.scale(2.5f, 2.5f, 1f);
        drawCenteredString(fontRendererObj, "BadBoys", (int) (width / 2 / 2.5f), (int) ((top() + 36) / 2.5f), 0xFFFFFFFF);
        GlStateManager.popMatrix();
        drawCenteredString(fontRendererObj, "Client", width / 2, top() + 62, 0xFFB57BFF);

        for (int i = 0; i < LABELS.length; i++) {
            boolean hover = in(mx, my, bx(), by(i), BW, BH);
            Gui.drawRect(bx(), by(i), bx() + BW, by(i) + BH, hover ? 0xEE5B21B6 : 0xCC171231);
            BadboysScreen.border(bx(), by(i), BW, BH, hover ? 0xFFB57BFF : 0xFF2A2250);
            drawCenteredString(fontRendererObj, LABELS[i], width / 2, by(i) + 7, 0xFFFFFFFF);
        }
        fontRendererObj.drawStringWithShadow("Badboys Client  |  Minecraft 1.9.4", 6, height - 14, 0xFF9A93C4);
        String name = mc.getSession().getUsername();
        fontRendererObj.drawStringWithShadow(name, width - 6 - fontRendererObj.getStringWidth(name), height - 14, 0xFF9A93C4);
    }

    @Override
    protected void mouseClicked(int mx, int my, int b) throws IOException {
        if (b == 0) {
            for (int i = 0; i < LABELS.length; i++) {
                if (!in(mx, my, bx(), by(i), BW, BH)) continue;
                switch (i) {
                    case 0: mc.displayGuiScreen(new GuiWorldSelection(this)); break;
                    case 1: mc.displayGuiScreen(new GuiMultiplayer(this)); break;
                    case 2: mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings)); break;
                    case 3: mc.displayGuiScreen(new BadboysScreen()); break;
                    default: mc.shutdown();
                }
                return;
            }
        }
        super.mouseClicked(mx, my, b);
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException { /* Échap ne ferme pas l'accueil */ }
}
