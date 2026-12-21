package fr.badboys.mod;

import java.util.ArrayList;
import java.util.List;

/** Menu des mods façon Lunar : onglets, filtres, recherche, cartes avec bouton ENABLED / DISABLED. */
public class ModMenuUi {
    private static final String[] TABS = { "MODS", "RÉGLAGES", "WAYPOINTS", "COSMÉTIQUES" };
    private static final String[] FILTERS = { "TOUT", "HUD", "VISUELS", "COMBAT" };
    private static final int CARD_H = 82, GAP = 6, ON = 0xFF8B3DFF, OFF = 0xFF8A1C3C;

    private final Nav nav;
    private int tab, filter, scroll, maxScroll, rowsPerPage = 1;
    private int W, H, px, py, pw, ph, lw, x1, rw, y0, cardY0, cardW, searchX, searchW;
    private final int[] tabX = new int[4], tabW = new int[4], fX = new int[4], fW = new int[4];
    private String query = "";
    private boolean focus, editHud;
    private Module dragging;
    private int ddx, ddy;

    public ModMenuUi(Nav nav, int startTab) {
        this.nav = nav;
        if (startTab == 10) editHud = true; else tab = Ui.clamp(startTab, 0, 3);
    }

    private List<Module> visible() {
        List<Module> out = new ArrayList<Module>();
        String q = query.toLowerCase();
        for (Module m : Modules.ALL) {
            if (filter == 1 && !m.hud) continue;
            if (filter == 2 && !m.cat.equals("Visuels")) continue;
            if (filter == 3 && !m.cat.equals("Combat")) continue;
            if (q.length() > 0 && !m.name.toLowerCase().contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    private static void toggle(Module m) {
        m.enabled = !m.enabled;
        if (!m.enabled) m.disable();
        Config.save();
    }

    private static void enableButton(Gfx g, int x, int y, int w, int h, boolean on, boolean hover) {
        Ui.rrect(g, x, y, w, h, on ? ON : OFF);
        if (hover) Ui.rborder(g, x, y, w, h, Ui.WHITE);
        Ui.spaced(g, on ? "ENABLED" : "DISABLED", x + w / 2, y + (h - 8) / 2, 2, Ui.WHITE);
    }

    // ------------------------------------------------------------------ rendu
    public void render(Gfx g, int mx, int my) {
        W = g.width(); H = g.height();
        if (!nav.inWorld()) Ui.background(g); else g.fill(0, 0, W, H, editHud ? 0x22000000 : 0x88000000);
        if (editHud) {
            g.fill(0, 0, W, 24, 0xDD0D0A1E);
            String t = "ÉDITION DU HUD - glisse les éléments avec la souris";
            g.text(t, (W - g.textWidth(t)) / 2, 8, Ui.WHITE);
            Ui.button(g, W / 2 - 45, 28, 90, 16, "TERMINER", Ui.in(mx, my, W / 2 - 45, 28, 90, 16));
            return;
        }
        pw = Math.min(W - 16, 640); ph = Math.min(H - 16, 360); px = (W - pw) / 2; py = (H - ph) / 2;
        Ui.rrect(g, px, py, pw, ph, Ui.PANEL);
        Ui.rborder(g, px, py, pw, ph, 0xFF3B3470);

        int total = -6;
        for (int i = 0; i < TABS.length; i++) { tabW[i] = Ui.spacedWidth(g, TABS[i], 2) + 16; total += tabW[i] + 6; }
        int tx = px + (pw - total) / 2;
        for (int i = 0; i < TABS.length; i++) {
            boolean act = i == tab, hov = Ui.in(mx, my, tx, py + 8, tabW[i], 18);
            Ui.rrect(g, tx, py + 8, tabW[i], 18, act ? Ui.ACC_D : (hov ? 0xFF2A2458 : 0xFF1B1738));
            Ui.spaced(g, TABS[i], tx + tabW[i] / 2, py + 13, 2, act ? Ui.WHITE : 0xFFB9B3DC);
            tabX[i] = tx; tx += tabW[i] + 6;
        }
        boolean hx = Ui.in(mx, my, px + pw - 26, py + 8, 18, 18);
        Ui.rrect(g, px + pw - 26, py + 8, 18, 18, hx ? 0xFF7A1D44 : 0xFF1B1738);
        Ui.icon(g, Ui.I_X, px + pw - 22, py + 12, 1, Ui.WHITE);

        y0 = py + 40;
        if (tab == 0) renderMods(g, mx, my);
        else if (tab == 1) renderSettings(g, mx, my);
        else if (tab == 2) renderWaypoints(g, mx, my);
        else renderCosmetics(g);
    }

    private void renderMods(Gfx g, int mx, int my) {
        lw = Math.min(92, pw / 5);
        g.text("PROFILS", px + 8, y0, Ui.MUTE);
        Ui.rrect(g, px + 6, y0 + 12, lw, 16, Ui.ACC_D);
        g.text("Default", px + 12, y0 + 16, Ui.WHITE);
        Ui.button(g, px + 6, py + ph - 24, lw, 16, "EDIT HUD", Ui.in(mx, my, px + 6, py + ph - 24, lw, 16));

        x1 = px + 6 + lw + 8; rw = px + pw - 6 - x1;
        int fx = x1;
        for (int i = 0; i < FILTERS.length; i++) {
            fW[i] = Ui.spacedWidth(g, FILTERS[i], 1) + 12; fX[i] = fx;
            boolean act = i == filter;
            Ui.rrect(g, fx, y0, fW[i], 14, act ? Ui.ACC_D : 0xFF1B1738);
            Ui.spaced(g, FILTERS[i], fx + fW[i] / 2, y0 + 3, 1, act ? Ui.WHITE : 0xFFB9B3DC);
            fx += fW[i] + 4;
        }
        searchW = Math.max(70, Math.min(130, px + pw - 6 - fx)); searchX = px + pw - 6 - searchW;
        Ui.rrect(g, searchX, y0, searchW, 14, 0xFF120E26);
        Ui.rborder(g, searchX, y0, searchW, 14, focus ? Ui.ACC : Ui.EDGE);
        boolean empty = query.length() == 0 && !focus;
        String shown = empty ? "chercher..." : query + ((focus && (System.currentTimeMillis() / 500) % 2 == 0) ? "_" : "");
        g.text(Ui.fit(g, shown, searchW - 8), searchX + 4, y0 + 3, empty ? 0xFF6E6896 : Ui.WHITE);

        cardY0 = y0 + 22;
        int area = py + ph - 8 - cardY0;
        rowsPerPage = Math.max(1, (area + GAP) / (CARD_H + GAP));
        cardW = (rw - 2 * GAP) / 3;
        List<Module> v = visible();
        int rows = (v.size() + 2) / 3;
        maxScroll = Math.max(0, rows - rowsPerPage);
        scroll = Ui.clamp(scroll, 0, maxScroll);
        for (int i = 0; i < v.size(); i++) {
            int row = i / 3 - scroll;
            if (row < 0 || row >= rowsPerPage) continue;
            card(g, mx, my, v.get(i), x1 + (i % 3) * (cardW + GAP), cardY0 + row * (CARD_H + GAP));
        }
        if (v.isEmpty()) g.text("Aucun mod ne correspond.", x1, cardY0 + 6, Ui.MUTE);
        if (maxScroll > 0) {
            int bh = Math.max(14, area * rowsPerPage / rows), by = cardY0 + (area - bh) * scroll / maxScroll;
            g.fill(px + pw - 5, by, px + pw - 3, by + bh, Ui.ACC_D);
        }
    }

    private void card(Gfx g, int mx, int my, Module m, int cx, int cy) {
        Ui.rrect(g, cx, cy, cardW, CARD_H, Ui.CARD);
        Ui.rborder(g, cx, cy, cardW, CARD_H, Ui.EDGE);
        Ui.rrect(g, cx + cardW / 2 - 11, cy + 6, 22, 22, m.enabled ? Ui.ACC_D : 0xFF2A2458);
        String ini = m.name.substring(0, 1).toUpperCase();
        g.textScaled(ini, cx + cardW / 2f - g.textWidth(ini) * 0.75f, cy + 11, 1.5f, Ui.WHITE);
        String n = Ui.fit(g, m.name, cardW - 8);
        g.text(n, cx + (cardW - g.textWidth(n)) / 2, cy + 32, Ui.WHITE);
        String d = Ui.fit(g, m.desc, cardW - 8);
        g.text(d, cx + (cardW - g.textWidth(d)) / 2, cy + 44, Ui.MUTE);
        if (m.hud) {
            boolean h = Ui.in(mx, my, cx + 6, cy + 56, cardW - 12, 12);
            Ui.rrect(g, cx + 6, cy + 56, cardW - 12, 12, h ? 0xFF2A2458 : 0xFF1B1738);
            String r = "RESET POS.";
            g.text(r, cx + (cardW - g.textWidth(r)) / 2, cy + 58, 0xFFB9B3DC);
        }
        enableButton(g, cx + 4, cy + CARD_H - 18, cardW - 8, 14, m.enabled, Ui.in(mx, my, cx + 4, cy + CARD_H - 18, cardW - 8, 14));
    }

    private static final String[] SETTING_IDS = { "title", "pausemenu", "cosmetics", "nametag" };

    private void renderSettings(Gfx g, int mx, int my) {
        String[] help = { "Menu : SHIFT DROIT", "Zoom : C    Freelook : ALT GAUCHE    Waypoint : B", "Édition du HUD : bouton EDIT HUD ou menu pause" };
        for (int i = 0; i < help.length; i++) g.text(help[i], px + 14, y0 + 2 + i * 11, Ui.MUTE);
        int y = y0 + 44;
        for (String id : SETTING_IDS) {
            Module m = find(id);
            if (m == null) continue;
            g.text(m.name, px + 14, y + 4, Ui.WHITE);
            enableButton(g, px + pw - 14 - 90, y, 90, 16, m.enabled, Ui.in(mx, my, px + pw - 104, y, 90, 16));
            y += 24;
        }
    }

    private static Module find(String id) {
        for (Module m : Modules.ALL) if (m.id.equals(id)) return m;
        return null;
    }

    private void renderWaypoints(Gfx g, int mx, int my) {
        Ui.button(g, px + 14, y0, 150, 16, "+ AJOUTER ICI", Ui.in(mx, my, px + 14, y0, 150, 16));
        int cap = Math.max(1, (py + ph - 8 - (y0 + 24)) / 22);
        for (int i = 0; i < Waypoints.LIST.size() && i < cap; i++) {
            Waypoints.Wp p = Waypoints.LIST.get(i);
            int y = y0 + 24 + i * 22, w = pw - 28;
            Ui.rrect(g, px + 14, y, w, 18, Ui.CARD);
            Ui.rborder(g, px + 14, y, w, 18, Ui.EDGE);
            g.text(Ui.fit(g, p.name + "  (" + p.x + ", " + p.y + ", " + p.z + ")", w - 30), px + 20, y + 5, Ui.WHITE);
            Ui.rrect(g, px + 14 + w - 20, y + 2, 16, 14, 0xFF5A1A2A);
            Ui.icon(g, Ui.I_X, px + 14 + w - 16, y + 4, 1, Ui.WHITE);
        }
        if (Waypoints.LIST.isEmpty()) g.text("Aucun waypoint. Touche B ou bouton ci-dessus.", px + 14, y0 + 30, Ui.MUTE);
    }

    private void renderCosmetics(Gfx g) {
        Cosmetics.Sel s = Cosmetics.get();
        String[] lines = { "Cape : " + name(s.cape), "Ailes : " + name(s.wings), "Chapeau : " + name(s.hat), "Effet : " + name(s.effect) };
        for (int i = 0; i < lines.length; i++) g.text(lines[i], px + 14, y0 + 4 + i * 14, Ui.WHITE);
        g.text("Change tes cosmétiques dans le launcher (onglet Cosmétiques) :", px + 14, y0 + 74, Ui.MUTE);
        g.text("ça s'applique tout de suite, même en jeu.", px + 14, y0 + 86, Ui.MUTE);
    }

    private static String name(String id) { return Cosmetics.has(id) ? id : "aucun"; }

    // ------------------------------------------------------------------ souris et clavier
    public boolean click(int mx, int my, int b) {
        if (b != 0) return false;
        if (editHud) {
            if (Ui.in(mx, my, W / 2 - 45, 28, 90, 16)) { editHud = false; return true; }
            return startDrag(mx, my);
        }
        focus = false;
        if (!Ui.in(mx, my, px, py, pw, ph)) return startDrag(mx, my);
        if (Ui.in(mx, my, px + pw - 26, py + 8, 18, 18)) { nav.back(); return true; }
        for (int i = 0; i < TABS.length; i++)
            if (Ui.in(mx, my, tabX[i], py + 8, tabW[i], 18)) { tab = i; scroll = 0; return true; }
        if (tab == 0) clickMods(mx, my);
        else if (tab == 1) clickSettings(mx, my);
        else if (tab == 2) clickWaypoints(mx, my);
        return true;
    }

    private void clickMods(int mx, int my) {
        if (Ui.in(mx, my, px + 6, py + ph - 24, lw, 16)) { editHud = true; return; }
        for (int i = 0; i < FILTERS.length; i++)
            if (Ui.in(mx, my, fX[i], y0, fW[i], 14)) { filter = i; scroll = 0; return; }
        if (Ui.in(mx, my, searchX, y0, searchW, 14)) { focus = true; return; }
        List<Module> v = visible();
        for (int i = 0; i < v.size(); i++) {
            int row = i / 3 - scroll;
            if (row < 0 || row >= rowsPerPage) continue;
            int cx = x1 + (i % 3) * (cardW + GAP), cy = cardY0 + row * (CARD_H + GAP);
            Module m = v.get(i);
            if (Ui.in(mx, my, cx + 4, cy + CARD_H - 18, cardW - 8, 14)) { toggle(m); return; }
            if (m.hud && Ui.in(mx, my, cx + 6, cy + 56, cardW - 12, 12)) { m.x = m.dx; m.y = m.dy; Config.save(); return; }
        }
    }

    private void clickSettings(int mx, int my) {
        int y = y0 + 44;
        for (String id : SETTING_IDS) {
            Module m = find(id);
            if (m == null) continue;
            if (Ui.in(mx, my, px + pw - 104, y, 90, 16)) { toggle(m); return; }
            y += 24;
        }
    }

    private void clickWaypoints(int mx, int my) {
        if (Ui.in(mx, my, px + 14, y0, 150, 16)) { Waypoints.addHereNow(); return; }
        int w = pw - 28;
        for (int i = 0; i < Waypoints.LIST.size(); i++) {
            int y = y0 + 24 + i * 22;
            if (Ui.in(mx, my, px + 14 + w - 20, y + 2, 16, 14)) { Waypoints.LIST.remove(i); Waypoints.save(); return; }
        }
    }

    private boolean startDrag(int mx, int my) {
        for (int i = Modules.ALL.size() - 1; i >= 0; i--) {
            Module m = Modules.ALL.get(i);
            if (m.hud && m.enabled && Ui.in(mx, my, m.x, m.y, m.w, m.h)) { dragging = m; ddx = mx - m.x; ddy = my - m.y; return true; }
        }
        return false;
    }

    public boolean drag(int mx, int my) {
        if (dragging == null) return false;
        dragging.x = Ui.clamp(mx - ddx, 0, Math.max(0, W - dragging.w));
        dragging.y = Ui.clamp(my - ddy, 0, Math.max(0, H - dragging.h));
        return true;
    }

    public boolean release() {
        if (dragging == null) return false;
        dragging = null;
        Config.save();
        return true;
    }

    public void scroll(int dir) { if (tab == 0 && !editHud) scroll = Ui.clamp(scroll + dir, 0, maxScroll); }

    public boolean typed(char c) {
        if (!focus) return false;
        if (c >= 32 && c != 127 && query.length() < 20) { query += c; scroll = 0; }
        return true;
    }

    public boolean backspace() {
        if (!focus) return false;
        if (query.length() > 0) { query = query.substring(0, query.length() - 1); scroll = 0; }
        return true;
    }

    /** Échap : quitte d'abord la recherche ou l'édition du HUD, puis ferme le menu. */
    public boolean escape() {
        if (focus) { focus = false; return true; }
        if (editHud) { editHud = false; return true; }
        return false;
    }
}
