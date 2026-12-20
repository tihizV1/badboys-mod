package fr.badboys.mod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

/** Écran d'accueil Badboys : fond animé violet, couronne, boutons personnalisés. Remplace le menu principal de Minecraft. */
public class BadboysTitleScreen extends Screen {
    private static final String[] CROWN = {
        "X......X......X", "XX....XXX....XX", "XX...XXXXX...XX", "XXX.XXXXXXX.XXX", "XXXXXXXXXXXXXXX",
        "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX", "...............", "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX" };
    private static final String[] LABELS = { "Solo", "Multijoueur", "Options", "Badboys Client", "Quitter" };
    private static final int BW = 220, BH = 22, GAP = 6;

    public BadboysTitleScreen() { super(Text.literal("Badboys")); }

    private int top() { return Math.max(8, height / 2 - 112); }
    private int bx() { return (width - BW) / 2; }
    private int by(int i) { return top() + 82 + i * (BH + GAP); }
    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float d) {
        for (int y = 0; y < height; y += 4) {                       // dégradé vertical
            float t = y / (float) height;
            c.fill(0, y, width, y + 4, 0xFF000000 | ((int) (7 + 30 * t) << 16) | ((int) (5 + 8 * t) << 8) | (int) (18 + 70 * t));
        }
        long now = System.currentTimeMillis();                       // particules qui montent
        for (int i = 0; i < 36; i++) {
            long period = 6000L + i * 150L;
            float t = ((now + i * 1234L) % period) / (float) period;
            int x = Math.floorMod(i * 97 + (int) (Math.sin(now / 1500.0 + i) * 12), Math.max(1, width));
            int y = height - (int) (t * height), s = 2 + (i % 3), a = (int) ((1f - t) * 140);
            c.fill(x, y, x + s, y + s, (a << 24) | 0x8B3DFF);
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float d) {
        super.render(c, mx, my, d);
        int px = 3, x0 = (width - 15 * px) / 2, y0 = top();
        for (int r = 0; r < CROWN.length; r++)
            for (int col = 0; col < 15; col++)
                if (CROWN[r].charAt(col) == 'X') c.fill(x0 + col * px, y0 + r * px, x0 + (col + 1) * px, y0 + (r + 1) * px, 0xFF8B3DFF);
        c.getMatrices().push();
        c.getMatrices().scale(2.5f, 2.5f, 1f);
        c.drawCenteredTextWithShadow(textRenderer, "BadBoys", (int) (width / 2 / 2.5f), (int) ((top() + 36) / 2.5f), 0xFFFFFFFF);
        c.getMatrices().pop();
        c.drawCenteredTextWithShadow(textRenderer, "Client", width / 2, top() + 62, 0xFFB57BFF);

        for (int i = 0; i < LABELS.length; i++) {
            boolean hover = in(mx, my, bx(), by(i), BW, BH);
            c.fill(bx(), by(i), bx() + BW, by(i) + BH, hover ? 0xEE5B21B6 : 0xCC171231);
            c.drawBorder(bx(), by(i), BW, BH, hover ? 0xFFB57BFF : 0xFF2A2250);
            c.drawCenteredTextWithShadow(textRenderer, LABELS[i], width / 2, by(i) + 7, 0xFFFFFFFF);
        }
        c.drawTextWithShadow(textRenderer, "Badboys Client  |  Minecraft 1.20.4", 6, height - 14, 0xFF9A93C4);
        c.drawTextWithShadow(textRenderer, client.getSession().getUsername(), width - 6 - textRenderer.getWidth(client.getSession().getUsername()), height - 14, 0xFF9A93C4);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (b == 0) {
            for (int i = 0; i < LABELS.length; i++) {
                if (!in(mx, my, bx(), by(i), BW, BH)) continue;
                switch (i) {
                    case 0: client.setScreen(new SelectWorldScreen(this)); break;
                    case 1: client.setScreen(new MultiplayerScreen(this)); break;
                    case 2: client.setScreen(new OptionsScreen(this, client.options)); break;
                    case 3: client.setScreen(new BadboysScreen()); break;
                    default: client.scheduleStop();
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
