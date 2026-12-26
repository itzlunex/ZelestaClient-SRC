package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.features.cosmetic.pat.PatEntityState;
import zelesta.topka.features.cosmetic.pat.PatHandState;
import zelesta.topka.features.module.impl.render.NameTag;

@Environment(EnvType.CLIENT)
@Mixin({EntityRenderer.class})
public class EntityRendererMixin2<T extends Entity, S extends EntityRenderState> {
    @Inject(
        method = {"renderLabelIfPresent"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void onRenderLabelIfPresent(S var1, MatrixStack var2, OrderedRenderCommandQueue var3, CameraRenderState var4, CallbackInfo var5) {
        if (var1 instanceof PatEntityState patentitystate && PatHandState.hidesNameTag(patentitystate.zelesta$getPatEntityId())) {
            var5.cancel();
            return;
        }

        NameTag nametag = NameTag.get();
        if (nametag != null && nametag.isEnabled()) {
            if (var1.entityType == EntityType.PLAYER && nametag.player.getValue()) {
                var5.cancel();
            } else if (var1.entityType != EntityType.PLAYER && nametag.mobs.getValue()) {
                var5.cancel();
            }
        }
    }

    @Inject(
        method = {"getDisplayName"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void hookNametag(T var1, CallbackInfoReturnable<Text> var2) {
        NameTag nametag = NameTag.get();
        if (nametag != null && nametag.isEnabled() && var1 instanceof PlayerEntity playerentity && nametag.player.getValue()) {
            if (nametag.ignoreNaked.getValue() && !NameTag.hasArmor(playerentity)) {
                return;
            }

            var2.setReturnValue(null);
        }
    }
}
