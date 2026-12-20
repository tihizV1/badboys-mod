package fr.badboys.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.HashMap;
import java.util.Map;

/** Dessine tes cosmétiques (cape à physique, ailes, chapeau) sur ton joueur. */
public class CosmeticsFeature extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static final CapePhysics PHYS = new CapePhysics();
    private static final Identifier PALETTE = new Identifier("badboys", "textures/cosmetics/palette.png");
    private static final Map<String, Identifier> TEX = new HashMap<>();

    public CosmeticsFeature(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> ctx) { super(ctx); }

    private static Identifier tex(String id) { return TEX.computeIfAbsent(id, k -> new Identifier("badboys", "textures/cosmetics/" + k + ".png")); }

    private static void v(VertexConsumer vc, MatrixStack.Entry e, int light, float x, float y, float z, float u, float w, float nx, float ny, float nz) {
        vc.vertex(e.getPositionMatrix(), x, y, z).color(255, 255, 255, 255).texture(u, w).overlay(OverlayTexture.DEFAULT_UV)
            .light(light).normal(e.getNormalMatrix(), nx, ny, nz).next();
    }

    @Override
    public void render(MatrixStack m, VertexConsumerProvider vp, int light, AbstractClientPlayerEntity p, float limbAngle, float limbDistance,
                       float tickDelta, float anim, float headYaw, float headPitch) {
        if (p != MinecraftClient.getInstance().player || p.isInvisible() || !Modules.isOn("cosmetics")) return;
        Cosmetics.Sel s = Cosmetics.get();
        Vec3d pos = p.getLerpedPos(tickDelta);
        PHYS.update(pos.x, pos.y, pos.z, MathHelper.lerpAngleDegrees(tickDelta, p.prevBodyYaw, p.bodyYaw), System.nanoTime());
        boolean sneak = p.isInSneakingPose();
        if (Cosmetics.has(s.cape)) cape(m, vp, light, sneak, s.cape);
        if (Cosmetics.has(s.wings)) wings(m, vp, light, sneak, s.wings);
        if (Cosmetics.has(s.hat)) hat(m, vp, light, s.hat);
    }

    private void cape(MatrixStack m, VertexConsumerProvider vp, int light, boolean sneak, String id) {
        VertexConsumer vc = vp.getBuffer(RenderLayer.getEntityCutoutNoCull(tex(id)));
        m.push();
        m.translate(0f, 0f, 0.125f);
        if (sneak) m.translate(0f, 0.142f, -0.0178f);
        float w = 5f / 16f, h = 2f / 16f, zi = 0f, zo = 1f / 16f, uo = 20f / 64f, ui = 40f / 64f, ue = 44f / 64f;
        for (int i = 0; i < CapePhysics.N; i++) {
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(PHYS.a[i]));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(PHYS.b[i]));
            MatrixStack.Entry e = m.peek();
            float v0 = i * 4f / 32f, v1 = (i + 1) * 4f / 32f;
            // face extérieure (vue de dos, l'axe x du modèle est inversé)
            v(vc, e, light, w, 0, zo, 0, v0, 0, 0, 1); v(vc, e, light, w, h, zo, 0, v1, 0, 0, 1);
            v(vc, e, light, -w, h, zo, uo, v1, 0, 0, 1); v(vc, e, light, -w, 0, zo, uo, v0, 0, 0, 1);
            // face intérieure
            v(vc, e, light, w, 0, zi, uo, v0, 0, 0, -1); v(vc, e, light, w, h, zi, uo, v1, 0, 0, -1);
            v(vc, e, light, -w, h, zi, ui, v1, 0, 0, -1); v(vc, e, light, -w, 0, zi, ui, v0, 0, 0, -1);
            // tranches
            v(vc, e, light, w, 0, zi, ui, v0, 1, 0, 0); v(vc, e, light, w, h, zi, ui, v1, 1, 0, 0);
            v(vc, e, light, w, h, zo, ue, v1, 1, 0, 0); v(vc, e, light, w, 0, zo, ue, v0, 1, 0, 0);
            v(vc, e, light, -w, 0, zi, ui, v0, -1, 0, 0); v(vc, e, light, -w, h, zi, ui, v1, -1, 0, 0);
            v(vc, e, light, -w, h, zo, ue, v1, -1, 0, 0); v(vc, e, light, -w, 0, zo, ue, v0, -1, 0, 0);
            m.translate(0f, h, 0f);
        }
        m.pop();
    }

    private void wings(MatrixStack m, VertexConsumerProvider vp, int light, boolean sneak, String id) {
        VertexConsumer vc = vp.getBuffer(RenderLayer.getEntityCutoutNoCull(tex(id)));
        float ang = PHYS.wingAngle(), W = 1.2f, y0 = -0.35f, y1 = 0.85f;
        for (int s = -1; s <= 1; s += 2) {
            m.push();
            m.translate(s * 0.06f, sneak ? 0.32f : 0.18f, 0.16f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-s * ang));
            MatrixStack.Entry e = m.peek();
            v(vc, e, light, 0, y0, 0, 0, 0, 0, 0, 1); v(vc, e, light, 0, y1, 0, 0, 1, 0, 0, 1);
            v(vc, e, light, s * W, y1, 0, 1, 1, 0, 0, 1); v(vc, e, light, s * W, y0, 0, 1, 0, 0, 0, 1);
            m.pop();
        }
    }

    private void box(VertexConsumer vc, MatrixStack.Entry e, int light, float x0, float y0, float z0, float x1, float y1, float z1, int c) {
        float u = (c * 2 + 1) / 16f, w = 0.5f;
        v(vc, e, light, x0, y0, z0, u, w, 0, 0, -1); v(vc, e, light, x0, y1, z0, u, w, 0, 0, -1); v(vc, e, light, x1, y1, z0, u, w, 0, 0, -1); v(vc, e, light, x1, y0, z0, u, w, 0, 0, -1);
        v(vc, e, light, x0, y0, z1, u, w, 0, 0, 1); v(vc, e, light, x1, y0, z1, u, w, 0, 0, 1); v(vc, e, light, x1, y1, z1, u, w, 0, 0, 1); v(vc, e, light, x0, y1, z1, u, w, 0, 0, 1);
        v(vc, e, light, x0, y0, z0, u, w, -1, 0, 0); v(vc, e, light, x0, y0, z1, u, w, -1, 0, 0); v(vc, e, light, x0, y1, z1, u, w, -1, 0, 0); v(vc, e, light, x0, y1, z0, u, w, -1, 0, 0);
        v(vc, e, light, x1, y0, z0, u, w, 1, 0, 0); v(vc, e, light, x1, y1, z0, u, w, 1, 0, 0); v(vc, e, light, x1, y1, z1, u, w, 1, 0, 0); v(vc, e, light, x1, y0, z1, u, w, 1, 0, 0);
        v(vc, e, light, x0, y0, z0, u, w, 0, -1, 0); v(vc, e, light, x1, y0, z0, u, w, 0, -1, 0); v(vc, e, light, x1, y0, z1, u, w, 0, -1, 0); v(vc, e, light, x0, y0, z1, u, w, 0, -1, 0);
        v(vc, e, light, x0, y1, z0, u, w, 0, 1, 0); v(vc, e, light, x0, y1, z1, u, w, 0, 1, 0); v(vc, e, light, x1, y1, z1, u, w, 0, 1, 0); v(vc, e, light, x1, y1, z0, u, w, 0, 1, 0);
    }

    private void hat(MatrixStack m, VertexConsumerProvider vp, int light, String id) {
        float[][] boxes = Hats.get(id);
        if (boxes == null) return;
        m.push();
        this.getContextModel().head.rotate(m);
        VertexConsumer vc = vp.getBuffer(RenderLayer.getEntityCutoutNoCull(PALETTE));
        MatrixStack.Entry e = m.peek();
        for (float[] b : boxes) box(vc, e, light, b[0], -b[4], b[2], b[3], -b[1], b[5], (int) b[6]);   // y du modèle = vers le bas
        m.pop();
    }
}
