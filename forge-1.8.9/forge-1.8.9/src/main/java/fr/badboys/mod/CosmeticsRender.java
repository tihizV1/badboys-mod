package fr.badboys.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.HashMap;
import java.util.Map;

/** Dessine tes cosmétiques (cape à physique, ailes, chapeau) sur ton joueur. Repère local : x = ta droite, y = haut, z = derrière toi. */
public class CosmeticsRender {
    private static final CapePhysics PHYS = new CapePhysics();
    private static final ResourceLocation PALETTE = new ResourceLocation("badboys", "textures/cosmetics/palette.png");
    private static final Map<String, ResourceLocation> TEX = new HashMap<String, ResourceLocation>();

    private static ResourceLocation tex(String id) {
        ResourceLocation r = TEX.get(id);
        if (r == null) { r = new ResourceLocation("badboys", "textures/cosmetics/" + id + ".png"); TEX.put(id, r); }
        return r;
    }

    private static float lerpAngle(float a, float b, float t) {
        float d = (b - a) % 360f;
        if (d > 180f) d -= 360f;
        if (d < -180f) d += 360f;
        return a + d * t;
    }

    private static void v(WorldRenderer wr, float x, float y, float z, float u, float w) { wr.pos(x, y, z).tex(u, w).endVertex(); }

    @SubscribeEvent
    public void onPost(RenderPlayerEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = e.entityPlayer;
        if (p != mc.thePlayer || p.isInvisible() || !Modules.isOn("cosmetics")) return;
        Cosmetics.Sel s = Cosmetics.get();
        if (!Cosmetics.has(s.cape) && !Cosmetics.has(s.wings) && !Cosmetics.has(s.hat)) return;
        float pt = e.partialRenderTick;
        float bodyYaw = lerpAngle(p.prevRenderYawOffset, p.renderYawOffset, pt);
        PHYS.update(p.prevPosX + (p.posX - p.prevPosX) * pt, p.prevPosY + (p.posY - p.prevPosY) * pt,
            p.prevPosZ + (p.posZ - p.prevPosZ) * pt, bodyYaw, System.nanoTime());
        boolean sneak = p.isSneaking();
        float br = Math.max(0.35f, p.getBrightness(pt));

        GlStateManager.pushMatrix();
        GlStateManager.translate((float) e.x, (float) e.y, (float) e.z);
        GlStateManager.rotate(180f - bodyYaw, 0f, 1f, 0f);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(516, 0.1f);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(br, br, br, 1f);
        if (Cosmetics.has(s.cape)) cape(mc, s.cape, sneak);
        if (Cosmetics.has(s.wings)) wings(mc, s.wings, sneak);
        if (Cosmetics.has(s.hat)) {
            float headYaw = lerpAngle(p.prevRotationYawHead, p.rotationYawHead, pt) - bodyYaw;
            hat(mc, s.hat, sneak, headYaw, p.prevRotationPitch + (p.rotationPitch - p.prevRotationPitch) * pt);
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void cape(Minecraft mc, String id, boolean sneak) {
        mc.getTextureManager().bindTexture(tex(id));
        float w = 5f / 16f, h = 2f / 16f, zi = 0f, zo = 1f / 16f, uo = 20f / 64f, ui = 40f / 64f, ue = 44f / 64f;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0f, sneak ? 1.3f : 1.5f, sneak ? 0.07f : 0.125f);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        for (int i = 0; i < CapePhysics.N; i++) {
            GlStateManager.rotate(-PHYS.a[i], 1f, 0f, 0f);
            GlStateManager.rotate(PHYS.b[i], 0f, 0f, 1f);
            float v0 = i * 4f / 32f, v1 = (i + 1) * 4f / 32f;
            wr.begin(7, DefaultVertexFormats.POSITION_TEX);
            v(wr, -w, 0, zo, 0, v0); v(wr, -w, -h, zo, 0, v1); v(wr, w, -h, zo, uo, v1); v(wr, w, 0, zo, uo, v0);      // extérieur
            v(wr, w, 0, zi, uo, v0); v(wr, w, -h, zi, uo, v1); v(wr, -w, -h, zi, ui, v1); v(wr, -w, 0, zi, ui, v0);    // intérieur
            v(wr, -w, 0, zi, ui, v0); v(wr, -w, -h, zi, ui, v1); v(wr, -w, -h, zo, ue, v1); v(wr, -w, 0, zo, ue, v0);  // tranches
            v(wr, w, 0, zi, ui, v0); v(wr, w, -h, zi, ui, v1); v(wr, w, -h, zo, ue, v1); v(wr, w, 0, zo, ue, v0);
            t.draw();
            GlStateManager.translate(0f, -h, 0f);
        }
        GlStateManager.popMatrix();
    }

    private void wings(Minecraft mc, String id, boolean sneak) {
        mc.getTextureManager().bindTexture(tex(id));
        float ang = PHYS.wingAngle(), W = 1.2f, y0 = 0.35f, y1 = -0.85f;
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        for (int s = -1; s <= 1; s += 2) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(s * 0.06f, sneak ? 1.12f : 1.3f, 0.16f);
            GlStateManager.rotate(-s * ang, 0f, 1f, 0f);
            wr.begin(7, DefaultVertexFormats.POSITION_TEX);
            v(wr, 0, y0, 0, 0, 0); v(wr, 0, y1, 0, 0, 1); v(wr, s * W, y1, 0, 1, 1); v(wr, s * W, y0, 0, 1, 0);
            t.draw();
            GlStateManager.popMatrix();
        }
    }

    private void box(WorldRenderer wr, float x0, float y0, float z0, float x1, float y1, float z1, int c) {
        float u = (c * 2 + 1) / 16f, w = 0.5f;
        v(wr, x0, y0, z0, u, w); v(wr, x0, y1, z0, u, w); v(wr, x1, y1, z0, u, w); v(wr, x1, y0, z0, u, w);
        v(wr, x0, y0, z1, u, w); v(wr, x1, y0, z1, u, w); v(wr, x1, y1, z1, u, w); v(wr, x0, y1, z1, u, w);
        v(wr, x0, y0, z0, u, w); v(wr, x0, y0, z1, u, w); v(wr, x0, y1, z1, u, w); v(wr, x0, y1, z0, u, w);
        v(wr, x1, y0, z0, u, w); v(wr, x1, y1, z0, u, w); v(wr, x1, y1, z1, u, w); v(wr, x1, y0, z1, u, w);
        v(wr, x0, y0, z0, u, w); v(wr, x1, y0, z0, u, w); v(wr, x1, y0, z1, u, w); v(wr, x0, y0, z1, u, w);
        v(wr, x0, y1, z0, u, w); v(wr, x0, y1, z1, u, w); v(wr, x1, y1, z1, u, w); v(wr, x1, y1, z0, u, w);
    }

    private void hat(Minecraft mc, String id, boolean sneak, float headYaw, float pitch) {
        float[][] boxes = Hats.get(id);
        if (boxes == null) return;
        mc.getTextureManager().bindTexture(PALETTE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0f, sneak ? 1.3f : 1.5f, sneak ? -0.05f : 0f);
        GlStateManager.rotate(-headYaw, 0f, 1f, 0f);
        GlStateManager.rotate(-pitch, 1f, 0f, 0f);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        wr.begin(7, DefaultVertexFormats.POSITION_TEX);
        for (float[] b : boxes) box(wr, b[0], b[1], b[2], b[3], b[4], b[5], (int) b[6]);
        t.draw();
        GlStateManager.popMatrix();
    }
}
