package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.opengl.Display;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Liste des modules. Pour en ajouter un : copie un bloc ci-dessous. */
public class Modules {
    public static final List<Module> ALL = new ArrayList<Module>();
    private static float prevGamma = -1f;
    private static float prevFov = -1f;

    static void box(Minecraft mc, Module m, String text) {
        int w = mc.fontRendererObj.getStringWidth(text) + 10;
        Gui.drawRect(m.x, m.y, m.x + w, m.y + 16, 0x99000000);
        mc.fontRendererObj.drawStringWithShadow(text, m.x + 5, m.y + 4, 0xFFD7B8FF);
        m.w = w; m.h = 16;
    }

    public static boolean isOn(String id) {
        for (Module m : ALL) if (m.id.equals(id)) return m.enabled;
        return false;
    }

    /** Durée restante d'un effet de potion, ex. 1:25. */
    static String dur(PotionEffect e) {
        int s = Math.max(0, e.getDuration() / 20);
        return String.format("%d:%02d", s / 60, s % 60);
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
            private boolean forced;
            // On "appuie" la touche sprint au lieu de forcer l'état du joueur : le jeu gère lui-même
            // l'arrêt du sprint après un coup, donc plus de retour en arrière (désynchro serveur).
            @Override public void tick(Minecraft mc) {
                if (mc.thePlayer == null) return;
                int code = mc.gameSettings.keyBindSprint.getKeyCode();
                if (mc.gameSettings.keyBindForward.isKeyDown() && !mc.thePlayer.isSneaking()) { KeyBinding.setKeyBindState(code, true); forced = true; }
                else if (forced) { KeyBinding.setKeyBindState(code, false); forced = false; }
            }
            @Override public void onDisable(Minecraft mc) { if (forced) { KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false); forced = false; } }
            @Override public void draw(Minecraft mc) { box(mc, this, mc.thePlayer.isSprinting() ? "[Sprinting (Toggled)]" : "[Sprint Toggle]"); }
        });

        ALL.add(new Module("armor", "Armor Status", "Armure et durabilité", "HUD", true, false, 10, 150) {
            @Override public void draw(Minecraft mc) {
                int yy = y;
                RenderHelper.enableGUIStandardItemLighting();
                for (int i = 3; i >= 0; i--) {
                    ItemStack s = mc.thePlayer.inventory.armorInventory[i];
                    if (s == null) continue;
                    mc.getRenderItem().renderItemAndEffectIntoGUI(s, x, yy);
                    if (s.getMaxDamage() > 0) mc.fontRendererObj.drawStringWithShadow(String.valueOf(s.getMaxDamage() - s.getItemDamage()), x + 20, yy + 4, 0xFFFFFFFF);
                    yy += 18;
                }
                RenderHelper.disableStandardItemLighting();
                w = 60; h = Math.max(18, yy - y);
            }
        });
        ALL.add(new Module("potions", "Potion Effects", "Effets actifs et durée", "HUD", true, false, 10, 230) {
            @Override public void draw(Minecraft mc) {
                int yy = y;
                for (PotionEffect e : mc.thePlayer.getActivePotionEffects()) {
                    mc.fontRendererObj.drawStringWithShadow(I18n.format(e.getEffectName()) + " " + (e.getAmplifier() + 1) + " (" + dur(e) + ")", x, yy, 0xFFD7B8FF);
                    yy += 11;
                }
                w = 120; h = Math.max(12, yy - y);
            }
        });
        ALL.add(new Module("ping", "Ping", "Ta latence en ms", "HUD", true, false, 220, 10) {
            @Override public void draw(Minecraft mc) {
                NetworkPlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.thePlayer.getUniqueID());
                box(mc, this, (info == null ? 0 : info.getResponseTime()) + " ms");
            }
        });
        ALL.add(new Module("direction", "Direction", "Point cardinal", "HUD", true, false, 220, 30) {
            @Override public void draw(Minecraft mc) {
                String d = mc.thePlayer.getHorizontalFacing().getName();
                box(mc, this, "Direction : " + (d.equals("north") ? "Nord" : d.equals("south") ? "Sud" : d.equals("east") ? "Est" : "Ouest"));
            }
        });
        ALL.add(new Module("items", "Item Counter", "Pommes, perles, flèches", "HUD", true, false, 220, 90) {
            @Override public void draw(Minecraft mc) {
                int ga = 0, ep = 0, ar = 0;
                for (ItemStack s : mc.thePlayer.inventory.mainInventory) {
                    if (s == null) continue;
                    String n = s.getItem().getUnlocalizedName();
                    if (n.equals("item.appleGold")) ga += s.stackSize;
                    else if (n.equals("item.enderPearl")) ep += s.stackSize;
                    else if (n.equals("item.arrow")) ar += s.stackSize;
                }
                box(mc, this, "Pommes " + ga + " | Perles " + ep + " | Fleches " + ar);
            }
        });
        ALL.add(new Module("reach", "Reach Display", "Distance du dernier coup", "Combat", true, false, 220, 50) {
            @Override public void draw(Minecraft mc) { box(mc, this, "Reach : " + String.format("%.2f", Combat.reach)); }
        });
        ALL.add(new Module("combo", "Combo Counter", "Coups consécutifs", "Combat", true, false, 220, 70) {
            @Override public void draw(Minecraft mc) { box(mc, this, "Combo : " + Combat.combo); }
        });
        ALL.add(new Module("hitboxes", "Hitboxes", "Affiche les hitboxes", "Combat", false, false, 0, 0) {
            @Override public void tick(Minecraft mc) { mc.getRenderManager().setDebugBoundingBox(true); }
            @Override public void onDisable(Minecraft mc) { mc.getRenderManager().setDebugBoundingBox(false); }
        });
        ALL.add(new Module("zoom", "Zoom", "Maintiens C pour zoomer", "Visuels", false, false, 0, 0) {
            @Override public void tick(Minecraft mc) {
                if (BadboysMod.ZOOM_KEY.isKeyDown()) {
                    if (prevFov < 0) prevFov = mc.gameSettings.fovSetting;
                    mc.gameSettings.fovSetting = 30f;
                } else onDisable(mc);
            }
            @Override public void onDisable(Minecraft mc) {
                if (prevFov >= 0) { mc.gameSettings.fovSetting = prevFov; prevFov = -1f; }
            }
        });
        ALL.add(new Module("time", "Time Changer", "Jour permanent", "Visuels", false, false, 0, 0) {
            @Override public void tick(Minecraft mc) { if (mc.theWorld != null) mc.theWorld.setWorldTime(6000L); }
        });
        ALL.add(new Module("noweather", "Sans pluie", "Désactive pluie et orage", "Visuels", false, false, 0, 0) {
            @Override public void tick(Minecraft mc) { if (mc.theWorld != null) { mc.theWorld.setRainStrength(0f); mc.theWorld.setThunderStrength(0f); } }
        });
        ALL.add(new Module("boost", "PvP Fluide", "FPS max, sans vsync ni bobbing", "Combat", false, true, 0, 0) {
            private boolean applied;
            @Override public void tick(Minecraft mc) {
                if (applied) return;
                mc.gameSettings.limitFramerate = 260;          // 260 = illimité
                mc.gameSettings.enableVsync = false; Display.setVSyncEnabled(false);   // moins de latence
                mc.gameSettings.viewBobbing = false;           // visée plus stable
                applied = true;
            }
            @Override public void onDisable(Minecraft mc) {
                if (!applied) return;
                mc.gameSettings.limitFramerate = 120;
                mc.gameSettings.enableVsync = true; Display.setVSyncEnabled(true);
                mc.gameSettings.viewBobbing = true;
                applied = false;
            }
        });
        ALL.add(new Module("nametag", "Logo Nametag", "Couronne devant les pseudos", "Visuels", false, true, 0, 0) { });
        ALL.add(new Module("freelook", "Freelook", "Regarde autour (maintiens Alt)", "Visuels", false, false, 0, 0) { });
        ALL.add(new Module("waypoints", "Waypoints", "Distance et direction (touche B)", "HUD", true, false, 220, 110) {
            @Override public void draw(Minecraft mc) {
                final double px = mc.thePlayer.posX, pz = mc.thePlayer.posZ;
                float yaw = mc.thePlayer.rotationYaw;
                List<Waypoints.Wp> l = new ArrayList<Waypoints.Wp>(Waypoints.LIST);
                Collections.sort(l, new Comparator<Waypoints.Wp>() {
                    public int compare(Waypoints.Wp a, Waypoints.Wp b) {
                        return Double.compare(Math.hypot(a.x + 0.5 - px, a.z + 0.5 - pz), Math.hypot(b.x + 0.5 - px, b.z + 0.5 - pz));
                    }
                });
                int yy = y, max = 0;
                for (int i = 0; i < l.size() && i < 5; i++) {
                    Waypoints.Wp p = l.get(i);
                    double dx = p.x + 0.5 - px, dz = p.z + 0.5 - pz;
                    String s = p.name + "  " + (int) Math.hypot(dx, dz) + "m  " + Waypoints.arrow(dx, dz, yaw);
                    mc.fontRendererObj.drawStringWithShadow(s, x, yy, 0xFFD7B8FF);
                    max = Math.max(max, mc.fontRendererObj.getStringWidth(s));
                    yy += 11;
                }
                w = Math.max(100, max); h = Math.max(12, yy - y);
            }
        });
        ALL.add(new Module("pausemenu", "Menu pause", "Menu pause Badboys", "Visuels", false, true, 0, 0) { });
        ALL.add(new Module("title", "Menu principal", "Ecran d'accueil Badboys", "Visuels", false, true, 0, 0) { });
        ALL.add(new Module("fast", "Fast", "Mode FPS : tout au minimum", "Visuels", false, false, 0, 0) {
            private boolean applied;
            @Override public void tick(Minecraft mc) {
                if (applied) return;
                mc.gameSettings.renderDistanceChunks = 6;
                mc.gameSettings.fancyGraphics = false;
                mc.gameSettings.particleSetting = 2;
                mc.gameSettings.ambientOcclusion = 0;
                mc.renderGlobal.loadRenderers();
                applied = true;
            }
            @Override public void onDisable(Minecraft mc) {
                if (!applied) return;
                mc.gameSettings.renderDistanceChunks = 12;
                mc.gameSettings.fancyGraphics = true;
                mc.gameSettings.particleSetting = 0;
                mc.gameSettings.ambientOcclusion = 2;
                mc.renderGlobal.loadRenderers();
                applied = false;
            }
        });
        ALL.add(new Module("cosmetics", "Cosmetiques", "Cape, ailes, chapeau, effets", "Visuels", false, true, 0, 0) { });
        ALL.add(new Module("oldanim", "Animations 1.7", "Blocage a l'epee (clic droit), block-hit", "Combat", false, true, 0, 0) { });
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
