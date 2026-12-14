package fr.badboys.mod.mixin;

import fr.badboys.mod.Modules;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Ajoute la couronne Badboys à gauche du pseudo (glyphe d'une police personnalisée). */
@Mixin(PlayerEntityRenderer.class)
public class PlayerLabelMixin {
    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), argsOnly = true)
    private Text badboys$crown(Text text) {
        if (!Modules.isOn("nametag") || text.getString().startsWith("\uE000")) return text;
        MutableText out = Text.empty();
        out.append(Text.literal("\uE000").setStyle(Style.EMPTY.withFont(new Identifier("badboys", "icons"))));
        out.append(Text.literal(" "));
        out.append(text);
        return out;
    }
}
