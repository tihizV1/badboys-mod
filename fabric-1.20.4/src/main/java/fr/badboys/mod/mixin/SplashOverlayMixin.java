package fr.badboys.mod.mixin;

import fr.badboys.mod.LoadingScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dessine l'écran de chargement Badboys par-dessus celui de Mojang. */
@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void badboys$render(DrawContext c, int mx, int my, float delta, CallbackInfo ci) {
        LoadingScreen.render(c);
    }
}
