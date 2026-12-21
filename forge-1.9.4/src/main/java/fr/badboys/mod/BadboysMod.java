package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "badboys", name = "Badboys Mod", version = "0.3.0", clientSideOnly = true, acceptedMinecraftVersions = "[1.9.4]")
public class BadboysMod {
    public static final KeyBinding MENU_KEY = new KeyBinding("Menu Badboys", Keyboard.KEY_RSHIFT, "Badboys");

    public static final KeyBinding ZOOM_KEY = new KeyBinding("Zoom Badboys", Keyboard.KEY_C, "Badboys");

    public static final KeyBinding FREELOOK_KEY = new KeyBinding("Freelook Badboys", Keyboard.KEY_LMENU, "Badboys");
    public static final KeyBinding WAYPOINT_KEY = new KeyBinding("Ajouter un waypoint", Keyboard.KEY_B, "Badboys");

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        Config.load();
        ClientRegistry.registerKeyBinding(MENU_KEY);
        ClientRegistry.registerKeyBinding(ZOOM_KEY);
        ClientRegistry.registerKeyBinding(FREELOOK_KEY);
        ClientRegistry.registerKeyBinding(WAYPOINT_KEY);
        Waypoints.load();
        Cosmetics.init(new java.io.File(Minecraft.getMinecraft().mcDataDir, "config/badboys-cosmetics.json"));
        MinecraftForge.EVENT_BUS.register(new CosmeticsRender());
        MinecraftForge.EVENT_BUS.register(new Freelook());
        MinecraftForge.EVENT_BUS.register(new Combat());
        MinecraftForge.EVENT_BUS.register(new Nametag());
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new Hud());
    }

    /** Remplace le menu principal de Minecraft par celui de Badboys. */
    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent e) {
        if (e.getGui() != null && e.getGui().getClass() == GuiMainMenu.class && Modules.isOn("title")) e.setGui(new BadboysTitle());
        else if (e.getGui() != null && e.getGui().getClass() == GuiIngameMenu.class && Modules.isOn("pausemenu")) e.setGui(new BadboysPause());
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (MENU_KEY.isPressed()) mc.displayGuiScreen(new BadboysScreen());
        if (WAYPOINT_KEY.isPressed()) Waypoints.addHere(mc);
        if (mc.thePlayer == null) return;
        OldItemRenderer.install(mc);
        Effects.tick(mc);
        Combat.tick(mc);
        for (Module m : Modules.ALL) if (m.enabled) m.tick(mc);
    }
}
