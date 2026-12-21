package fr.badboys.mod;

import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;

/** Menu pause Badboys (remplace celui de Minecraft). Échap reprend la partie. */
public class BadboysPause extends GuiScreen {
    private final PauseUi ui = new PauseUi(new ForgeUi.N(this, null));

    @Override public void drawScreen(int mx, int my, float pt) { ui.render(new ForgeUi.G(mc, width, height), mx, my); }
    @Override protected void mouseClicked(int mx, int my, int b) throws IOException { if (!ui.click(mx, my, b)) super.mouseClicked(mx, my, b); }
}
