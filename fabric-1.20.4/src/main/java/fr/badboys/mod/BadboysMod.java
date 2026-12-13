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
    public static KeyBinding menuKey;
    private static Double previousGamma;

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Menu Badboys", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Badboys"));
        HudRenderCallback.EVENT.register((ctx, delta) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(BadboysMod::tick);
    }

    private static void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) mc.setScreen(new BadboysScreen());
        if (mc.player == null) return;

        // ToggleSprint : sprint automatique tant que tu avances
        if (Config.toggleSprint && mc.options.forwardKey.isPressed() && !mc.player.isSneaking()
            && !mc.player.horizontalCollision && mc.player.getHungerManager().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }
        // Fullbright : luminosité max, restaurée quand on désactive
        if (Config.fullbright) {
            if (previousGamma == null) previousGamma = mc.options.getGamma().getValue();
            mc.options.getGamma().setValue(15.0);
        } else if (previousGamma != null) {
            mc.options.getGamma().setValue(previousGamma);
            previousGamma = null;
        }
    }
}
