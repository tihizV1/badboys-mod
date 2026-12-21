package fr.badboys.mod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Menu des mods Badboys (Shift droit). */
public class BadboysScreen extends Screen {
    private final Screen parent;
    private final ModMenuUi ui;

    public BadboysScreen() { this(null, 0); }

    public BadboysScreen(Screen parent, int tab) {
        super(Text.literal("Badboys"));
        this.parent = parent;
        this.ui = new ModMenuUi(new FabricUi.N(this, parent), tab);
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) { }
    @Override public void render(DrawContext c, int mx, int my, float d) { ui.render(new FabricUi.G(c, textRenderer, width, height), mx, my); }
    @Override public boolean mouseClicked(double mx, double my, int b) { return ui.click((int) mx, (int) my, b) || super.mouseClicked(mx, my, b); }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { return ui.drag((int) mx, (int) my) || super.mouseDragged(mx, my, b, dx, dy); }
    @Override public boolean mouseReleased(double mx, double my, int b) { return ui.release() || super.mouseReleased(mx, my, b); }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { ui.scroll(v > 0 ? -1 : 1); return true; }
    @Override public boolean charTyped(char c, int mods) { return ui.typed(c) || super.charTyped(c, mods); }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256 && ui.escape()) return true;          // Échap
        if (key == 259 && ui.backspace()) return true;       // Retour arrière
        return super.keyPressed(key, scan, mods);
    }

    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
