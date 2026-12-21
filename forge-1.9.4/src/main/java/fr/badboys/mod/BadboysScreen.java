package fr.badboys.mod;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import java.io.IOException;

/** Menu des mods Badboys (Shift droit). */
public class BadboysScreen extends GuiScreen {
    private final GuiScreen parent;
    private final ModMenuUi ui;

    public BadboysScreen() { this(null, 0); }

    public BadboysScreen(GuiScreen parent, int tab) {
        this.parent = parent;
        this.ui = new ModMenuUi(new ForgeUi.N(this, parent), tab);
    }

    /** Cadre utilisé par le HUD pour entourer les éléments déplaçables. */
    static void border(int x, int y, int w, int h, int color) {
        Gui.drawRect(x, y, x + w, y + 1, color); Gui.drawRect(x, y + h - 1, x + w, y + h, color);
        Gui.drawRect(x, y, x + 1, y + h, color); Gui.drawRect(x + w - 1, y, x + w, y + h, color);
    }

    @Override public void initGui() { Keyboard.enableRepeatEvents(true); }
    @Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }
    @Override public void drawScreen(int mx, int my, float pt) { ui.render(new ForgeUi.G(mc, width, height), mx, my); }
    @Override protected void mouseClicked(int mx, int my, int b) throws IOException { if (!ui.click(mx, my, b)) super.mouseClicked(mx, my, b); }
    @Override protected void mouseClickMove(int mx, int my, int b, long t) { ui.drag(mx, my); }
    @Override protected void mouseReleased(int mx, int my, int state) { ui.release(); super.mouseReleased(mx, my, state); }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int d = Mouse.getEventDWheel();
        if (d != 0) ui.scroll(d > 0 ? -1 : 1);
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE) { if (!ui.escape()) mc.displayGuiScreen(parent); return; }
        if (key == Keyboard.KEY_BACK && ui.backspace()) return;
        ui.typed(c);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
