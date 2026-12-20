package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.BlockPos;
import java.lang.reflect.Field;

/**
 * Animations 1.7 en 1.9.4 : avec une épée en main, clic droit = pose de blocage (comme en 1.7),
 * le bras peut frapper pendant le blocage (block-hit), et l'épée ne "descend" plus après un coup
 * (le temps de recharge de la 1.9 ne se voit plus). Visuel uniquement : le serveur décide des vraies règles.
 */
public class OldItemRenderer extends ItemRenderer {
    private final Minecraft mc;
    private static Field field;

    public OldItemRenderer(Minecraft mc) {
        super(mc);
        this.mc = mc;
    }

    /** Remplace le dessinateur de main du jeu (champ "final" retrouvé par son type). */
    public static void install(Minecraft mc) {
        try {
            if (field == null) {
                for (Field f : EntityRenderer.class.getDeclaredFields()) {
                    if (f.getType() == ItemRenderer.class) { f.setAccessible(true); field = f; break; }
                }
            }
            if (field != null && !(field.get(mc.entityRenderer) instanceof OldItemRenderer)) field.set(mc.entityRenderer, new OldItemRenderer(mc));
        } catch (Exception ignored) { }
    }

    @Override
    public void renderItemInFirstPerson(float pt) {
        EntityPlayerSP p = mc.thePlayer;
        ItemStack held = p == null ? null : p.getHeldItemMainhand();
        if (!Modules.isOn("oldanim") || held == null || !(held.getItem() instanceof ItemSword) || p.getHeldItemOffhand() != null
            || p.isHandActive() || p.getPrimaryHand() != EnumHandSide.RIGHT) {
            super.renderItemInFirstPerson(pt);
            return;
        }
        boolean block = mc.gameSettings.keyBindUseItem.isKeyDown() && mc.currentScreen == null;
        float swing = p.getSwingProgress(pt);

        // mise en place identique à celle du jeu : éclairage et léger retard du bras sur la caméra
        float pitch = p.prevRotationPitch + (p.rotationPitch - p.prevRotationPitch) * pt;
        float yaw = p.prevRotationYaw + (p.rotationYaw - p.prevRotationYaw) * pt;
        GlStateManager.pushMatrix();
        GlStateManager.rotate(pitch, 1f, 0f, 0f);
        GlStateManager.rotate(yaw, 0f, 1f, 0f);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();
        int light = mc.theWorld.getCombinedLight(new BlockPos(p.posX, p.posY + (double) p.getEyeHeight(), p.posZ), 0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) (light & 65535), (float) (light >> 16));
        float armPitch = p.prevRenderArmPitch + (p.renderArmPitch - p.prevRenderArmPitch) * pt;
        float armYaw = p.prevRenderArmYaw + (p.renderArmYaw - p.prevRenderArmYaw) * pt;
        GlStateManager.rotate((p.rotationPitch - armPitch) * 0.1F, 1f, 0f, 0f);
        GlStateManager.rotate((p.rotationYaw - armYaw) * 0.1F, 0f, 1f, 0f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();

        float sq = (float) Math.sin(Math.sqrt(swing) * Math.PI);
        GlStateManager.translate(-0.4F * sq, 0.2F * (float) Math.sin(Math.sqrt(swing) * Math.PI * 2.0), -0.2F * (float) Math.sin(swing * Math.PI));
        GlStateManager.translate(0.56F, -0.52F, -0.72F);                 // épée toujours "sortie" : pas de descente après un coup
        float a = (float) Math.sin(swing * swing * Math.PI);
        GlStateManager.rotate(45.0F + a * -20.0F, 0f, 1f, 0f);
        GlStateManager.rotate(sq * -20.0F, 0f, 0f, 1f);
        GlStateManager.rotate(sq * -80.0F, 1f, 0f, 0f);
        GlStateManager.rotate(-45.0F, 0f, 1f, 0f);
        if (block) {                                                      // pose de blocage de la 1.7, convertie pour les modèles 1.9
            GlStateManager.rotate(45.0F, 0f, 1f, 0f);
            GlStateManager.translate(-0.2F, 0.08F, 0.0F);
            GlStateManager.rotate(30.0F, 0f, 1f, 0f);
            GlStateManager.rotate(-80.0F, 1f, 0f, 0f);
            GlStateManager.rotate(60.0F, 0f, 1f, 0f);
            GlStateManager.rotate(-45.0F, 0f, 1f, 0f);
        }
        renderItemSide(p, held, ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND, false);

        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
    }
}
