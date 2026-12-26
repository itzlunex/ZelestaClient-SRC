package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.BedBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction.Type;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Anti Bed",
    desc = "Blocks bed bombing",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AntiBed extends Module {
    private final BooleanSetting stringTop = new BooleanSetting(this, "String top", false);
    private final BooleanSetting stringMiddle = new BooleanSetting(this, "String middle", true);
    private final BooleanSetting stringBottom = new BooleanSetting(this, "String bottom", false);
    private final BooleanSetting onlyInHole = new BooleanSetting(this, "Only in hole", true);
    private boolean flag3;

    public static AntiBed get() {
        return Modules.get(AntiBed.class);
    }

    private void rotateAndRun(BlockPos pos, Runnable action) {
        Vec3d vec = Vec3d.ofCenter(pos);
        Vec3d vec2 = vec.subtract(mc.player.getEyePos());
        float f = (float)Math.toDegrees(Math.atan2(vec2.z, vec2.x)) - 90.0F;
        float clamped = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec2.y, Math.hypot(vec2.x, vec2.z))), -90.0, 90.0);
        RotationComponent.update(new Rotation(MathHelper.wrapDegrees(f), clamped), 180.0F, 180.0F, 0, 3);
        action.run();
    }

    private int findStringSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.isOf(Items.STRING)) {
                return i;
            }
        }

        return -1;
    }

    private void startBreaking(BlockPos pos) {
        InventoryUtil.sendSequencedPacket(var1xx -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, Direction.UP, var1xx));
        InventoryUtil.sendSequencedPacket(var1xx -> new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.UP, var1xx));
    }

    private void abortBreaking(BlockPos pos) {
        mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, pos, Direction.UP));
        mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    private void placeString(BlockPos blockPos) {
        if (mc.world.getBlockState(blockPos).getBlock().asItem() != Items.STRING) {
            int stringSlot = this.findStringSlot();
            if (stringSlot != -1) {
                BlockHitResult placementHit = CrystalUtil.buildPlacementHit(blockPos);
                if (placementHit != null) {
                    CrystalUtil.place(placementHit, stringSlot, true);
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean flagx = true;

            for (Direction direction : Type.HORIZONTAL) {
                if (mc.world.getBlockState(mc.player.getBlockPos().offset(direction)).isReplaceable()) {
                    flagx = false;
                    break;
                }
            }

            if (!this.onlyInHole.getValue() || flagx) {
                BlockPos pos = mc.player.getBlockPos().up();
                boolean flag1 = mc.world.getBlockState(pos).getBlock() instanceof BedBlock;
                if (flag1 && !this.flag3) {
                    this.rotateAndRun(pos, () -> this.startBreaking(pos));
                    this.flag3 = true;
                } else if (!flag1 && this.flag3) {
                    this.rotateAndRun(pos, () -> this.abortBreaking(pos));
                    this.flag3 = false;
                }

                if (this.stringTop.getValue()) {
                    this.placeString(mc.player.getBlockPos().up(2));
                }

                if (this.stringMiddle.getValue()) {
                    this.placeString(mc.player.getBlockPos().up());
                }

                if (this.stringBottom.getValue()) {
                    this.placeString(mc.player.getBlockPos());
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag3 = false;
    }
}
