package fr.badboys.mod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Menu principal Badboys (remplace celui de Minecraft). */
public class BadboysTitleScreen extends Screen {
    private final TitleUi ui;

    public BadboysTitleScreen() {
        super(Text.literal("Badboys"));
        ui = new TitleUi(new FabricUi.N(this, null));
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) { }
    @Override public void render(DrawContext c, int mx, int my, float d) { ui.render(new FabricUi.G(c, textRenderer, width, height), mx, my); }
    @Override public boolean mouseClicked(double mx, double my, int b) { return ui.click((int) mx, (int) my, b) || super.mouseClicked(mx, my, b); }
    @Override public boolean shouldCloseOnEsc() { return false; }
}
