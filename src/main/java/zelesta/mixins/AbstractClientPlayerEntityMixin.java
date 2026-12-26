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
    private void replaceCape(CallbackInfoReturnable<SkinTextures> var1) {
        AbstractClientPlayerEntity abstractclientplayerentity = (AbstractClientPlayerEntity)(Object)this;
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (minecraftclient.player != null && Client.get() != null) {
            boolean flag = abstractclientplayerentity.getUuid().equals(minecraftclient.player.getUuid());
            boolean flag1 = Client.get().friendManager().isFriend(abstractclientplayerentity.getName().getString());
            Capes capes = Capes.get();
            if (capes != null) {
                Identifier identifier = capes.capeFor(flag, flag1);
                if (identifier != null) {
                    TextureAssetInfo textureassetinfo = new TextureAssetInfo(identifier);
                    SkinTextures skintextures = (SkinTextures)var1.getReturnValue();
                    var1.setReturnValue(
                        new SkinTextures(skintextures.body(), textureassetinfo, textureassetinfo, skintextures.model(), skintextures.secure())
                    );
                }
            }
        }
    }
}
