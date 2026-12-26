package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.util.HeldItemContext;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import zelesta.topka.features.module.impl.render.CustomSwords;

@Environment(EnvType.CLIENT)
@Mixin({ItemModelManager.class})
public class ItemModelManagerMixin {
    @ModifyVariable(
        method = {"update"},
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private ItemStack zelesta$customSwordModel(ItemStack stack, ItemRenderState itemRenderState, ItemStack stack2, ItemDisplayContext itemDisplayContext, World world, HeldItemContext heldItemContext, int var7) {
        return CustomSwords.remap(stack, heldItemContext);
    }
}
