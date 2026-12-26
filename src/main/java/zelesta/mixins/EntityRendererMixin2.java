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
    private void onRenderLabelIfPresent(S var1, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState, CallbackInfo ci) {
        if (var1 instanceof PatEntityState patEntityState && PatHandState.hidesNameTag(patEntityState.zelesta$getPatEntityId())) {
            ci.cancel();
            return;
        }

        NameTag nameTag = NameTag.get();
        if (nameTag != null && nameTag.isEnabled()) {
            if (var1.entityType == EntityType.PLAYER && nameTag.player.getValue()) {
                ci.cancel();
            } else if (var1.entityType != EntityType.PLAYER && nameTag.mobs.getValue()) {
                ci.cancel();
            }
        }
    }

    @Inject(
        method = {"getDisplayName"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void hookNametag(T var1, CallbackInfoReturnable<Text> cir) {
        NameTag nameTag = NameTag.get();
        if (nameTag != null && nameTag.isEnabled() && var1 instanceof PlayerEntity entity && nameTag.player.getValue()) {
            if (nameTag.ignoreNaked.getValue() && !NameTag.hasArmor(entity)) {
                return;
            }

            cir.setReturnValue(null);
        }
    }
}
