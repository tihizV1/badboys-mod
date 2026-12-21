package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Liste des modules. Pour en ajouter un : copie un bloc ci-dessous. */
public class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    private static Double prevGamma;
    private static Integer prevFov;
    private static boolean zooming;

    /** Petit encadré texte, et met à jour la taille du module. */
    static void box(DrawContext c, MinecraftClient mc, Module m, String text) {
        int w = mc.textRenderer.getWidth(text) + 10;
        c.fill(m.x, m.y, m.x + w, m.y + 16, 0x99000000);
        c.drawTextWithShadow(mc.textRenderer, text, m.x + 5, m.y + 4, 0xFFD7B8FF);
        m.w = w; m.h = 16;
    }

    public static boolean isOn(String id) {
        for (Module m : ALL) if (m.id.equals(id)) return m.enabled;
        return false;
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
            private boolean forced;
            // On "appuie" la touche sprint au lieu de forcer l'état du joueur : le jeu gère lui-même
            // l'arrêt du sprint après un coup, donc plus de retour en arrière (désynchro serveur).
            @Override public void tick(MinecraftClient mc) {
                if (mc.player == null) return;
                if (mc.options.forwardKey.isPressed() && !mc.player.isSneaking()) { mc.options.sprintKey.setPressed(true); forced = true; }
                else if (forced) { mc.options.sprintKey.setPressed(false); forced = false; }
            }
            @Override public void onDisable(MinecraftClient mc) { if (forced) { mc.options.sprintKey.setPressed(false); forced = false; } }
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                box(c, mc, this, mc.player.isSprinting() ? "[Sprinting (Toggled)]" : "[Sprint Toggle]");
            }
        });

        ALL.add(new Module("armor", "Armor Status", "Armure et durabilité", "HUD", true, false, 10, 150) {
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                int yy = y;
                for (int i = 3; i >= 0; i--) {
                    ItemStack s = mc.player.getInventory().armor.get(i);
                    if (s.isEmpty()) continue;
                    c.drawItem(s, x, yy);
                    if (s.getMaxDamage() > 0) c.drawTextWithShadow(mc.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()), x + 20, yy + 4, 0xFFFFFFFF);
                    yy += 18;
                }
                w = 60; h = Math.max(18, yy - y);
            }
        });
        ALL.add(new Module("potions", "Potion Effects", "Effets actifs et durée", "HUD", true, false, 10, 230) {
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                int yy = y;
                for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                    int s = Math.max(0, e.getDuration() / 20);
                    String t = e.getDuration() < 0 ? "inf" : String.format("%d:%02d", s / 60, s % 60);
                    c.drawTextWithShadow(mc.textRenderer, e.getEffectType().getName().getString() + " " + (e.getAmplifier() + 1) + " (" + t + ")", x, yy, 0xFFD7B8FF);
                    yy += 11;
                }
                w = 120; h = Math.max(12, yy - y);
            }
        });
        ALL.add(new Module("ping", "Ping", "Ta latence en ms", "HUD", true, false, 220, 10) {
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                PlayerListEntry pe = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                box(c, mc, this, (pe == null ? 0 : pe.getLatency()) + " ms");
            }
        });
        ALL.add(new Module("direction", "Direction", "Point cardinal", "HUD", true, false, 220, 30) {
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                String d = mc.player.getHorizontalFacing().asString();
                box(c, mc, this, "Direction : " + (d.equals("north") ? "Nord" : d.equals("south") ? "Sud" : d.equals("east") ? "Est" : "Ouest"));
            }
        });
        ALL.add(new Module("items", "Item Counter", "Pommes, perles, flèches", "HUD", true, false, 220, 90) {
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                int ga = 0, ep = 0, ar = 0;
                for (ItemStack s : mc.player.getInventory().main) {
                    if (s.isOf(Items.GOLDEN_APPLE) || s.isOf(Items.ENCHANTED_GOLDEN_APPLE)) ga += s.getCount();
                    else if (s.isOf(Items.ENDER_PEARL)) ep += s.getCount();
                    else if (s.isOf(Items.ARROW)) ar += s.getCount();
                }
                box(c, mc, this, "Pommes " + ga + " | Perles " + ep + " | Flèches " + ar);
            }
        });
        ALL.add(new Module("reach", "Reach Display", "Distance du dernier coup", "Combat", true, false, 220, 50) {
            @Override public void draw(DrawContext c, MinecraftClient mc) { box(c, mc, this, "Reach : " + String.format("%.2f", Combat.reach)); }
        });
        ALL.add(new Module("combo", "Combo Counter", "Coups consécutifs", "Combat", true, false, 220, 70) {
            @Override public void draw(DrawContext c, MinecraftClient mc) { box(c, mc, this, "Combo : " + Combat.combo); }
        });
        ALL.add(new Module("hitboxes", "Hitboxes", "Affiche les hitboxes", "Combat", false, false, 0, 0) {
            @Override public void tick(MinecraftClient mc) { mc.getEntityRenderDispatcher().setRenderHitboxes(true); }
            @Override public void onDisable(MinecraftClient mc) { mc.getEntityRenderDispatcher().setRenderHitboxes(false); }
        });
        ALL.add(new Module("zoom", "Zoom", "Maintiens C pour zoomer", "Visuels", false, false, 0, 0) {
            @Override public void tick(MinecraftClient mc) {
                if (BadboysMod.zoomKey.isPressed()) {
                    if (!zooming) { prevFov = mc.options.getFov().getValue(); zooming = true; }
                    mc.options.getFov().setValue(30);
                } else if (zooming) onDisable(mc);
            }
            @Override public void onDisable(MinecraftClient mc) {
                if (zooming && prevFov != null) mc.options.getFov().setValue(prevFov);
                zooming = false;
            }
        });
        ALL.add(new Module("time", "Time Changer", "Jour permanent", "Visuels", false, false, 0, 0) {
            @Override public void tick(MinecraftClient mc) { if (mc.world != null) mc.world.setTimeOfDay(6000L); }
        });
        ALL.add(new Module("noweather", "Sans pluie", "Désactive pluie et orage", "Visuels", false, false, 0, 0) {
            @Override public void tick(MinecraftClient mc) { if (mc.world != null) { mc.world.setRainGradient(0f); mc.world.setThunderGradient(0f); } }
        });
        ALL.add(new Module("boost", "PvP Fluide", "FPS max, sans vsync ni bobbing", "Combat", false, true, 0, 0) {
            private boolean applied;
            @Override public void tick(MinecraftClient mc) {
                if (applied) return;
                mc.options.getMaxFps().setValue(260);          // 260 = illimité
                mc.options.getEnableVsync().setValue(false);   // moins de latence
                mc.options.getBobView().setValue(false);       // visée plus stable
                mc.options.getFovEffectScale().setValue(0.0);  // plus de zoom/dézoom avec la vitesse
                applied = true;
            }
            @Override public void onDisable(MinecraftClient mc) {
                if (!applied) return;
                mc.options.getMaxFps().setValue(120); mc.options.getEnableVsync().setValue(true);
                mc.options.getBobView().setValue(true); mc.options.getFovEffectScale().setValue(1.0);
                applied = false;
            }
        });
        ALL.add(new Module("nametag", "Logo Nametag", "Couronne devant les pseudos", "Visuels", false, true, 0, 0) { });
        ALL.add(new Module("freelook", "Freelook", "Regarde autour (maintiens Alt)", "Visuels", false, false, 0, 0) { });
        ALL.add(new Module("waypoints", "Waypoints", "Distance et direction (touche B)", "HUD", true, false, 220, 110) {
            @Override public void draw(DrawContext c, MinecraftClient mc) {
                double px = mc.player.getX(), pz = mc.player.getZ();
                float yaw = mc.player.getYaw();
                List<Waypoints.Wp> l = new ArrayList<>(Waypoints.LIST);
                l.sort(Comparator.comparingDouble(p -> Math.hypot(p.x + 0.5 - px, p.z + 0.5 - pz)));
                int yy = y, max = 0;
                for (int i = 0; i < l.size() && i < 5; i++) {
                    Waypoints.Wp p = l.get(i);
                    double dx = p.x + 0.5 - px, dz = p.z + 0.5 - pz;
                    String s = p.name + "  " + (int) Math.hypot(dx, dz) + "m  " + Waypoints.arrow(dx, dz, yaw);
                    c.drawTextWithShadow(mc.textRenderer, s, x, yy, 0xFFD7B8FF);
                    max = Math.max(max, mc.textRenderer.getWidth(s));
                    yy += 11;
                }
                w = Math.max(100, max); h = Math.max(12, yy - y);
            }
        });
        ALL.add(new Module("pausemenu", "Menu pause", "Menu pause Badboys", "Visuels", false, true, 0, 0) { });
        ALL.add(new Module("title", "Menu principal", "Écran d'accueil Badboys", "Visuels", false, true, 0, 0) { });
        ALL.add(new Module("fast", "Fast", "Mode FPS : tout au minimum", "Visuels", false, false, 0, 0) {
            private boolean applied;
            @Override public void tick(MinecraftClient mc) {
                if (applied) return;
                mc.options.getViewDistance().setValue(6);
                mc.options.getSimulationDistance().setValue(5);
                mc.options.getGraphicsMode().setValue(GraphicsMode.FAST);
                mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
                mc.options.getEntityShadows().setValue(false);
                mc.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
                mc.options.getBiomeBlendRadius().setValue(0);
                mc.options.getEntityDistanceScaling().setValue(0.5);
                mc.options.getAo().setValue(false);
                applied = true;
            }
            @Override public void onDisable(MinecraftClient mc) {
                if (!applied) return;
                mc.options.getViewDistance().setValue(12);
                mc.options.getSimulationDistance().setValue(12);
                mc.options.getGraphicsMode().setValue(GraphicsMode.FANCY);
                mc.options.getParticles().setValue(ParticlesMode.ALL);
                mc.options.getEntityShadows().setValue(true);
                mc.options.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
                mc.options.getBiomeBlendRadius().setValue(2);
                mc.options.getEntityDistanceScaling().setValue(1.0);
                mc.options.getAo().setValue(true);
                applied = false;
            }
        });
        ALL.add(new Module("cosmetics", "Cosmétiques", "Cape, ailes, chapeau, effets", "Visuels", false, true, 0, 0) { });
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
