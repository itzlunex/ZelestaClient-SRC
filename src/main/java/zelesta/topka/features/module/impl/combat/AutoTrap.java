package zelesta.topka.features.module.impl.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Direction.Type;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BlockListSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.impl.combat.aura.AuraModule;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.combat.ExplosionUtil;

@ModuleInfo(
    name = "AutoTrap",
    desc = "Traps targets in blocks",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoTrap extends AuraModule {
    private static final double DOUBLE_VALUE_24 = 1.0E-7;
    public final BlockListSetting blocks = new BlockListSetting(this, "Blocks");
    public final ModeSetting trapMode = new ModeSetting(this, "Trap mode", "Cage", "Box", "Head", "Legs");
    public final ModeSetting placeOrder = new ModeSetting(this, "Place order", "Furthest", "Closest");
    public final BooleanSetting antiDig = new BooleanSetting(this, "Anti dig", true);

    public AutoTrap() {
        this.blocks.addId("minecraft:obsidian");
    }

    public static AutoTrap get() {
        return Modules.get(AutoTrap.class);
    }

    @Subscribe
    public void onMotion(MotionEvent motionEvent) {
        if (this.consumeUrgentChange()) {
            this.updatePlacement(false);
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        this.trackPacket(packetEvent);
    }

    @Override
    public boolean usable(ItemStack stackInHand) {
        return !stackInHand.isEmpty() && stackInHand.getItem() instanceof BlockItem blockItem && this.blocks.resolveBlocks().contains(blockItem.getBlock());
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetPlacement();
    }

    @Override
    public List<BlockPos> plannedCells() {
        PlayerEntity player = mc.world.getPlayers().stream().filter(this::validTarget).min(this.byView()).orElse(null);
        if (player == null) {
            return List.of();
        } else {
            Box box = player.getBoundingBox();
            double d0 = player.isOnGround() ? box.maxY : Math.max(box.minY + 1.0E-7, box.maxY - 0.5);
            int i = MathHelper.floor(box.minY + 1.0E-7);
            int j = MathHelper.floor(d0 - 1.0E-7);
            double d1 = player.getY() - player.lastY;
            int k = !player.isOnGround() && d1 < -0.05 ? Math.min(i, MathHelper.floor(box.minY + d1 + 1.0E-7)) : i;
            boolean flag = this.trapMode.is("Cage");
            boolean antiDig = this.antiDig.getValue();
            boolean flag2 = player.handSwinging && player.getPitch() > 45.0F;
            LinkedHashSet<BlockPos> linkedHashSet = new LinkedHashSet<>();
            LinkedHashSet linkedHashSet2 = new LinkedHashSet();
            LinkedHashSet linkedHashSet3 = new LinkedHashSet();
            int l = MathHelper.floor(box.minX + 1.0E-7);
            int i1 = MathHelper.floor(box.maxX - 1.0E-7);
            int j1 = MathHelper.floor(box.minZ + 1.0E-7);
            int k1 = MathHelper.floor(box.maxZ - 1.0E-7);

            for (int l1 = l; l1 <= i1; l1++) {
                for (int i2 = j1; i2 <= k1; i2++) {
                    for (int j2 = i; j2 <= j; j2++) {
                        linkedHashSet.add(new BlockPos(l1, j2, i2));
                    }

                    if (flag || antiDig) {
                        BlockPos pos = new BlockPos(l1, i - 1, i2);
                        linkedHashSet2.add(pos);
                        if (k < i) {
                            linkedHashSet2.add(new BlockPos(l1, k - 1, i2));
                        }

                        if (antiDig && (flag2 || this.isBeingMinedByOther(pos))) {
                            linkedHashSet3.add(pos.down());
                        }
                    }
                }
            }

            LinkedHashSet linkedHashSet4 = new LinkedHashSet();

            for (BlockPos pos : linkedHashSet) {
                if (pos.getY() == j && !this.trapMode.is("Legs")) {
                    linkedHashSet4.add(pos.up());
                }

                if ((!this.trapMode.is("Head") || pos.getY() >= j) && (!this.trapMode.is("Legs") || pos.getY() <= i)) {
                    for (Direction direction : Type.HORIZONTAL) {
                        BlockPos pos2 = pos.offset(direction);
                        if (!linkedHashSet.contains(pos2)) {
                            linkedHashSet4.add(pos2);
                        }
                    }
                }
            }

            Comparator<BlockPos> comparator = Comparator.comparingDouble(pos -> mc.player.getEyePos().squaredDistanceTo(pos.toCenterPos()));
            if (this.placeOrder.is("Furthest")) {
                comparator = comparator.reversed();
            }

            LinkedHashSet linkedHashSet5 = new LinkedHashSet<>(this.recentPlacedPositions());
            LinkedHashSet linkedHashSet6 = new LinkedHashSet();

            for (Object obj3 : linkedHashSet2.stream().sorted(comparator).toList()) {
                this.addSupportPath((BlockPos)obj3, linkedHashSet, linkedHashSet6, linkedHashSet5);
            }

            for (Object obj4 : linkedHashSet3.stream().sorted(comparator).toList()) {
                this.addSupportPath((BlockPos)obj4, linkedHashSet, linkedHashSet6, linkedHashSet5);
            }

            for (Object obj5 : linkedHashSet4.stream().sorted(comparator).toList()) {
                this.addSupportPath((BlockPos)obj5, linkedHashSet, linkedHashSet6, linkedHashSet5);
            }

            return new ArrayList<>(linkedHashSet6);
        }
    }

    @Override
    public boolean canBreakCrystal(EndCrystalEntity endCrystalEntity) {
        double d0 = (double)ExplosionUtil.damage(endCrystalEntity.getEntityPos(), 6.0F, mc.player, null);
        return d0 + 4.0 < (double)(mc.player.getHealth() + mc.player.getAbsorptionAmount());
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        this.renderPlacement(renderEvent);
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        this.updatePlacement(false);
        if (this.antiDig.getValue()) {
            this.tryPrePlaceFloor(this.trapPositions());
        }
    }

    private void addSupportPath(BlockPos pos, Set<BlockPos> set, Set<BlockPos> set2, Set<BlockPos> set3) {
        if (!set2.contains(pos) && mc.world.getBlockState(pos).isReplaceable()) {
            if (!this.hasSupport(pos, set3)) {
                for (Direction direction : Direction.values()) {
                    if (direction != Direction.UP) {
                        BlockPos trapPosition = pos.offset(direction);
                        if (!set.contains(trapPosition) && mc.world.getBlockState(trapPosition).isReplaceable() && this.hasSupport(trapPosition, set3)) {
                            BlockPos cell = trapPosition.toImmutable();
                            if (set2.add(cell)) {
                                set3.add(cell);
                            }
                            break;
                        }
                    }
                }
            }

            BlockPos pos2 = pos.toImmutable();
            if (set2.add(pos2)) {
                set3.add(pos2);
            }
        }
    }

    private List<BlockPos> trapPositions() {
        if (mc.player != null && mc.world != null) {
            PlayerEntity player = mc.world.getPlayers().stream().filter(this::validTarget).min(this.byView()).orElse(null);
            if (player == null) {
                return List.of();
            } else {
                Box box = player.getBoundingBox();
                int i = MathHelper.floor(box.minY + 1.0E-7);
                int j = MathHelper.floor(box.minX + 1.0E-7);
                int k = MathHelper.floor(box.maxX - 1.0E-7);
                int l = MathHelper.floor(box.minZ + 1.0E-7);
                int i1 = MathHelper.floor(box.maxZ - 1.0E-7);
                ArrayList list = new ArrayList();

                for (int j1 = j; j1 <= k; j1++) {
                    for (int k1 = l; k1 <= i1; k1++) {
                        BlockPos pos = new BlockPos(j1, i - 1, k1);
                        if (this.miningProgressByOther(pos) >= 7) {
                            list.add(pos);
                        }
                    }
                }

                return list;
            }
        } else {
            return List.of();
        }
    }
}
