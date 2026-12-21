package fr.badboys.mod;

import net.minecraft.client.Minecraft;

/** Un module du client (HUD ou fonctionnalité). Position (x, y) déplaçable pour les modules HUD. */
public abstract class Module {
    public final String id, name, desc, cat;
    public final boolean hud;
    public boolean enabled;
    public int x, y, w = 60, h = 16;
    public final int dx, dy;               // position par défaut (bouton RESET POS.)   // w/h = dernière taille dessinée

    protected Module(String id, String name, String desc, String cat, boolean hud, boolean enabled, int x, int y) {
        this.id = id; this.name = name; this.desc = desc; this.cat = cat;
        this.hud = hud; this.enabled = enabled; this.x = x; this.y = y; this.dx = x; this.dy = y;
    }
    public void draw(Minecraft mc) { }
    public void tick(Minecraft mc) { }
    public void onDisable(Minecraft mc) { }
    public void disable() { onDisable(Minecraft.getMinecraft()); }
}
