package zelesta.topka.features.module.impl.combat;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Direction.Type;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.aura.AuraModule;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "AutoWeb",
    desc = "Places webs on targets",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoWeb extends AuraModule {
    private static final double DOUBLE_VALUE = 1.0E-7;
    public final ModeSetting targetMode = new ModeSetting(this, "Target mode", "Auto", "All");
    public final ModeSetting face = new ModeSetting(this, "Face", "Off", "On", "Only", "Custom").set("On");
    public final BooleanSetting prioritizeAuraTarget = new BooleanSetting(this, "Prioritize aura target", true).setVisible(() -> this.targetMode.is("Auto"));
    public final ModeSetting handToUse = new ModeSetting(this, "Hand to use", "Main hand", "Off hand");
    public final BooleanSetting predictPosition = new BooleanSetting(this, "Predict position", true);
    public final NumberSetting predictionTicks = new NumberSetting(this, "Prediction ticks", 0.0F, 0.0F, 10.0F, 1.0F)
        .setVisible(this.predictPosition::getValue);
    public final BooleanSetting antiDig = new BooleanSetting(this, "Anti dig", true);
    public final MultiModeSetting placementOptions = new MultiModeSetting(
            this,
            "Placement options",
            new BooleanSetting("Legs", true),
            new BooleanSetting("Head", true),
            new BooleanSetting("Surround", false),
            new BooleanSetting("Upper surround", false)
        )
        .setVisible(() -> this.face.is("Custom"));
    public final BooleanSetting placeUpperWeb = new BooleanSetting(this, "Place upper web", true).setVisible(() -> this.face.is("Custom"));

    public static AutoWeb get() {
        return Modules.get(AutoWeb.class);
    }

    @Subscribe(
        priority = -250
    )
    public void onMotion(MotionEvent var1) {
        if (this.consumeUrgentChange()) {
            this.updatePlacement(AutoTrap.get().busy());
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        this.trackPacket(var1);
    }

    @Override
    public boolean usable(ItemStack var1) {
        return var1.isOf(Items.COBWEB);
    }

    @Override
    public boolean showRange() {
        return false;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.resetPlacement();
    }

    @Override
    public List<BlockPos> plannedCells() {
        LinkedHashSet linkedhashset = new LinkedHashSet();
        if (this.targetMode.is("All")) {
            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (this.validTarget(playerentity)) {
                    this.priv_kdd(linkedhashset, playerentity);
                }
            }
        } else {
            PlayerEntity playerentity1 = this.priv_hdd();
            if (playerentity1 != null) {
                this.priv_kdd(linkedhashset, playerentity1);
            }
        }

        return List.copyOf(linkedhashset);
    }

    @Override
    public Hand placementHand() {
        return this.handToUse.is("Off hand") ? Hand.OFF_HAND : Hand.MAIN_HAND;
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        this.renderPlacement(var1);
    }

    @Subscribe(
        priority = -250
    )
    public void onUpdate(UpdateEvent var1) {
        this.updatePlacement(AutoTrap.get().busy());
    }

    private void priv_kdd(Set<BlockPos> var1, PlayerEntity var2) {
        Box box = var2.getBoundingBox();
        BlockPos blockpos = new BlockPos(
            MathHelper.floor(var2.getX()), MathHelper.floor(box.minY + 1.0E-7), MathHelper.floor(var2.getZ())
        );
        BlockPos blockpos1 = blockpos.down();
        double d0 = var2.getY() - var2.lastY;
        boolean flag = !var2.isOnGround() && d0 < -0.05;
        boolean flag1 = var2.handSwinging && var2.getPitch() > 60.0F;
        boolean flag2 = this.antiDig.getValue()
            && (flag || flag1 || this.isBeingMinedByOther(blockpos1) || mc.world.getBlockState(blockpos1).isReplaceable());
        if (flag2) {
            if (mc.world.getBlockState(blockpos1).isReplaceable()) {
                this.priv_ddd(var1, blockpos1);
            }

            if ((flag1 || this.isBeingMinedByOther(blockpos1)) && mc.world.getBlockState(blockpos1.down()).isReplaceable()) {
                this.priv_ddd(var1, blockpos1.down());
            }
        }

        BlockPos blockpos2 = this.priv_qdd(var2);
        BlockPos blockpos3 = blockpos2.up();
        if (this.face.is("Custom")) {
            if (this.placementOptions.getValue("Legs")) {
                this.priv_ddd(var1, blockpos2);
            }

            if (this.placementOptions.getValue("Head") || this.placeUpperWeb.getValue()) {
                this.priv_ddd(var1, blockpos3);
            }

            for (Direction direction : Type.HORIZONTAL) {
                if (this.placementOptions.getValue("Surround")) {
                    this.priv_ddd(var1, blockpos2.offset(direction));
                }

                if (this.placementOptions.getValue("Upper surround")) {
                    this.priv_ddd(var1, blockpos3.offset(direction));
                }
            }
        } else {
            boolean flag3 = mc.world.getBlockState(blockpos).isOf(Blocks.COBWEB);
            boolean flag4 = mc.world.getBlockState(blockpos.up()).isOf(Blocks.COBWEB);
            if (!flag3 || !this.face.is("Off") && !flag4 || flag2) {
                if (!this.face.is("Only")) {
                    this.priv_ddd(var1, blockpos2);
                }

                if (!this.face.is("Off")) {
                    this.priv_ddd(var1, blockpos3);
                }
            }
        }
    }

    private void priv_ddd(Set<BlockPos> var1, BlockPos var2) {
        BlockState blockstate = mc.world.getBlockState(var2);
        if (!blockstate.isOf(Blocks.COBWEB)
            && blockstate.getFluidState().isEmpty()
            && blockstate.isReplaceable()
            && !new Box(var2).intersects(mc.player.getBoundingBox())) {
            var1.add(var2.toImmutable());
        }
    }

    private PlayerEntity priv_hdd() {
        if (this.prioritizeAuraTarget.getValue()) {
            PlayerEntity playerentity = CrystalAura.get().currentTarget();
            if (playerentity != null && this.validTarget(playerentity)) {
                return playerentity;
            }

            if (AttackAura.get().isEnabled() && AttackAura.target instanceof PlayerEntity playerentity1 && this.validTarget(playerentity1)) {
                return playerentity1;
            }
        }

        return mc.world.getPlayers().stream().filter(this::validTarget).min(this.byView()).orElse(null);
    }

    private BlockPos priv_qdd(PlayerEntity var1) {
        if (!this.predictPosition.getValue()) {
            return var1.getBlockPos();
        } else {
            int i = this.predictionTicks.getValue().intValue();
            if (i == 0) {
                i = Math.clamp((long)Math.round(0.12857F * (float)(this.latency(mc.player) + this.latency(var1)) - 7.0F), 0, 100);
            }

            Vec3d vec3d = var1.getEntityPos();
            double d0 = var1.getX() - var1.lastX;
            double d1 = var1.getY() - var1.lastY;
            double d2 = var1.getZ() - var1.lastZ;
            double d3 = d0 + Math.copySign(0.3, d0 == 0.0 ? -1.0 : d0);
            double d4 = d2 + Math.copySign(0.3, d2 == 0.0 ? -1.0 : d2);
            boolean flag = !var1.isOnGround() && d1 < -0.05;

            for (int j = 0; j < i && (d0 != 0.0 || d2 != 0.0 || flag); j++) {
                double d5 = d0;
                double d6 = d2;
                if ((d0 != 0.0 || d2 != 0.0)
                    && (
                        !mc.world.getBlockState(BlockPos.ofFloored(vec3d.add(d3, 0.25, d4))).isReplaceable()
                            || !mc.world.getBlockState(BlockPos.ofFloored(vec3d.add(d3, 1.0, d4))).isReplaceable()
                    )) {
                    d5 = 0.0;
                    d6 = 0.0;
                }

                double d7 = 0.0;
                if (flag && mc.world.getBlockState(BlockPos.ofFloored(vec3d.add(d5, d1, d6))).isReplaceable()) {
                    d7 = d1;
                } else {
                    flag = false;
                }

                if (d5 == 0.0 && d7 == 0.0 && d6 == 0.0) {
                    break;
                }

                vec3d = vec3d.add(d5, d7, d6);
            }

            return BlockPos.ofFloored(vec3d);
        }
    }
}
