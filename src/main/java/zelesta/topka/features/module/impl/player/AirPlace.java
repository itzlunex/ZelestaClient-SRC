package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.player.PlaceUtil;

@ModuleInfo(
    name = "Air Place",
    desc = "Place blocks mid-air",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AirPlace extends Module {
    private final NumberSetting range = new NumberSetting(this, "Range", 4.5F, 1.0F, 6.0F, 0.1F);
    private boolean flag;

    public static AirPlace get() {
        return Modules.get(AirPlace.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean flagx = mc.options.useKey.isPressed();
            boolean flag1 = flagx && !this.flag;
            this.flag = flagx;
            if (flag1) {
                ItemStack itemstack = mc.player.getMainHandStack();
                if (itemstack.getItem() instanceof BlockItem && (mc.crosshairTarget == null || mc.crosshairTarget.getType() != Type.BLOCK)) {
                    Vec3d vec3d = mc.player.getEyePos();
                    Vec3d vec3d1 = mc.player.getRotationVec(1.0F);
                    Vec3d vec3d2 = vec3d.add(vec3d1.multiply((double)this.range.getValue().floatValue()));
                    BlockPos blockpos = BlockPos.ofFloored(vec3d2);
                    if (!mc.world.getBlockState(blockpos).isReplaceable()) {
                        blockpos = blockpos.offset(Direction.getFacing(vec3d1.x, vec3d1.y, vec3d1.z).getOpposite());
                        if (!mc.world.getBlockState(blockpos).isReplaceable()) {
                            return;
                        }
                    }

                    Direction direction = Direction.getFacing(-vec3d1.x, -vec3d1.y, -vec3d1.z);
                    if (direction == Direction.UP && vec3d1.y > 0.0) {
                        direction = Direction.DOWN;
                    }

                    BlockHitResult blockhitresult = new BlockHitResult(
                        Vec3d.ofCenter(blockpos)
                            .add((double)direction.getOffsetX() * 0.5, (double)direction.getOffsetY() * 0.5, (double)direction.getOffsetZ() * 0.5),
                        direction,
                        blockpos,
                        false
                    );
                    PlaceUtil.aimAt(blockhitresult.getPos());
                    CrystalUtil.place(blockhitresult, mc.player.getInventory().getSelectedSlot(), true);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag = false;
    }
}
