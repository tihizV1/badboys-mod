package fr.badboys.mod.mixin;

import fr.badboys.mod.BadboysPauseScreen;
import fr.badboys.mod.BadboysTitleScreen;
import fr.badboys.mod.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Remplace le menu principal de Minecraft par celui de Badboys. */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen badboys$title(Screen screen) {
        if (screen != null && screen.getClass() == TitleScreen.class && Modules.isOn("title")) return new BadboysTitleScreen();
        if (screen != null && screen.getClass() == GameMenuScreen.class && Modules.isOn("pausemenu")) return new BadboysPauseScreen();
        return screen;
    }
}
