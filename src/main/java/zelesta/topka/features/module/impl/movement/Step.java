package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.Direction.Type;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "Step",
    desc = "Step up full blocks",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Step extends Module {
    private static final double DOUBLE_VALUE = 0.6;
    private static final double DOUBLE_VALUE_2 = -3.0;
    private final NumberSetting height = new NumberSetting(this, "Height", 1.0F, 0.6F, 2.5F, 0.1F);
    private final BooleanSetting reverseStep = new BooleanSetting(this, "Reverse step", false);
    private final BooleanSetting stopInHoles = new BooleanSetting(this, "Stop in holes", false);
    private final BooleanSetting pauseInLiquids = new BooleanSetting(this, "Pause in liquids", true);
    private boolean flag;

    private void priv_gfu(double var1) {
        EntityAttributeInstance entityattributeinstance = mc.player == null ? null : mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (entityattributeinstance != null && entityattributeinstance.getBaseValue() != var1) {
            entityattributeinstance.setBaseValue(var1);
        }
    }

    private boolean priv_ffu() {
        BlockPos blockpos = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() - 0.5, mc.player.getZ());
        if (!mc.world.getBlockState(blockpos).isAir()) {
            return false;
        } else {
            for (Direction direction : Type.HORIZONTAL) {
                if (mc.world.getBlockState(blockpos.offset(direction)).isAir()) {
                    return false;
                }
            }

            return true;
        }
    }

    private boolean priv_pfu(double var1) {
        return !mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0.0, -var1, 0.0).stretch(0.0, var1, 0.0));
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            boolean flagx = this.pauseInLiquids.getValue() && (mc.player.isTouchingWater() || mc.player.isInLava());
            boolean flag1 = !flagx && !mc.player.isSneaking() && !mc.player.isGliding() && !mc.player.getAbilities().flying;
            this.priv_gfu(flag1 ? (double)this.height.getValue().floatValue() : 0.6);
            if (flag1 && this.stopInHoles.getValue() && mc.player.isOnGround() && this.priv_ffu()) {
                Vec3d vec3d = mc.player.getVelocity();
                mc.player.setVelocity(0.0, vec3d.y, 0.0);
            }

            if (flag1
                && this.reverseStep.getValue()
                && this.flag
                && !mc.player.isOnGround()
                && mc.player.getVelocity().y <= 0.0
                && !mc.options.jumpKey.isPressed()
                && this.priv_pfu((double)this.height.getValue().floatValue())) {
                Vec3d vec3d1 = mc.player.getVelocity();
                mc.player.setVelocity(vec3d1.x, -3.0, vec3d1.z);
            }

            this.flag = mc.player.isOnGround();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_gfu(0.6);
        this.flag = false;
    }
}
