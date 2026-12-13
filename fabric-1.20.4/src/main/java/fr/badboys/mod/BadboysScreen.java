package fr.badboys.mod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Menu en jeu (touche : Shift droit) pour activer / désactiver les modules. */
public class BadboysScreen extends Screen {
    private int y;

    public BadboysScreen() { super(Text.literal("Badboys")); }

    private static Text label(String name, boolean on) { return Text.literal(name + " : " + (on ? "ON" : "OFF")); }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
            Config.save();
        }).dimensions(width / 2 - 100, y, 200, 20).build());
        y += 24;
    }

    @Override
    protected void init() {
        y = height / 2 - 50;
        toggle("Keystrokes", () -> Config.keystrokes, v -> Config.keystrokes = v);
        toggle("Compteur CPS", () -> Config.cps, v -> Config.cps = v);
        toggle("ToggleSprint", () -> Config.toggleSprint, v -> Config.toggleSprint = v);
        toggle("Fullbright", () -> Config.fullbright, v -> Config.fullbright = v);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Badboys Mod", width / 2, height / 2 - 76, 0xB57BFF);
    }
}
