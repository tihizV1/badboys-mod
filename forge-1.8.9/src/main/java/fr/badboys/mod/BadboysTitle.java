package fr.badboys.mod;

import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

/** Menu principal Badboys (remplace celui de Minecraft). */
public class BadboysTitle extends GuiScreen {
    private final TitleUi ui = new TitleUi(new ForgeUi.N(this, null));

    @Override public void drawScreen(int mx, int my, float pt) { ui.render(new ForgeUi.G(mc, width, height), mx, my); }
    @Override protected void mouseClicked(int mx, int my, int b) throws IOException { if (!ui.click(mx, my, b)) super.mouseClicked(mx, my, b); }
    @Override protected void keyTyped(char c, int key) throws IOException { /* Échap ne ferme pas l'accueil */ }
}
