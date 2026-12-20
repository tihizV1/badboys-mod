package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;
import java.awt.image.BufferedImage;

/** Dessine la couronne Badboys à gauche du pseudo des joueurs. */
public class Nametag {
    private static ResourceLocation crown;
    private static final String[] ROWS = { "X......X......X", "XX....XXX....XX", "XX...XXXXX...XX", "XXX.XXXXXXX.XXX", "XXXXXXXXXXXXXXX",
        "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX", "...............", "XXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXX" };

    /** Texture de la couronne créée par le code (aucun fichier image à charger, donc plus de "cube violet et noir"). */
    static void bind(Minecraft mc) {
        if (crown == null) {
            BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            for (int r = 0; r < ROWS.length; r++)
                for (int c = 0; c < 15; c++)
                    if (ROWS[r].charAt(c) == 'X') img.setRGB(c, r + 3, 0xFF8B3DFF);
            img.setRGB(0, 3, 0xFFC8A0FF); img.setRGB(7, 3, 0xFFC8A0FF); img.setRGB(14, 3, 0xFFC8A0FF);
            crown = mc.getTextureManager().getDynamicTextureLocation("badboys_crown", new DynamicTexture(img));
        }
        mc.getTextureManager().bindTexture(crown);
    }

    @SubscribeEvent
    @SuppressWarnings("rawtypes")
    public void onLabel(RenderLivingEvent.Specials.Post e) {
        if (!Modules.isOn("nametag") || !(e.getEntity() instanceof EntityPlayer)) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = (EntityPlayer) e.getEntity();
        if (p == mc.getRenderViewEntity() || p.isInvisible() || p.isSneaking() || p.getDistanceSqToEntity(mc.thePlayer) > 4096.0) return;
        RenderManager rm = e.getRenderer().getRenderManager();
        int half = mc.fontRendererObj.getStringWidth(p.getDisplayName().getFormattedText()) / 2;

        GlStateManager.pushMatrix();
        GlStateManager.translate((float) e.getX(), (float) e.getY() + p.height + 0.5F, (float) e.getZ());
        GL11.glNormal3f(0f, 1f, 0f);
        GlStateManager.rotate(-rm.playerViewY, 0f, 1f, 0f);
        GlStateManager.rotate(rm.playerViewX, 1f, 0f, 0f);
        GlStateManager.scale(-0.02666667F, -0.02666667F, 0.02666667F);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1f, 1f, 1f, 1f);
        bind(mc);
        Gui.drawModalRectWithCustomSizedTexture(-half - 13, -1, 0, 0, 10, 10, 10, 10);
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
