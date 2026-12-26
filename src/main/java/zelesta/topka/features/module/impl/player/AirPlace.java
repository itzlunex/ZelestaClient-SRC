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
    private boolean isPressed2;

    public static AirPlace get() {
        return Modules.get(AirPlace.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean isPressed = mc.options.useKey.isPressed();
            boolean flag1 = isPressed && !this.isPressed2;
            this.isPressed2 = isPressed;
            if (flag1) {
                ItemStack mainHandStack = mc.player.getMainHandStack();
                if (mainHandStack.getItem() instanceof BlockItem && (mc.crosshairTarget == null || mc.crosshairTarget.getType() != Type.BLOCK)) {
                    Vec3d eyePos = mc.player.getEyePos();
                    Vec3d rotationVec = mc.player.getRotationVec(1.0F);
                    Vec3d vec = eyePos.add(rotationVec.multiply((double)this.range.getValue().floatValue()));
                    BlockPos pos = BlockPos.ofFloored(vec);
                    if (!mc.world.getBlockState(pos).isReplaceable()) {
                        pos = pos.offset(Direction.getFacing(rotationVec.x, rotationVec.y, rotationVec.z).getOpposite());
                        if (!mc.world.getBlockState(pos).isReplaceable()) {
                            return;
                        }
                    }

                    Direction facing = Direction.getFacing(-rotationVec.x, -rotationVec.y, -rotationVec.z);
                    if (facing == Direction.UP && rotationVec.y > 0.0) {
                        facing = Direction.DOWN;
                    }

                    BlockHitResult hit = new BlockHitResult(
                        Vec3d.ofCenter(pos)
                            .add((double)facing.getOffsetX() * 0.5, (double)facing.getOffsetY() * 0.5, (double)facing.getOffsetZ() * 0.5),
                        facing,
                        pos,
                        false
                    );
                    PlaceUtil.aimAt(hit.getPos());
                    CrystalUtil.place(hit, mc.player.getInventory().getSelectedSlot(), true);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.isPressed2 = false;
    }
}
