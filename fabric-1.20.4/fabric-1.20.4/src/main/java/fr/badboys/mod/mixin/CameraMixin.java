package fr.badboys.mod.mixin;

import fr.badboys.mod.Freelook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "update", at = @At("HEAD"))
    private void badboys$head(BlockView area, Entity focused, boolean third, boolean inverse, float delta, CallbackInfo ci) {
        if (Freelook.active && focused == MinecraftClient.getInstance().player) Freelook.swapIn(focused);
    }

    @Inject(method = "update", at = @At("TAIL"))
    private void badboys$tail(BlockView area, Entity focused, boolean third, boolean inverse, float delta, CallbackInfo ci) {
        Freelook.swapOut(focused);
    }
}
