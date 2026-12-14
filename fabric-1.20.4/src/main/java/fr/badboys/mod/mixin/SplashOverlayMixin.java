package fr.badboys.mod.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Écran de chargement Badboys : fond sombre, couronne violette et barre animée (remplace le logo Mojang rouge). */
@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    private static long badboys$fadeStart = -1;
    private static final String[] BADBOYS_CROWN = {
        "X......X......X", "XX....XXX....XX", "XX...XXXXX...XX", "XXX.XXXXXXX.XXX", "XXXXXXXXXXXXXXX",
        "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX", "...............", "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX" };

    @Inject(method = "render", at = @At("TAIL"))
    private void badboys$render(DrawContext c, int mx, int my, float delta, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        float a = 1f;
        if (mc.currentScreen != null) {                      // fin du chargement : fondu de 1 s comme le jeu
            if (badboys$fadeStart < 0) badboys$fadeStart = now;
            a = 1f - (now - badboys$fadeStart) / 1000f;
            if (a <= 0f) return;
        }
        int alpha = ((int) (a * 255)) << 24;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        c.fill(0, 0, w, h, alpha | 0x0B0818);
        int px = 6, cw = 15 * px, ch = 10 * px, x0 = (w - cw) / 2, y0 = h / 2 - ch / 2 - 10;
        for (int r = 0; r < BADBOYS_CROWN.length; r++)
            for (int col = 0; col < 15; col++)
                if (BADBOYS_CROWN[r].charAt(col) == 'X')
                    c.fill(x0 + col * px, y0 + r * px, x0 + (col + 1) * px, y0 + (r + 1) * px, alpha | 0x8B3DFF);
        int bw = 160, bx = (w - bw) / 2, by = y0 + ch + 24, seg = 50;
        c.fill(bx, by, bx + bw, by + 4, alpha | 0x1A1438);
        float t = (now % 1400) / 1400f;
        int sx = bx + (int) ((bw - seg) * (0.5f - 0.5f * (float) Math.cos(t * 2 * Math.PI)));
        c.fill(sx, by, sx + seg, by + 4, alpha | 0x8B3DFF);
    }
}
