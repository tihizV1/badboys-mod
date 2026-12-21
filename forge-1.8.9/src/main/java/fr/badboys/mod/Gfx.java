package fr.badboys.mod;

/** Dessin 2D minimal, implémenté pour chaque version de Minecraft : les menus sont écrits une seule fois. */
public interface Gfx {
    int width();
    int height();
    void fill(int x1, int y1, int x2, int y2, int argb);
    void text(String s, int x, int y, int argb);
    int textWidth(String s);
    void textScaled(String s, float x, float y, float scale, int argb);
}
