package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.model.Model;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.equipment.EquipmentModel.LayerType;
import net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.features.module.impl.render.LiquidArmor;
import zelesta.topka.other.utils.render.ArmorGlassPipeline;
import zelesta.topka.other.utils.render.ShaderEspArmorRenderer;

@Environment(EnvType.CLIENT)
@Mixin({EquipmentRenderer.class})
public class EquipmentRendererMixin {
    @WrapOperation(
        method = {"render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/RenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/texture/Sprite;ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V",
            ordinal = 0
        )},
        require = 1
    )
    private void zelesta$glassArmor(
        RenderCommandQueue renderCommandQueue,
        Model<?> model,
        Object object,
        MatrixStack matrices,
        RenderLayer renderLayer,
        int var6,
        int var7,
        int var8,
        Sprite sprite,
        int var10,
        CrumblingOverlayCommand crumblingOverlayCommand,
        Operation<Void> operation,
        @Local(argsOnly = true) LayerType layerType,
        @Local(argsOnly = true) ItemStack stack,
        @Local(ordinal = 1) Identifier id
    ) {
        LiquidArmor liquidArmor = LiquidArmor.getInstance();
        if (liquidArmor == null || !ArmorGlassPipeline.isWorldPass() || !liquidArmor.applies(object, stack, layerType)) {
            operation.call(new Object[]{renderCommandQueue, model, object, matrices, renderLayer, var6, var7, var8, sprite, var10, crumblingOverlayCommand});
        } else if (liquidArmor.glassStyle()) {
            operation.call(
                new Object[]{
                    renderCommandQueue, model, object, matrices, ArmorGlassPipeline.layer(id), liquidArmor.glassMaterial(), var7, liquidArmor.glassColor(), sprite, var10, crumblingOverlayCommand
                }
            );
        } else {
            operation.call(new Object[]{renderCommandQueue, model, object, matrices, renderLayer, var6, var7, var8, sprite, var10, crumblingOverlayCommand});
            operation.call(
                new Object[]{
                    renderCommandQueue,
                    model,
                    object,
                    matrices,
                    ShaderEspArmorRenderer.armorLayer(id),
                    ShaderEspArmorRenderer.ARMOR_PATTERN,
                    Integer.MIN_VALUE,
                    liquidArmor.tint.getValue() | 0xFF000000,
                    sprite,
                    0,
                    null
                }
            );
        }
    }
}
