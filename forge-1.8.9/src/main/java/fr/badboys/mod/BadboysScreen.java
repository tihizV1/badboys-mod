package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Menu Badboys (Shift droit) : sidebar, recherche, cartes avec interrupteurs. Les modules HUD se déplacent à la souris hors du menu. */
public class BadboysScreen extends GuiScreen {
    private static final String[] TABS = { "Mods", "HUD", "Visuels", "Combat", "Waypoints", "Profil" };
    private static final int BG = 0xF00B0818, SIDE = 0xF2100C24, CARD = 0xFF171231, ACC = 0xFF8B3DFF, ACC_D = 0xFF5B21B6,
        BORDER = 0xFF6D2BD9, MUTE = 0xFF9A93C4, WHITE = 0xFFFFFFFF;

    private int tab, px, py, pw, ph, scroll;
    private GuiTextField search;
    private Module dragging;
    private int ddx, ddy;

    static void border(int x, int y, int w, int h, int color) {
        Gui.drawRect(x, y, x + w, y + 1, color); Gui.drawRect(x, y + h - 1, x + w, y + h, color);
        Gui.drawRect(x, y, x + 1, y + h, color); Gui.drawRect(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        pw = Math.min(520, width - 20); ph = Math.min(290, height - 40);
        px = (width - pw) / 2; py = (height - ph) / 2;
        search = new GuiTextField(0, fontRendererObj, px + 120, py + 12, pw - 170, 20);
        search.setMaxStringLength(20);
    }

    @Override
    public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }

