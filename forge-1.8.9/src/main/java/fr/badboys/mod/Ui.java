package fr.badboys.mod;

/** Petits outils de dessin partagés par les menus (boutons arrondis, icônes en pixels, fond animé). */
public final class Ui {
    public static final int WHITE = 0xFFFFFFFF, MUTE = 0xFF9A93C4, ACC = 0xFF8B3DFF, ACC_D = 0xFF5B21B6, EDGE = 0xFF2E2860,
        PANEL = 0xF00D0A1E, CARD = 0xE0161230;

    public static final String[] CROWN = { "X......X......X", "XX....XXX....XX", "XX...XXXXX...XX", "XXX.XXXXXXX.XXX", "XXXXXXXXXXXXXXX",
        "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX", "...............", "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX" };
    public static final String[] I_X = { "XX.....XX", ".XX...XX.", "..XX.XX..", "...XXX...", "....X....", "...XXX...", "..XX.XX..", ".XX...XX.", "XX.....XX" };
    public static final String[] I_GEAR = { "....X....", ".X.XXX.X.", "..XXXXX..", ".XXX.XXX.", "XXX...XXX", ".XXX.XXX.", "..XXXXX..", ".X.XXX.X.", "....X...." };
    public static final String[] I_USER = { "...XXX...", "..XXXXX..", "..XXXXX..", "...XXX...", ".XXXXXXX.", "XXXXXXXXX", "XXXXXXXXX", "XXXXXXXXX", "XXXXXXXXX" };
    public static final String[] I_SHIRT = { ".XX...XX.", "XXXX.XXXX", "XXXXXXXXX", ".XXXXXXX.", "..XXXXX..", "..XXXXX..", "..XXXXX..", "..XXXXX..", "..XXXXX.." };
    public static final String[] I_MODS = { "XXXX.XXXX", "XXXX.XXXX", "XXXX.XXXX", "XXXX.XXXX", ".........", "XXXX.XXXX", "XXXX.XXXX", "XXXX.XXXX", "XXXX.XXXX" };
    public static final String[] I_EYE = { ".........", "..XXXXX..", ".X.....X.", "X..XXX..X", "X.XXXXX.X", "X..XXX..X", ".X.....X.", "..XXXXX..", "........." };
    public static final String[] I_HELP = { "..XXXXX..", ".XX...XX.", ".....XX..", "....XX...", "...XX....", "...XX....", ".........", "...XX....", "...XX...." };
    public static final String[] I_DOOR = { "XXXXXX...", "X....X...", "X....X.X.", "X....XXX.", "X..XXXXXX", "X....XXX.", "X....X.X.", "X....X...", "XXXXXX..." };

    private Ui() { }

    public static boolean in(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    public static int clamp(int v, int lo, int hi) { return v < lo ? lo : (v > hi ? hi : v); }

    public static void rrect(Gfx g, int x, int y, int w, int h, int c) {
        g.fill(x + 1, y, x + w - 1, y + h, c);
        g.fill(x, y + 1, x + w, y + h - 1, c);
    }

    public static void rborder(Gfx g, int x, int y, int w, int h, int c) {
        g.fill(x + 1, y, x + w - 1, y + 1, c); g.fill(x + 1, y + h - 1, x + w - 1, y + h, c);
        g.fill(x, y + 1, x + 1, y + h - 1, c); g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
    }

    public static void icon(Gfx g, String[] p, int x, int y, int px, int color) {
        for (int r = 0; r < p.length; r++)
            for (int c = 0; c < p[r].length(); c++)
                if (p[r].charAt(c) == 'X') g.fill(x + c * px, y + r * px, x + (c + 1) * px, y + (r + 1) * px, color);
    }

    public static void crown(Gfx g, int cx, int y, int px, int color) { icon(g, CROWN, cx - 15 * px / 2, y, px, color); }

    public static int spacedWidth(Gfx g, String s, int sp) {
        int w = 0;
        for (int i = 0; i < s.length(); i++) w += g.textWidth(String.valueOf(s.charAt(i))) + sp;
        return Math.max(0, w - sp);
    }

    /** Texte espacé (style Lunar), centré sur cx. */
    public static void spaced(Gfx g, String s, int cx, int y, int sp, int color) {
        int x = cx - spacedWidth(g, s, sp) / 2;
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            g.text(ch, x, y, color);
            x += g.textWidth(ch) + sp;
        }
    }

    public static String fit(Gfx g, String s, int maxW) {
        if (g.textWidth(s) <= maxW) return s;
        while (s.length() > 1 && g.textWidth(s + "..") > maxW) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    public static void button(Gfx g, int x, int y, int w, int h, String label, boolean hover) {
        rrect(g, x, y, w, h, hover ? 0xEE3A2F7A : 0xCC221E48);
        rborder(g, x, y, w, h, hover ? 0xFFB57BFF : 0xFF3B3470);
        spaced(g, label, x + w / 2, y + (h - 8) / 2, 2, WHITE);
    }

    public static void iconButton(Gfx g, int x, int y, int s, String[] ic, boolean hover) {
        rrect(g, x, y, s, s, hover ? 0xEE3A2F7A : 0xCC221E48);
        rborder(g, x, y, s, s, hover ? 0xFFB57BFF : 0xFF3B3470);
        int px = s >= 26 ? 2 : 1;
        icon(g, ic, x + (s - 9 * px) / 2, y + (s - 9 * px) / 2, px, WHITE);
    }

    /** Fond sans monde : dégradé violet et particules qui montent. */
    public static void background(Gfx g) {
        int w = g.width(), h = g.height();
        for (int y = 0; y < h; y += 4) {
            float t = y / (float) h;
            g.fill(0, y, w, y + 4, 0xFF000000 | ((int) (7 + 30 * t) << 16) | ((int) (5 + 8 * t) << 8) | (int) (18 + 70 * t));
        }
        long now = System.currentTimeMillis();
        for (int i = 0; i < 36; i++) {
            long period = 6000L + i * 150L;
            float t = ((now + i * 1234L) % period) / (float) period;
            int x = Math.floorMod(i * 97 + (int) (Math.sin(now / 1500.0 + i) * 12), Math.max(1, w));
            int y = h - (int) (t * h), s = 2 + (i % 3), a = (int) ((1f - t) * 140);
            g.fill(x, y, x + s, y + s, (a << 24) | 0x8B3DFF);
        }
    }
}
