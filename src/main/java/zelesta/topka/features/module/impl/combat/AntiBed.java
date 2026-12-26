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
    private boolean flag;

    public static AntiBed get() {
        return Modules.get(AntiBed.class);
    }

    private void priv_zcj(BlockPos var1, Runnable var2) {
        Vec3d vec3d = Vec3d.ofCenter(var1);
        Vec3d vec3d1 = vec3d.subtract(mc.player.getEyePos());
        float f = (float)Math.toDegrees(Math.atan2(vec3d1.z, vec3d1.x)) - 90.0F;
        float f1 = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(vec3d1.y, Math.hypot(vec3d1.x, vec3d1.z))), -90.0, 90.0);
        RotationComponent.update(new Rotation(MathHelper.wrapDegrees(f), f1), 180.0F, 180.0F, 0, 3);
        var2.run();
    }

    private int priv_xcj() {
        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (!itemstack.isEmpty() && itemstack.isOf(Items.STRING)) {
                return i;
            }
        }

        return -1;
    }

    private void priv_ecj(BlockPos var1) {
        InventoryUtil.sendSequencedPacket(var1xx -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, var1, Direction.UP, var1xx));
        InventoryUtil.sendSequencedPacket(var1xx -> new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, var1, Direction.UP, var1xx));
    }

    private void priv_icj(BlockPos var1) {
        mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, var1, Direction.UP));
        mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    private void priv_scj(BlockPos var1) {
        if (mc.world.getBlockState(var1).getBlock().asItem() != Items.STRING) {
            int i = this.priv_xcj();
            if (i != -1) {
                BlockHitResult blockhitresult = CrystalUtil.buildPlacementHit(var1);
                if (blockhitresult != null) {
                    CrystalUtil.place(blockhitresult, i, true);
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean flagx = true;

            for (Direction direction : Type.HORIZONTAL) {
                if (mc.world.getBlockState(mc.player.getBlockPos().offset(direction)).isReplaceable()) {
                    flagx = false;
                    break;
                }
            }

            if (!this.onlyInHole.getValue() || flagx) {
                BlockPos blockpos = mc.player.getBlockPos().up();
                boolean flag1 = mc.world.getBlockState(blockpos).getBlock() instanceof BedBlock;
                if (flag1 && !this.flag) {
                    this.priv_zcj(blockpos, () -> this.priv_ecj(blockpos));
                    this.flag = true;
                } else if (!flag1 && this.flag) {
                    this.priv_zcj(blockpos, () -> this.priv_icj(blockpos));
                    this.flag = false;
                }

                if (this.stringTop.getValue()) {
                    this.priv_scj(mc.player.getBlockPos().up(2));
                }

                if (this.stringMiddle.getValue()) {
                    this.priv_scj(mc.player.getBlockPos().up());
                }

                if (this.stringBottom.getValue()) {
                    this.priv_scj(mc.player.getBlockPos());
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
