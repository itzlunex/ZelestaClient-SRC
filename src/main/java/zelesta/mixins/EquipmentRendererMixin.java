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
        RenderCommandQueue var1,
        Model<?> var2,
        Object var3,
        MatrixStack var4,
        RenderLayer var5,
        int var6,
        int var7,
        int var8,
        Sprite var9,
        int var10,
        CrumblingOverlayCommand var11,
        Operation<Void> var12,
        @Local(argsOnly = true) LayerType var13,
        @Local(argsOnly = true) ItemStack var14,
        @Local(ordinal = 1) Identifier var15
    ) {
        LiquidArmor liquidarmor = LiquidArmor.getInstance();
        if (liquidarmor == null || !ArmorGlassPipeline.isWorldPass() || !liquidarmor.applies(var3, var14, var13)) {
            var12.call(new Object[]{var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11});
        } else if (liquidarmor.glassStyle()) {
            var12.call(
                new Object[]{
                    var1, var2, var3, var4, ArmorGlassPipeline.layer(var15), liquidarmor.glassMaterial(), var7, liquidarmor.glassColor(), var9, var10, var11
                }
            );
        } else {
            var12.call(new Object[]{var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11});
            var12.call(
                new Object[]{
                    var1,
                    var2,
                    var3,
                    var4,
                    ShaderEspArmorRenderer.armorLayer(var15),
                    ShaderEspArmorRenderer.ARMOR_PATTERN,
                    Integer.MIN_VALUE,
                    liquidarmor.tint.getValue() | 0xFF000000,
                    var9,
                    0,
                    null
                }
            );
        }
    }
}
