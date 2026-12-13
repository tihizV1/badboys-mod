package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "badboys", name = "Badboys Mod", version = "0.1.0", clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class BadboysMod {
    public static final KeyBinding MENU_KEY = new KeyBinding("Menu Badboys", Keyboard.KEY_RSHIFT, "Badboys");
    private float previousGamma = -1f;

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        Config.load();
        ClientRegistry.registerKeyBinding(MENU_KEY);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new Hud());
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (MENU_KEY.isPressed()) mc.displayGuiScreen(new BadboysScreen());
        if (mc.thePlayer == null) return;

        // ToggleSprint : sprint automatique tant que tu avances
        if (Config.toggleSprint && mc.gameSettings.keyBindForward.isKeyDown() && !mc.thePlayer.isSneaking()
            && !mc.thePlayer.isCollidedHorizontally && mc.thePlayer.getFoodStats().getFoodLevel() > 6) {
            mc.thePlayer.setSprinting(true);
        }
        // Fullbright
        if (Config.fullbright) {
            if (previousGamma < 0) previousGamma = mc.gameSettings.gammaSetting;
            mc.gameSettings.gammaSetting = 100f;
        } else if (previousGamma >= 0) {
            mc.gameSettings.gammaSetting = previousGamma;
            previousGamma = -1f;
        }
    }
}
