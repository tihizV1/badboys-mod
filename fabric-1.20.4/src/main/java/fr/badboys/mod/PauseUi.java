package fr.badboys.mod;

import java.util.ArrayList;
import java.util.List;

/** Menu pause façon Lunar : logo, bouton RÉGLAGES entouré de deux boutons icône, retour au jeu. */
public class PauseUi {
    private static class Btn { int x, y, w, h, id; String label; String[] icon; }

    private final Nav nav;
    private final List<Btn> btns = new ArrayList<Btn>();

    public PauseUi(Nav nav) { this.nav = nav; }

    private void add(int x, int y, int w, int h, int id, String label, String[] icon) {
        Btn b = new Btn(); b.x = x; b.y = y; b.w = w; b.h = h; b.id = id; b.label = label; b.icon = icon; btns.add(b);
    }

    private int top(Gfx g) { return Math.max(8, g.height() / 2 - 100); }

    private void layout(Gfx g) {
        btns.clear();
        int W = g.width(), H = g.height(), y = top(g) + 84, bw = Math.min(200, W - 120);
        add((W - bw) / 2, y, bw, 30, 0, "RÉGLAGES", null);
        add((W - bw) / 2 - 38, y, 30, 30, 1, null, Ui.I_GEAR);
        add((W + bw) / 2 + 8, y, 30, 30, 2, null, Ui.I_DOOR);
        add((W - bw) / 2, y + 38, bw, 22, 3, "RETOUR AU JEU", null);
        add(14, H - 44, 28, 28, 4, null, Ui.I_HELP);
        add(50, H - 44, 28, 28, 5, null, Ui.I_EYE);
    }

    public void render(Gfx g, int mx, int my) {
        layout(g);
        int W = g.width(), top = top(g);
        g.fill(0, 0, W, g.height(), 0xAA05030C);
        Ui.crown(g, W / 2, top, 4, Ui.ACC);
        String t = "BADBOYS CLIENT";
        g.textScaled(t, W / 2f - g.textWidth(t), top + 46, 2f, Ui.WHITE);
        for (Btn b : btns) {
            boolean h = Ui.in(mx, my, b.x, b.y, b.w, b.h);
            if (b.label != null) Ui.button(g, b.x, b.y, b.w, b.h, b.label, h); else Ui.iconButton(g, b.x, b.y, b.w, b.icon, h);
            if (h && b.id == 2) g.text("Quitter la partie", b.x, b.y + b.h + 4, Ui.MUTE);
            if (h && b.id == 1) g.text("Options", b.x, b.y + b.h + 4, Ui.MUTE);
            if (h && b.id == 5) g.text("Éditer le HUD", b.x, b.y - 11, Ui.MUTE);
            if (h && b.id == 4) g.text("Touches et aide", b.x, b.y - 11, Ui.MUTE);
        }
    }

    public boolean click(int mx, int my, int button) {
        if (button != 0) return false;
        for (Btn b : btns) {
            if (!Ui.in(mx, my, b.x, b.y, b.w, b.h)) continue;
            switch (b.id) {
                case 0: nav.mods(0); break;
                case 1: nav.options(); break;
                case 2: nav.disconnect(); break;
                case 3: nav.resume(); break;
                case 4: nav.mods(1); break;
                case 5: nav.mods(10); break;
                default: break;
            }
            return true;
        }
        return false;
    }
}
