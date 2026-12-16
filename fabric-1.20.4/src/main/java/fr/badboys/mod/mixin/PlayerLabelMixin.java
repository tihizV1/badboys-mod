package fr.badboys.mod.mixin;

import fr.badboys.mod.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Ajoute la couronne Badboys à gauche du pseudo des joueurs (glyphe d'une police personnalisée). */
@Mixin(EntityRenderer.class)
public class PlayerLabelMixin {
    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), argsOnly = true)
    private Text badboys$crown(Text text) {
        if (!Modules.isOn("nametag")) return text;
        String s = text.getString();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (s.startsWith("\uE000") || mc.world == null) return text;
        boolean player = false;
        for (PlayerEntity p : mc.world.getPlayers()) if (s.contains(p.getName().getString())) { player = true; break; }
        if (!player) return text;
        MutableText out = Text.empty();
        out.append(Text.literal("\uE000").setStyle(Style.EMPTY.withFont(new Identifier("badboys", "icons"))));
        out.append(Text.literal(" "));
        out.append(text);
        return out;
    }
}
