package fr.badboys.mod;

import java.util.ArrayList;
import java.util.List;

/** Menu principal façon Lunar : logo, JOUEUR UNIQUE, MULTIJOUEUR, petits boutons en bas. */
public class TitleUi {
    private static class Btn { int x, y, w, h, id; String label; String[] icon; }

    private final Nav nav;
    private final List<Btn> btns = new ArrayList<Btn>();

    public TitleUi(Nav nav) { this.nav = nav; }

    private void add(int x, int y, int w, int h, int id, String label, String[] icon) {
        Btn b = new Btn(); b.x = x; b.y = y; b.w = w; b.h = h; b.id = id; b.label = label; b.icon = icon; btns.add(b);
    }

    private int top(Gfx g) { return Math.max(8, g.height() / 2 - 118); }

    private void layout(Gfx g) {
        btns.clear();
        int W = g.width(), H = g.height(), bw = Math.min(300, W - 40), bx = (W - bw) / 2, b1 = top(g) + 98;
        add(bx, b1, bw, 24, 0, "JOUEUR UNIQUE", null);
        add(bx, b1 + 30, bw, 24, 1, "MULTIJOUEUR", null);
        int s = 30, gap = 8, ix = (W - (3 * s + 2 * gap)) / 2, iy = H - 44;
        add(ix, iy, s, s, 2, null, Ui.I_GEAR);
        add(ix + s + gap, iy, s, s, 3, null, Ui.I_SHIRT);
        add(ix + 2 * (s + gap), iy, s, s, 4, null, Ui.I_MODS);
        add(14, 14, 28, 28, 5, null, Ui.I_USER);
        add(W - 42, 14, 28, 28, 6, null, Ui.I_X);
    }

    public void render(Gfx g, int mx, int my) {
        layout(g);
        Ui.background(g);
        int W = g.width(), H = g.height(), top = top(g);
        Ui.crown(g, W / 2, top, 5, Ui.ACC);
        String t = "BADBOYS CLIENT";
        g.textScaled(t, W / 2f - g.textWidth(t), top + 58, 2f, Ui.WHITE);
        for (Btn b : btns) {
            boolean h = Ui.in(mx, my, b.x, b.y, b.w, b.h);
            if (b.label != null) Ui.button(g, b.x, b.y, b.w, b.h, b.label, h); else Ui.iconButton(g, b.x, b.y, b.w, b.icon, h);
            if (h && b.id == 5) g.text(nav.username(), b.x + b.w + 8, b.y + 10, Ui.WHITE);
        }
        g.text(nav.version(), 8, H - 12, Ui.MUTE);
        String cp = "Copyright Mojang Studios. Do not distribute!";
        g.text(cp, W - 8 - g.textWidth(cp), H - 12, Ui.MUTE);
    }

    public boolean click(int mx, int my, int button) {
        if (button != 0) return false;
        for (Btn b : btns) {
            if (!Ui.in(mx, my, b.x, b.y, b.w, b.h)) continue;
            switch (b.id) {
                case 0: nav.singleplayer(); break;
                case 1: nav.multiplayer(); break;
                case 2: nav.options(); break;
                case 3: nav.mods(3); break;
                case 4: nav.mods(0); break;
                case 6: nav.quit(); break;
                default: break;
            }
            return true;
        }
        return false;
    }
}