    private List<Module> visible() {
        List<Module> out = new ArrayList<Module>();
        if (tab >= 4) return out;
        String q = search == null ? "" : search.getText().toLowerCase();
        for (Module m : Modules.ALL) {
            if (tab == 1 && !m.hud) continue;
            if (tab == 2 && !m.cat.equals("Visuels")) continue;
            if (tab == 3 && !m.cat.equals("Combat")) continue;
            if (q.length() > 0 && !m.name.toLowerCase().contains(q)) continue;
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

    private static boolean in(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private void text(String s, int x, int y, int color) { fontRendererObj.drawStringWithShadow(s, x, y, color); }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        Gui.drawRect(0, 0, width, height, 0x55000000);
        Gui.drawRect(px, py, px + pw, py + ph, BG);
        Gui.drawRect(px, py, px + 108, py + ph, SIDE);
        border(px, py, pw, ph, BORDER);
        drawCenteredString(fontRendererObj, "BadBoys", px + 54, py + 16, WHITE);
        drawCenteredString(fontRendererObj, "Launcher", px + 54, py + 28, 0xFFB57BFF);
        for (int i = 0; i < TABS.length; i++) {
            int ty = py + 56 + i * 26;
            if (i == tab) Gui.drawRect(px + 8, ty, px + 100, ty + 22, ACC_D);
            text(TABS[i], px + 18, ty + 7, i == tab ? WHITE : 0xFFB9B3DC);
        }
        text("BadBoys Client", px + 10, py + ph - 26, WHITE);
        text("v0.1.1", px + 10, py + ph - 15, MUTE);
        Gui.drawRect(px + pw - 38, py + 12, px + pw - 14, py + 32, 0xFF120E26);
        border(px + pw - 38, py + 12, 24, 20, 0xFF2A2250);
        drawCenteredString(fontRendererObj, "X", px + pw - 26, py + 18, WHITE);
        text(tab == 0 ? "Mods populaires" : TABS[tab], px + 120, py + 56, WHITE);

        search.drawTextBox();
        if (search.getText().length() == 0 && !search.isFocused()) text("Rechercher un mod...", px + 126, py + 18, 0xFF6E6896);

        if (tab == 4) {
            drawWaypoints();
        } else if (tab == 5) {
            text("Pseudo : " + Minecraft.getMinecraft().getSession().getUsername(), px + 120, py + 90, WHITE);
            text("BadBoys Client v0.1.1", px + 120, py + 106, MUTE);
        } else {
            List<Module> v = visible();
            for (int i = 0; i < v.size(); i++) {
                int[] r = card(i); if (r == null) continue; Module m = v.get(i);
                Gui.drawRect(r[0], r[1], r[0] + r[2], r[1] + r[3], CARD);
                border(r[0], r[1], r[2], r[3], 0xFF2A2250);
                Gui.drawRect(r[0] + 6, r[1] + 8, r[0] + 28, r[1] + 30, ACC_D);
                drawCenteredString(fontRendererObj, m.name.substring(0, 1), r[0] + 17, r[1] + 15, WHITE);
                text(m.name, r[0] + 36, r[1] + 9, WHITE);
                text(m.desc, r[0] + 36, r[1] + 21, MUTE);
                int tx = r[0] + r[2] - 36, ty = r[1] + 12;
                Gui.drawRect(tx, ty, tx + 28, ty + 14, m.enabled ? ACC : 0xFF3A3560);
                Gui.drawRect(m.enabled ? tx + 16 : tx + 2, ty + 2, m.enabled ? tx + 26 : tx + 12, ty + 12, WHITE);
            }
        }
        if ((visible().size() + 1) / 2 > perPage()) text("Molette : defiler", px + pw - 110, py + ph - 14, MUTE);
        int hy = py + ph + 8 < height - 10 ? py + ph + 8 : py - 12;
        drawCenteredString(fontRendererObj, "Glisse les elements du HUD (hors du menu) pour les deplacer", width / 2, hy, 0xFFB9B3DC);
    }

    private void drawWaypoints() {
        int x0 = px + 120, cw = pw - 134;
        Gui.drawRect(px + pw - 132, py + 50, px + pw - 14, py + 68, ACC_D);
        drawCenteredString(fontRendererObj, "+ Ajouter ici", px + pw - 73, py + 55, WHITE);
        int max = Math.max(1, (ph - 96) / 24);
        for (int i = 0; i < Waypoints.LIST.size() && i < max; i++) {
            Waypoints.Wp p = Waypoints.LIST.get(i);
            int y = py + 84 + i * 24;
            Gui.drawRect(x0, y, x0 + cw, y + 20, CARD);
            border(x0, y, cw, 20, 0xFF2A2250);
            text(p.name + "  (" + p.x + ", " + p.y + ", " + p.z + ")", x0 + 8, y + 6, WHITE);
            Gui.drawRect(x0 + cw - 22, y + 2, x0 + cw - 2, y + 18, 0xFF5A1A2A);
            drawCenteredString(fontRendererObj, "X", x0 + cw - 12, y + 6, WHITE);
        }
        if (Waypoints.LIST.isEmpty()) text("Aucun waypoint. Touche B ou bouton ci-dessus.", x0, py + 90, MUTE);
    }

    @Override
    protected void mouseClicked(int mx, int my, int b) throws IOException {
        search.mouseClicked(mx, my, b);
        if (b == 0) {
            if (in(mx, my, px + pw - 38, py + 12, 24, 20)) { mc.displayGuiScreen(null); return; }
            if (in(mx, my, px, py, pw, ph)) {
                for (int i = 0; i < TABS.length; i++) if (in(mx, my, px + 8, py + 56 + i * 26, 92, 22)) { tab = i; scroll = 0; return; }
                if (tab == 4) {
                    if (in(mx, my, px + pw - 132, py + 50, 118, 18)) { Waypoints.addHere(mc); return; }
                    int wx = px + 120, wcw = pw - 134;
                    for (int i = 0; i < Waypoints.LIST.size(); i++)
                        if (in(mx, my, wx + wcw - 22, py + 84 + i * 24 + 2, 20, 16)) { Waypoints.LIST.remove(i); Waypoints.save(); return; }
                    return;
                }
                List<Module> v = visible();
                for (int i = 0; i < v.size(); i++) {
                    int[] r = card(i);
                    if (r != null && in(mx, my, r[0], r[1], r[2], r[3])) {
                        Module m = v.get(i);
                        m.enabled = !m.enabled;
                        if (!m.enabled) m.onDisable(mc);
                        Config.save();
                        return;
                    }
                }
                return;
            }
            for (int i = Modules.ALL.size() - 1; i >= 0; i--) {   // hors du menu : on attrape un module HUD
                Module m = Modules.ALL.get(i);
                if (m.hud && m.enabled && in(mx, my, m.x, m.y, m.w, m.h)) { dragging = m; ddx = mx - m.x; ddy = my - m.y; return; }
            }
        }
        super.mouseClicked(mx, my, b);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int d = Mouse.getEventDWheel();
        if (d != 0) {
            int rows = (visible().size() + 1) / 2;
            scroll = Math.max(0, Math.min(Math.max(0, rows - perPage()), scroll - (d > 0 ? 1 : -1)));
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int b, long time) {
        if (dragging != null) {
            dragging.x = Math.max(0, Math.min(width - dragging.w, mx - ddx));
            dragging.y = Math.max(0, Math.min(height - dragging.h, my - ddy));
        }
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        if (dragging != null) { dragging = null; Config.save(); }
        super.mouseReleased(mx, my, state);
    }

    @Override
    protected void keyTyped(char ch, int key) throws IOException {
        if (search.isFocused() && key != Keyboard.KEY_ESCAPE) { search.textboxKeyTyped(ch, key); scroll = 0; return; }
        super.keyTyped(ch, key);
    }

    @Override
    public void updateScreen() { search.updateCursorCounter(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
