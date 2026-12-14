package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** Dessine la couronne Badboys à gauche du pseudo des joueurs. */
public class Nametag {
    private static final ResourceLocation CROWN = new ResourceLocation("badboys", "textures/crown.png");

    @SubscribeEvent
    @SuppressWarnings("rawtypes")
    public void onLabel(RenderLivingEvent.Specials.Post e) {
        if (!Modules.isOn("nametag") || !(e.entity instanceof EntityPlayer)) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = (EntityPlayer) e.entity;
        if (p == mc.getRenderViewEntity() || p.isInvisible() || p.isSneaking() || p.getDistanceSqToEntity(mc.thePlayer) > 4096.0) return;
        RenderManager rm = e.renderer.getRenderManager();
        int half = mc.fontRendererObj.getStringWidth(p.getDisplayName().getFormattedText()) / 2;

        GlStateManager.pushMatrix();
        GlStateManager.translate((float) e.x, (float) e.y + p.height + 0.5F, (float) e.z);
        GL11.glNormal3f(0f, 1f, 0f);
        GlStateManager.rotate(-rm.playerViewY, 0f, 1f, 0f);
        GlStateManager.rotate(rm.playerViewX, 1f, 0f, 0f);
        GlStateManager.scale(-0.02666667F, -0.02666667F, 0.02666667F);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(CROWN);
        Gui.drawModalRectWithCustomSizedTexture(-half - 13, -1, 0, 0, 10, 10, 10, 10);
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
