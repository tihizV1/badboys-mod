package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import java.lang.reflect.Field;

/**
 * Animations 1.7 : le coup d'épée reste visible quand tu bloques (block-hit),
 * et manger / boire n'empêche plus de voir ton bras frapper.
 * Dans tous les autres cas, on laisse Minecraft dessiner normalement.
 */
public class OldItemRenderer extends ItemRenderer {
    private final Minecraft mc;
    private static Field field;

    /**
     * Remplace le dessinateur de main du jeu par celui-ci. Le champ est "final", donc on le retrouve par son type
     * (fonctionne avec les noms de développement comme avec ceux du vrai jeu).
     */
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

    public OldItemRenderer(Minecraft mc) {
        super(mc);
        this.mc = mc;
    }

    @Override
    public void renderItemInFirstPerson(float pt) {
        EntityPlayerSP p = mc.thePlayer;
        ItemStack held = p == null ? null : p.getHeldItem();
        if (!Modules.isOn("oldanim") || held == null || p.getItemInUseCount() <= 0 || p.getSwingProgress(pt) <= 0f) {
            super.renderItemInFirstPerson(pt);
            return;
        }
        EnumAction action = held.getItemUseAction();
        if (action != EnumAction.BLOCK && action != EnumAction.EAT && action != EnumAction.DRINK) {
            super.renderItemInFirstPerson(pt);
            return;
        }
        float swing = p.getSwingProgress(pt);

        // même mise en place que le jeu : éclairage et léger mouvement du bras selon la caméra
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

        // balancement du bras (1.7) appliqué même en utilisant l'objet
        float s1 = MathHelper.sin(MathHelper.sqrt_float(swing) * (float) Math.PI);
        GlStateManager.translate(-s1 * 0.4F, MathHelper.sin(MathHelper.sqrt_float(swing) * (float) Math.PI * 2.0F) * 0.2F,
            -MathHelper.sin(swing * (float) Math.PI) * 0.2F);
        if (action == EnumAction.BLOCK) {
            baseTransform(swing);
            GlStateManager.translate(-0.5F, 0.2F, 0.0F);
            GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);
        } else {
            drink(p, held, pt);
            baseTransform(swing);
        }
        renderItem(p, held, ItemCameraTransforms.TransformType.FIRST_PERSON);

        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
    }

    private static void baseTransform(float swing) {
        GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
        GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
        float a = MathHelper.sin(swing * swing * (float) Math.PI);
        float b = MathHelper.sin(MathHelper.sqrt_float(swing) * (float) Math.PI);
        GlStateManager.rotate(a * -20.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(b * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(b * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(0.4F, 0.4F, 0.4F);
    }

    private static void drink(EntityPlayerSP p, ItemStack held, float pt) {
        float f = (float) p.getItemInUseCount() - pt + 1.0F;
        float f1 = f / (float) held.getMaxItemUseDuration();
        float f2 = MathHelper.abs(MathHelper.cos(f / 4.0F * (float) Math.PI) * 0.1F);
        if (f1 >= 0.8F) f2 = 0.0F;
        GlStateManager.translate(0.0F, f2, 0.0F);
        float f3 = 1.0F - (float) Math.pow((double) f1, 27.0D);
        GlStateManager.translate(f3 * 0.6F, f3 * -0.5F, 0.0F);
        GlStateManager.rotate(f3 * 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(f3 * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(f3 * 30.0F, 0.0F, 0.0F, 1.0F);
    }
}
