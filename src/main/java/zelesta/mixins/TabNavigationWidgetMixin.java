package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.TabNavigationWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.other.screen.VanillaScreenRestyle;

@Environment(EnvType.CLIENT)
@Mixin({TabNavigationWidget.class, CreateWorldScreen.class})
public abstract class TabNavigationWidgetMixin {
    @WrapOperation(
        method = {"render"},
        require = 1,
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIFFIIII)V"
        )}
    )
    private void zelesta$hideMenuSeparator(
        DrawContext context,
        RenderPipeline renderPipeline,
        Identifier id,
        int var4,
        int var5,
        float var6,
        float var7,
        int var8,
        int var9,
        int var10,
        int var11,
        Operation<Void> operation
    ) {
        if (!VanillaScreenRestyle.styled()) {
            operation.call(new Object[]{context, renderPipeline, id, var4, var5, var6, var7, var8, var9, var10, var11});
        }
    }
}
