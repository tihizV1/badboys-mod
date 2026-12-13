package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import java.util.ArrayList;
import java.util.List;

/** Liste des modules. Pour en ajouter un : copie un bloc ci-dessous. */
public class Modules {
    public static final List<Module> ALL = new ArrayList<Module>();
    private static float prevGamma = -1f;

    static void box(Minecraft mc, Module m, String text) {
        int w = mc.fontRendererObj.getStringWidth(text) + 10;
        Gui.drawRect(m.x, m.y, m.x + w, m.y + 16, 0x99000000);
        mc.fontRendererObj.drawStringWithShadow(text, m.x + 5, m.y + 4, 0xFFD7B8FF);
        m.w = w; m.h = 16;
    }

    static void key(Minecraft mc, int x, int y, int w, int h, String label, boolean down) {
        Gui.drawRect(x, y, x + w, y + h, down ? 0xAA8B3DFF : 0x88000000);
        mc.fontRendererObj.drawStringWithShadow(label, x + (w - mc.fontRendererObj.getStringWidth(label)) / 2f, y + (h - 8) / 2f, 0xFFFFFFFF);
    }

    static {
        ALL.add(new Module("fps", "FPS", "Affiche tes images/seconde", "HUD", true, true, 10, 10) {
            @Override public void draw(Minecraft mc) { box(mc, this, Minecraft.getDebugFPS() + " FPS"); }
        });
        ALL.add(new Module("cps", "CPS", "Clics par seconde", "HUD", true, true, 10, 30) {
            @Override public void draw(Minecraft mc) { box(mc, this, Hud.cps() + " CPS"); }
        });
        ALL.add(new Module("coords", "Coordonnées", "Affiche X, Y, Z", "HUD", true, false, 10, 50) {
            @Override public void draw(Minecraft mc) {
                box(mc, this, "XYZ : " + (int) Math.floor(mc.thePlayer.posX) + " / " + (int) Math.floor(mc.thePlayer.posY) + " / " + (int) Math.floor(mc.thePlayer.posZ));
            }
        });
        ALL.add(new Module("keystrokes", "Keystrokes", "Affiche tes touches et clics", "HUD", true, true, 10, 74) {
            @Override public void draw(Minecraft mc) {
                key(mc, x + 24, y, 22, 22, "W", mc.gameSettings.keyBindForward.isKeyDown());
                key(mc, x, y + 24, 22, 22, "A", mc.gameSettings.keyBindLeft.isKeyDown());
                key(mc, x + 24, y + 24, 22, 22, "S", mc.gameSettings.keyBindBack.isKeyDown());
                key(mc, x + 48, y + 24, 22, 22, "D", mc.gameSettings.keyBindRight.isKeyDown());
                key(mc, x, y + 48, 35, 20, "LMB", Hud.lmb);
                key(mc, x + 35, y + 48, 35, 20, "RMB", Hud.rmb);
                w = 70; h = 68;
            }
        });
        ALL.add(new Module("sprint", "Sprint Toggle", "Toggle le sprint", "Mouvement", true, true, 90, 10) {
            @Override public void tick(Minecraft mc) {
                if (mc.thePlayer != null && mc.gameSettings.keyBindForward.isKeyDown() && !mc.thePlayer.isSneaking()
                    && !mc.thePlayer.isCollidedHorizontally && mc.thePlayer.getFoodStats().getFoodLevel() > 6) mc.thePlayer.setSprinting(true);
            }
            @Override public void draw(Minecraft mc) { box(mc, this, mc.thePlayer.isSprinting() ? "[Sprinting (Toggled)]" : "[Sprint Toggle]"); }
        });
        ALL.add(new Module("fullbright", "Fullbright", "Voir plus clair", "Visuels", false, false, 0, 0) {
            @Override public void tick(Minecraft mc) {
                if (prevGamma < 0) prevGamma = mc.gameSettings.gammaSetting;
                mc.gameSettings.gammaSetting = 100f;
            }
            @Override public void onDisable(Minecraft mc) {
                if (prevGamma >= 0) { mc.gameSettings.gammaSetting = prevGamma; prevGamma = -1f; }
            }
        });
    }
}
