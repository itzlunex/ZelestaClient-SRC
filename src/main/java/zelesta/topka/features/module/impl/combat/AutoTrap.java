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
    private static final double DOUBLE_VALUE = 1.0E-7;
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
    public void onMotion(MotionEvent var1) {
        if (this.consumeUrgentChange()) {
            this.updatePlacement(false);
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        this.trackPacket(var1);
    }

    @Override
    public boolean usable(ItemStack var1) {
        return !var1.isEmpty() && var1.getItem() instanceof BlockItem blockitem && this.blocks.resolveBlocks().contains(blockitem.getBlock());
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.resetPlacement();
    }

    @Override
    public List<BlockPos> plannedCells() {
        PlayerEntity playerentity = mc.world.getPlayers().stream().filter(this::validTarget).min(this.byView()).orElse(null);
        if (playerentity == null) {
            return List.of();
        } else {
            Box box = playerentity.getBoundingBox();
            double d0 = playerentity.isOnGround() ? box.maxY : Math.max(box.minY + 1.0E-7, box.maxY - 0.5);
            int i = MathHelper.floor(box.minY + 1.0E-7);
            int j = MathHelper.floor(d0 - 1.0E-7);
            double d1 = playerentity.getY() - playerentity.lastY;
            int k = !playerentity.isOnGround() && d1 < -0.05 ? Math.min(i, MathHelper.floor(box.minY + d1 + 1.0E-7)) : i;
            boolean flag = this.trapMode.is("Cage");
            boolean flag1 = this.antiDig.getValue();
            boolean flag2 = playerentity.handSwinging && playerentity.getPitch() > 45.0F;
            LinkedHashSet<BlockPos> linkedhashset = new LinkedHashSet<>();
            LinkedHashSet linkedhashset1 = new LinkedHashSet();
            LinkedHashSet linkedhashset2 = new LinkedHashSet();
            int l = MathHelper.floor(box.minX + 1.0E-7);
            int i1 = MathHelper.floor(box.maxX - 1.0E-7);
            int j1 = MathHelper.floor(box.minZ + 1.0E-7);
            int k1 = MathHelper.floor(box.maxZ - 1.0E-7);

            for (int l1 = l; l1 <= i1; l1++) {
                for (int i2 = j1; i2 <= k1; i2++) {
                    for (int j2 = i; j2 <= j; j2++) {
                        linkedhashset.add(new BlockPos(l1, j2, i2));
                    }

                    if (flag || flag1) {
                        BlockPos blockpos1 = new BlockPos(l1, i - 1, i2);
                        linkedhashset1.add(blockpos1);
                        if (k < i) {
                            linkedhashset1.add(new BlockPos(l1, k - 1, i2));
                        }

                        if (flag1 && (flag2 || this.isBeingMinedByOther(blockpos1))) {
                            linkedhashset2.add(blockpos1.down());
                        }
                    }
                }
            }

            LinkedHashSet linkedhashset3 = new LinkedHashSet();

            for (BlockPos blockpos2 : linkedhashset) {
                if (blockpos2.getY() == j && !this.trapMode.is("Legs")) {
                    linkedhashset3.add(blockpos2.up());
                }

                if ((!this.trapMode.is("Head") || blockpos2.getY() >= j) && (!this.trapMode.is("Legs") || blockpos2.getY() <= i)) {
                    for (Direction direction : Type.HORIZONTAL) {
                        BlockPos blockpos = blockpos2.offset(direction);
                        if (!linkedhashset.contains(blockpos)) {
                            linkedhashset3.add(blockpos);
                        }
                    }
                }
            }

            Comparator<BlockPos> comparator = Comparator.comparingDouble(var0 -> mc.player.getEyePos().squaredDistanceTo(var0.toCenterPos()));
            if (this.placeOrder.is("Furthest")) {
                comparator = comparator.reversed();
            }

            LinkedHashSet linkedhashset4 = new LinkedHashSet<>(this.recentPlacedPositions());
            LinkedHashSet linkedhashset5 = new LinkedHashSet();

            for (Object obj3 : linkedhashset1.stream().sorted(comparator).toList()) {
                this.priv_cdd((BlockPos)obj3, linkedhashset, linkedhashset5, linkedhashset4);
            }

            for (Object obj4 : linkedhashset2.stream().sorted(comparator).toList()) {
                this.priv_cdd((BlockPos)obj4, linkedhashset, linkedhashset5, linkedhashset4);
            }

            for (Object obj5 : linkedhashset3.stream().sorted(comparator).toList()) {
                this.priv_cdd((BlockPos)obj5, linkedhashset, linkedhashset5, linkedhashset4);
            }

            return new ArrayList<>(linkedhashset5);
        }
    }

    @Override
    public boolean canBreakCrystal(EndCrystalEntity var1) {
        double d0 = (double)ExplosionUtil.damage(var1.getEntityPos(), 6.0F, mc.player, null);
        return d0 + 4.0 < (double)(mc.player.getHealth() + mc.player.getAbsorptionAmount());
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        this.renderPlacement(var1);
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        this.updatePlacement(false);
        if (this.antiDig.getValue()) {
            this.tryPrePlaceFloor(this.priv_tdd());
        }
    }

    private void priv_cdd(BlockPos var1, Set<BlockPos> var2, Set<BlockPos> var3, Set<BlockPos> var4) {
        if (!var3.contains(var1) && mc.world.getBlockState(var1).isReplaceable()) {
            if (!this.hasSupport(var1, var4)) {
                for (Direction direction : Direction.values()) {
                    if (direction != Direction.UP) {
                        BlockPos blockpos = var1.offset(direction);
                        if (!var2.contains(blockpos) && mc.world.getBlockState(blockpos).isReplaceable() && this.hasSupport(blockpos, var4)) {
                            BlockPos blockpos1 = blockpos.toImmutable();
                            if (var3.add(blockpos1)) {
                                var4.add(blockpos1);
                            }
                            break;
                        }
                    }
                }
            }

            BlockPos blockpos2 = var1.toImmutable();
            if (var3.add(blockpos2)) {
                var4.add(blockpos2);
            }
        }
    }

    private List<BlockPos> priv_tdd() {
        if (mc.player != null && mc.world != null) {
            PlayerEntity playerentity = mc.world.getPlayers().stream().filter(this::validTarget).min(this.byView()).orElse(null);
            if (playerentity == null) {
                return List.of();
            } else {
                Box box = playerentity.getBoundingBox();
                int i = MathHelper.floor(box.minY + 1.0E-7);
                int j = MathHelper.floor(box.minX + 1.0E-7);
                int k = MathHelper.floor(box.maxX - 1.0E-7);
                int l = MathHelper.floor(box.minZ + 1.0E-7);
                int i1 = MathHelper.floor(box.maxZ - 1.0E-7);
                ArrayList arraylist = new ArrayList();

                for (int j1 = j; j1 <= k; j1++) {
                    for (int k1 = l; k1 <= i1; k1++) {
                        BlockPos blockpos = new BlockPos(j1, i - 1, k1);
                        if (this.miningProgressByOther(blockpos) >= 7) {
                            arraylist.add(blockpos);
                        }
                    }
                }

                return arraylist;
            }
        } else {
            return List.of();
        }
    }
}
