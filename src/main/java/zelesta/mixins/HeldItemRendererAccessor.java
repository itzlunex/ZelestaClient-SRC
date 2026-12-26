package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Arm;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin({HeldItemRenderer.class})
public interface HeldItemRendererAccessor {
    @Invoker("applyEatOrDrinkTransformation")
    void zelesta$applyEatOrDrinkTransformation(MatrixStack matrices, float tickProgress, Arm opposite, ItemStack stackInHand, PlayerEntity player);
}
