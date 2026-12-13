package fr.badboys.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class BadboysMod implements ClientModInitializer {
    public static KeyBinding menuKey, zoomKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Menu Badboys", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Badboys"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Zoom Badboys", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Badboys"));
        Combat.register();
        HudRenderCallback.EVENT.register((ctx, delta) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(BadboysMod::tick);
    }

    private static void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) mc.setScreen(new BadboysScreen());
        if (mc.player == null) return;
        Combat.tick(mc);
        for (Module m : Modules.ALL) if (m.enabled) m.tick(mc);
    }
}
