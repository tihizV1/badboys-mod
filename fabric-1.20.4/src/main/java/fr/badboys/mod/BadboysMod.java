package fr.badboys.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class BadboysMod implements ClientModInitializer {
    public static KeyBinding menuKey, zoomKey, freelookKey, waypointKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Menu Badboys", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Badboys"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Zoom Badboys", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Badboys"));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Freelook Badboys", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "Badboys"));
        waypointKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Ajouter un waypoint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "Badboys"));
        Waypoints.load();
        Cosmetics.init(FabricLoader.getInstance().getConfigDir().resolve("badboys-cosmetics.json").toFile());
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof PlayerEntityRenderer) helper.register(new CosmeticsFeature((PlayerEntityRenderer) renderer));
        });
        Combat.register();
        HudRenderCallback.EVENT.register((ctx, delta) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(BadboysMod::tick);
    }

    private static void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) mc.setScreen(new BadboysScreen());
        Freelook.tick(mc);
        Effects.tick(mc);
        while (waypointKey.wasPressed()) Waypoints.addHere(mc);
        if (mc.player == null) return;
        Combat.tick(mc);
        for (Module m : Modules.ALL) if (m.enabled) m.tick(mc);
    }
}
