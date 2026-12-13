package fr.badboys.mod;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/** Menu en jeu (touche : Shift droit) pour activer / désactiver les modules. */
public class BadboysScreen extends GuiScreen {
    private static final String[] NAMES = { "Keystrokes", "Compteur CPS", "ToggleSprint", "Fullbright" };

    private static boolean get(int i) {
        switch (i) { case 0: return Config.keystrokes; case 1: return Config.cps; case 2: return Config.toggleSprint; default: return Config.fullbright; }
    }
    private static void set(int i, boolean v) {
        switch (i) { case 0: Config.keystrokes = v; break; case 1: Config.cps = v; break; case 2: Config.toggleSprint = v; break; default: Config.fullbright = v; }
    }
    private static String label(int i) { return NAMES[i] + " : " + (get(i) ? "ON" : "OFF"); }

    @Override
    public void initGui() {
        for (int i = 0; i < NAMES.length; i++)
            buttonList.add(new GuiButton(i, width / 2 - 100, height / 2 - 50 + i * 24, 200, 20, label(i)));
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        set(b.id, !get(b.id));
        b.displayString = label(b.id);
        Config.save();
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Badboys Mod", width / 2, height / 2 - 76, 0xB57BFF);
        super.drawScreen(mx, my, pt);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
