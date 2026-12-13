package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.List;

/** Liste des modules. Pour en ajouter un : copie un bloc ci-dessous. */
public class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    private static Double prevGamma;

    /** Petit encadré texte, et met à jour la taille du module. */
    static void box(DrawContext c, MinecraftClient mc, Module m, String text) {
        int w = mc.textRenderer.getWidth(text) + 10;
        c.fill(m.x, m.y, m.x + w, m.y + 16, 0x99000000);
        c.drawTextWithShadow(mc.textRenderer, text, m.x + 5, m.y + 4, 0xFFD7B8FF);
        m.w = w; m.h = 16;
    }

    static void key(DrawContext c, MinecraftClient mc, int x, int y, int w, int h, String label, boolean down) {
        c.fill(x, y, x + w, y + h, down ? 0xAA8B3DFF : 0x88000000);
        c.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    static {
        ALL.add(new Module("fps", "FPS", "Affiche tes images/seconde", "HUD", true, true, 10, 10) {
            @Override public void draw(DrawContext c, MinecraftClient mc) { box(c, mc, this, mc.getCurrentFps() + " FPS"); }
        });
        ALL.add(new Module("cps", "CPS", "Clics par seconde", "HUD", true, true, 10, 30) {
            @Override public void draw(DrawContext c, MinecraftClient mc) { box(c, mc, this, Hud.cps() + " CPS"); }
        });
        ALL.add(new Module("coords", "Coordonnées", "Affiche X, Y, Z", "HUD", true, false, 10, 50) {
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                box(c, mc, this, "XYZ : " + mc.player.getBlockX() + " / " + mc.player.getBlockY() + " / " + mc.player.getBlockZ());
            }
        });
        ALL.add(new Module("keystrokes", "Keystrokes", "Affiche tes touches et clics", "HUD", true, true, 10, 74) {
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                key(c, mc, x + 24, y, 22, 22, "W", mc.options.forwardKey.isPressed());
                key(c, mc, x, y + 24, 22, 22, "A", mc.options.leftKey.isPressed());
                key(c, mc, x + 24, y + 24, 22, 22, "S", mc.options.backKey.isPressed());
                key(c, mc, x + 48, y + 24, 22, 22, "D", mc.options.rightKey.isPressed());
                key(c, mc, x, y + 48, 35, 20, "LMB", Hud.lmb);
                key(c, mc, x + 35, y + 48, 35, 20, "RMB", Hud.rmb);
                w = 70; h = 68;
            }
        });
        ALL.add(new Module("sprint", "Sprint Toggle", "Toggle le sprint", "Mouvement", true, true, 90, 10) {
            @Override public void tick(MinecraftClient mc) {
                if (mc.player != null && mc.options.forwardKey.isPressed() && !mc.player.isSneaking()
                    && !mc.player.horizontalCollision && mc.player.getHungerManager().getFoodLevel() > 6) mc.player.setSprinting(true);
            }
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                box(c, mc, this, mc.player.isSprinting() ? "[Sprinting (Toggled)]" : "[Sprint Toggle]");
            }
        });
        ALL.add(new Module("fullbright", "Fullbright", "Voir plus clair", "Visuels", false, false, 0, 0) {
            @Override public void tick(MinecraftClient mc) {
                if (prevGamma == null) prevGamma = mc.options.getGamma().getValue();
                mc.options.getGamma().setValue(15.0);
            }
            @Override public void onDisable(MinecraftClient mc) {
                if (prevGamma != null) { mc.options.getGamma().setValue(prevGamma); prevGamma = null; }
            }
        });
    }
}
