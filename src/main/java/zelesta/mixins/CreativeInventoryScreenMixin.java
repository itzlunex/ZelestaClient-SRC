package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import zelesta.topka.other.utils.render.PanelTransform;

@Environment(EnvType.CLIENT)
@Mixin({CreativeInventoryScreen.class})
public abstract class CreativeInventoryScreenMixin {
    @Redirect(
        method = {"drawBackground"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/ingame/InventoryScreen;drawEntity(Lnet/minecraft/client/gui/DrawContext;IIIIIFFFLnet/minecraft/entity/LivingEntity;)V"
        ),
        require = 0
    )
    private void zelesta$movePlayerPreview(
        DrawContext context, int var2, int var3, int var4, int var5, int var6, float var7, float var8, float var9, LivingEntity living
    ) {
        if (!PanelTransform.active()) {
            InventoryScreen.drawEntity(context, var2, var3, var4, var5, var6, var7, var8, var9, living);
        } else {
            float[] afloat = PanelTransform.transform((float)var2, (float)var3);
            float[] afloat1 = PanelTransform.transform((float)var4, (float)var5);
            InventoryScreen.drawEntity(
                context, Math.round(afloat[0]), Math.round(afloat[1]), Math.round(afloat1[0]), Math.round(afloat1[1]), var6, var7, var8, var9, living
            );
        }
    }
}
