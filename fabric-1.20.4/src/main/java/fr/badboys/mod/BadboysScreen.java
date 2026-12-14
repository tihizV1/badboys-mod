package fr.badboys.mod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Menu Badboys (Shift droit) : sidebar, recherche, cartes avec interrupteurs. Les modules HUD se déplacent à la souris hors du menu. */
public class BadboysScreen extends Screen {
    private static final String[] TABS = { "Mods", "HUD", "Visuels", "Combat", "Waypoints", "Profil" };
    private static final int BG = 0xF00B0818, SIDE = 0xF2100C24, CARD = 0xFF171231, ACC = 0xFF8B3DFF, ACC_D = 0xFF5B21B6,
        BORDER = 0xFF6D2BD9, MUTE = 0xFF9A93C4, WHITE = 0xFFFFFFFF;
    private static final String HINT = "Rechercher un mod...";

    private int tab, px, py, pw, ph, scroll;
    private TextFieldWidget search;
    private Module dragging;
    private int ddx, ddy;

    public BadboysScreen() { super(Text.literal("Badboys")); }

    @Override
    protected void init() {
        pw = Math.min(520, width - 20); ph = Math.min(290, height - 40);
        px = (width - pw) / 2; py = (height - ph) / 2;
        search = new TextFieldWidget(textRenderer, px + 120, py + 12, pw - 170, 20, Text.literal("Recherche"));
        search.setSuggestion(HINT);
        search.setChangedListener(s -> { scroll = 0; search.setSuggestion(s.isEmpty() ? HINT : ""); });
        addDrawableChild(search);
    }

    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        if (tab >= 4) return out;
        String q = search == null ? "" : search.getText().toLowerCase();
        for (Module m : Modules.ALL) {
            if (tab == 1 && !m.hud) continue;
            if (tab == 2 && !m.cat.equals("Visuels")) continue;
            if (tab == 3 && !m.cat.equals("Combat")) continue;
            if (!q.isEmpty() && !m.name.toLowerCase().contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    private int perPage() { return Math.max(1, (ph - 92) / 46); }

    private int[] card(int i) {
        int row = i / 2 - scroll;
        if (row < 0 || row >= perPage()) return null;
        int cw = (pw - 120 - 14 - 8) / 2;
        return new int[] { px + 120 + (i % 2) * (cw + 8), py + 84 + row * 46, cw, 38 };
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    /** Tout le décor est dessiné ici, pour passer SOUS le champ de recherche (dessiné ensuite par super.render). */
    @Override
    public void renderBackground(DrawContext c, int mx, int my, float d) {
        c.fill(0, 0, width, height, 0x55000000);
        c.fill(px, py, px + pw, py + ph, BG);
        c.fill(px, py, px + 108, py + ph, SIDE);
        c.drawBorder(px, py, pw, ph, BORDER);
        c.drawCenteredTextWithShadow(textRenderer, "BadBoys", px + 54, py + 16, WHITE);
        c.drawCenteredTextWithShadow(textRenderer, "Launcher", px + 54, py + 28, 0xFFB57BFF);
        for (int i = 0; i < TABS.length; i++) {
            int ty = py + 56 + i * 26;
            if (i == tab) c.fill(px + 8, ty, px + 100, ty + 22, ACC_D);
            c.drawTextWithShadow(textRenderer, TABS[i], px + 18, ty + 7, i == tab ? WHITE : 0xFFB9B3DC);
        }
        c.drawTextWithShadow(textRenderer, "BadBoys Client", px + 10, py + ph - 26, WHITE);
        c.drawTextWithShadow(textRenderer, "v0.1.1", px + 10, py + ph - 15, MUTE);
        c.fill(px + pw - 38, py + 12, px + pw - 14, py + 32, 0xFF120E26);
        c.drawBorder(px + pw - 38, py + 12, 24, 20, 0xFF2A2250);
        c.drawCenteredTextWithShadow(textRenderer, "X", px + pw - 26, py + 18, WHITE);
        c.drawTextWithShadow(textRenderer, tab == 0 ? "Mods populaires" : TABS[tab], px + 120, py + 56, WHITE);

        if (tab == 4) { drawWaypoints(c); return; }
        if (tab == 5) {
            c.drawTextWithShadow(textRenderer, "Pseudo : " + client.getSession().getUsername(), px + 120, py + 90, WHITE);
            c.drawTextWithShadow(textRenderer, "BadBoys Client v0.1.1", px + 120, py + 106, MUTE);
            return;
        }
        List<Module> v = visible();
        for (int i = 0; i < v.size(); i++) {
            int[] r = card(i); if (r == null) continue; Module m = v.get(i);
            c.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], CARD);
            c.drawBorder(r[0], r[1], r[2], r[3], 0xFF2A2250);
            c.fill(r[0] + 6, r[1] + 8, r[0] + 28, r[1] + 30, ACC_D);
            c.drawCenteredTextWithShadow(textRenderer, m.name.substring(0, 1), r[0] + 17, r[1] + 15, WHITE);
            c.drawTextWithShadow(textRenderer, m.name, r[0] + 36, r[1] + 9, WHITE);
            c.drawTextWithShadow(textRenderer, m.desc, r[0] + 36, r[1] + 21, MUTE);
            int tx = r[0] + r[2] - 36, ty = r[1] + 12;
            c.fill(tx, ty, tx + 28, ty + 14, m.enabled ? ACC : 0xFF3A3560);
            c.fill(m.enabled ? tx + 16 : tx + 2, ty + 2, m.enabled ? tx + 26 : tx + 12, ty + 12, WHITE);
        }
        if ((visible().size() + 1) / 2 > perPage()) c.drawTextWithShadow(textRenderer, "Molette : defiler", px + pw - 110, py + ph - 14, MUTE);
    }

    private void drawWaypoints(DrawContext c) {
        int x0 = px + 120, cw = pw - 134;
        c.fill(px + pw - 132, py + 50, px + pw - 14, py + 68, ACC_D);
        c.drawCenteredTextWithShadow(textRenderer, "+ Ajouter ici", px + pw - 73, py + 55, WHITE);
        int max = Math.max(1, (ph - 96) / 24);
        for (int i = 0; i < Waypoints.LIST.size() && i < max; i++) {
            Waypoints.Wp p = Waypoints.LIST.get(i);
            int y = py + 84 + i * 24;
            c.fill(x0, y, x0 + cw, y + 20, CARD);
            c.drawBorder(x0, y, cw, 20, 0xFF2A2250);
            c.drawTextWithShadow(textRenderer, p.name + "  (" + p.x + ", " + p.y + ", " + p.z + ")", x0 + 8, y + 6, WHITE);
            c.fill(x0 + cw - 22, y + 2, x0 + cw - 2, y + 18, 0xFF5A1A2A);
            c.drawCenteredTextWithShadow(textRenderer, "X", x0 + cw - 12, y + 6, WHITE);
        }
        if (Waypoints.LIST.isEmpty()) c.drawTextWithShadow(textRenderer, "Aucun waypoint. Touche B ou bouton ci-dessus.", x0, py + 90, MUTE);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float d) {
        super.render(c, mx, my, d);
        int hy = py + ph + 8 < height - 10 ? py + ph + 8 : py - 12;
        c.drawCenteredTextWithShadow(textRenderer, "Glisse les éléments du HUD (hors du menu) pour les déplacer", width / 2, hy, 0xFFB9B3DC);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        if (b == 0) {
            if (in(mx, my, px + pw - 38, py + 12, 24, 20)) { close(); return true; }
            if (in(mx, my, px, py, pw, ph)) {
                for (int i = 0; i < TABS.length; i++) if (in(mx, my, px + 8, py + 56 + i * 26, 92, 22)) { tab = i; scroll = 0; return true; }
                if (tab == 4) {
                    if (in(mx, my, px + pw - 132, py + 50, 118, 18)) { Waypoints.addHere(client); return true; }
                    int wx = px + 120, wcw = pw - 134;
                    for (int i = 0; i < Waypoints.LIST.size(); i++)
                        if (in(mx, my, wx + wcw - 22, py + 84 + i * 24 + 2, 20, 16)) { Waypoints.LIST.remove(i); Waypoints.save(); return true; }
                    return true;
                }
                List<Module> v = visible();
                for (int i = 0; i < v.size(); i++) {
                    int[] r = card(i);
                    if (r != null && in(mx, my, r[0], r[1], r[2], r[3])) {
                        Module m = v.get(i);
                        m.enabled = !m.enabled;
                        if (!m.enabled) m.onDisable(client);
                        Config.save();
                        return true;
                    }
                }
                return super.mouseClicked(mx, my, b);
            }
            for (int i = Modules.ALL.size() - 1; i >= 0; i--) {   // hors du menu : on attrape un module HUD
                Module m = Modules.ALL.get(i);
                if (m.hud && m.enabled && in(mx, my, m.x, m.y, m.w, m.h)) { dragging = m; ddx = (int) mx - m.x; ddy = (int) my - m.y; return true; }
            }
        }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hAmount, double vAmount) {
        int rows = (visible().size() + 1) / 2;
        scroll = Math.max(0, Math.min(Math.max(0, rows - perPage()), scroll - (int) Math.signum(vAmount)));
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (dragging != null) {
            dragging.x = Math.max(0, Math.min(width - dragging.w, (int) mx - ddx));
            dragging.y = Math.max(0, Math.min(height - dragging.h, (int) my - ddy));
            return true;
        }
        return super.mouseDragged(mx, my, b, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int b) {
        if (dragging != null) { dragging = null; Config.save(); return true; }
        return super.mouseReleased(mx, my, b);
    }

    @Override
    public boolean shouldPause() { return false; }
}
