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
    private static final double DOUBLE_VALUE_25 = 1.0E-7;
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
    public void onMotion(MotionEvent motionEvent) {
        if (this.consumeUrgentChange()) {
            this.updatePlacement(AutoTrap.get().busy());
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        this.trackPacket(packetEvent);
    }

    @Override
    public boolean usable(ItemStack stackInHand) {
        return stackInHand.isOf(Items.COBWEB);
    }

    @Override
    public boolean showRange() {
        return false;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetPlacement();
    }

    @Override
    public List<BlockPos> plannedCells() {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        if (this.targetMode.is("All")) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (this.validTarget(player)) {
                    this.collectWebPositions(linkedHashSet, player);
                }
            }
        } else {
            PlayerEntity target = this.findTarget();
            if (target != null) {
                this.collectWebPositions(linkedHashSet, target);
            }
        }

        return List.copyOf(linkedHashSet);
    }

    @Override
    public Hand placementHand() {
        return this.handToUse.is("Off hand") ? Hand.OFF_HAND : Hand.MAIN_HAND;
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        this.renderPlacement(renderEvent);
    }

    @Subscribe(
        priority = -250
    )
    public void onUpdate(UpdateEvent updateEvent) {
        this.updatePlacement(AutoTrap.get().busy());
    }

    private void collectWebPositions(Set<BlockPos> set, PlayerEntity player) {
        Box box = player.getBoundingBox();
        BlockPos pos = new BlockPos(
            MathHelper.floor(player.getX()), MathHelper.floor(box.minY + 1.0E-7), MathHelper.floor(player.getZ())
        );
        BlockPos pos2 = pos.down();
        double d0 = player.getY() - player.lastY;
        boolean flag = !player.isOnGround() && d0 < -0.05;
        boolean flag1 = player.handSwinging && player.getPitch() > 60.0F;
        boolean flag2 = this.antiDig.getValue()
            && (flag || flag1 || this.isBeingMinedByOther(pos2) || mc.world.getBlockState(pos2).isReplaceable());
        if (flag2) {
            if (mc.world.getBlockState(pos2).isReplaceable()) {
                this.addIfPlaceable(set, pos2);
            }

            if ((flag1 || this.isBeingMinedByOther(pos2)) && mc.world.getBlockState(pos2.down()).isReplaceable()) {
                this.addIfPlaceable(set, pos2.down());
            }
        }

        BlockPos pos3 = this.predictPosition(player);
        BlockPos pos4 = pos3.up();
        if (this.face.is("Custom")) {
            if (this.placementOptions.getValue("Legs")) {
                this.addIfPlaceable(set, pos3);
            }

            if (this.placementOptions.getValue("Head") || this.placeUpperWeb.getValue()) {
                this.addIfPlaceable(set, pos4);
            }

            for (Direction direction : Type.HORIZONTAL) {
                if (this.placementOptions.getValue("Surround")) {
                    this.addIfPlaceable(set, pos3.offset(direction));
                }

                if (this.placementOptions.getValue("Upper surround")) {
                    this.addIfPlaceable(set, pos4.offset(direction));
                }
            }
        } else {
            boolean isOf = mc.world.getBlockState(pos).isOf(Blocks.COBWEB);
            boolean isOf2 = mc.world.getBlockState(pos.up()).isOf(Blocks.COBWEB);
            if (!isOf || !this.face.is("Off") && !isOf2 || flag2) {
                if (!this.face.is("Only")) {
                    this.addIfPlaceable(set, pos3);
                }

                if (!this.face.is("Off")) {
                    this.addIfPlaceable(set, pos4);
                }
            }
        }
    }

    private void addIfPlaceable(Set<BlockPos> set, BlockPos pos) {
        BlockState blockState = mc.world.getBlockState(pos);
        if (!blockState.isOf(Blocks.COBWEB)
            && blockState.getFluidState().isEmpty()
            && blockState.isReplaceable()
            && !new Box(pos).intersects(mc.player.getBoundingBox())) {
            set.add(pos.toImmutable());
        }
    }

    private PlayerEntity findTarget() {
        if (this.prioritizeAuraTarget.getValue()) {
            PlayerEntity currentTarget = CrystalAura.get().currentTarget();
            if (currentTarget != null && this.validTarget(currentTarget)) {
                return currentTarget;
            }

            if (AttackAura.get().isEnabled() && AttackAura.target instanceof PlayerEntity player && this.validTarget(player)) {
                return player;
            }
        }

        return mc.world.getPlayers().stream().filter(this::validTarget).min(this.byView()).orElse(null);
    }

    private BlockPos predictPosition(PlayerEntity player) {
        if (!this.predictPosition.getValue()) {
            return player.getBlockPos();
        } else {
            int predictionTicks = this.predictionTicks.getValue().intValue();
            if (predictionTicks == 0) {
                predictionTicks = Math.clamp((long)Math.round(0.12857F * (float)(this.latency(mc.player) + this.latency(player)) - 7.0F), 0, 100);
            }

            Vec3d entityPos = player.getEntityPos();
            double d0 = player.getX() - player.lastX;
            double d1 = player.getY() - player.lastY;
            double d2 = player.getZ() - player.lastZ;
            double d3 = d0 + Math.copySign(0.3, d0 == 0.0 ? -1.0 : d0);
            double d4 = d2 + Math.copySign(0.3, d2 == 0.0 ? -1.0 : d2);
            boolean flag = !player.isOnGround() && d1 < -0.05;

            for (int j = 0; j < predictionTicks && (d0 != 0.0 || d2 != 0.0 || flag); j++) {
                double d5 = d0;
                double d6 = d2;
                if ((d0 != 0.0 || d2 != 0.0)
                    && (
                        !mc.world.getBlockState(BlockPos.ofFloored(entityPos.add(d3, 0.25, d4))).isReplaceable()
                            || !mc.world.getBlockState(BlockPos.ofFloored(entityPos.add(d3, 1.0, d4))).isReplaceable()
                    )) {
                    d5 = 0.0;
                    d6 = 0.0;
                }

                double d7 = 0.0;
                if (flag && mc.world.getBlockState(BlockPos.ofFloored(entityPos.add(d5, d1, d6))).isReplaceable()) {
                    d7 = d1;
                } else {
                    flag = false;
                }

                if (d5 == 0.0 && d7 == 0.0 && d6 == 0.0) {
                    break;
                }

                entityPos = entityPos.add(d5, d7, d6);
            }

            return BlockPos.ofFloored(entityPos);
        }
    }
}
