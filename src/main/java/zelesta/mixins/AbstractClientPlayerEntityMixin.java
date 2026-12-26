package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo.TextureAssetInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.render.Capes;

@Environment(EnvType.CLIENT)
@Mixin({AbstractClientPlayerEntity.class})
public abstract class AbstractClientPlayerEntityMixin {
    @Inject(
        method = {"getSkin"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void replaceCape(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity player = (AbstractClientPlayerEntity)(Object)this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && Client.get() != null) {
            boolean flag = player.getUuid().equals(client.player.getUuid());
            boolean isFriend = Client.get().friendManager().isFriend(player.getName().getString());
            Capes capes = Capes.get();
            if (capes != null) {
                Identifier id = capes.capeFor(flag, isFriend);
                if (id != null) {
                    TextureAssetInfo textureAssetInfo = new TextureAssetInfo(id);
                    SkinTextures returnValue = (SkinTextures)cir.getReturnValue();
                    cir.setReturnValue(
                        new SkinTextures(returnValue.body(), textureAssetInfo, textureAssetInfo, returnValue.model(), returnValue.secure())
                    );
                }
            }
        }
    }
}
