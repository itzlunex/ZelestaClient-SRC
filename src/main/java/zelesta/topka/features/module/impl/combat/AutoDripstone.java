package zelesta.topka.features.module.impl.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.InteractBlockEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.other.CooldownTimer;
import zelesta.topka.other.utils.player.InventoryUtil;
import zelesta.topka.other.utils.player.PlaceFinder;

@ModuleInfo(
    name = "AutoDripstone",
    desc = "Drops dripstone trap",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoDripstone extends Module {
    private static final double DOUBLE_VALUE = 0.8;
    private static final double DOUBLE_VALUE_2 = 8.0;
    private static final double DOUBLE_VALUE_3 = 0.1;
    private static final int INT_VALUE = 4;
    private static final long LONG_VALUE = 50L;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Auto", "Instant");
    public final NumberSetting delay = new NumberSetting(this, "Delay", 0.0F, 0.0F, 15.0F, 1.0F);
    public final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true).setVisible(() -> this.mode.is("Auto"));
    public final BooleanSetting fastOpen = new BooleanSetting(this, "Fast open", true).setVisible(() -> this.mode.is("Auto"));
    public final BooleanSetting placeTrapdoor = new BooleanSetting(this, "Place trapdoor", true).setVisible(() -> this.mode.is("Auto"));
    public final BooleanSetting armAway = new BooleanSetting(this, "Arm when not below", false).setVisible(() -> this.mode.is("Auto"));
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private long longValue;
    private boolean flag;

    public static AutoDripstone get() {
        return Modules.get(AutoDripstone.class);
    }

    @Subscribe
    public void onInteractBlock(InteractBlockEvent var1) {
        if (this.mode.is("Instant") && !this.flag && var1.getHand() == Hand.MAIN_HAND && this.priv_bcu(var1.getHitResult())) {
            var1.cancel();
        }
    }

    private List<PlayerEntity> priv_vct() {
        ArrayList arraylist = new ArrayList();

        for (PlayerEntity playerentity : mc.world.getPlayers()) {
            if (playerentity != mc.player && playerentity.isAlive() && !playerentity.isSpectator() && !this.priv_pct(playerentity)) {
                arraylist.add(playerentity);
            }
        }

        return arraylist;
    }

    private void priv_aact(BlockPos var1) {
        if (this.rotate.getValue()) {
            CrystalUtil.aimAt(var1.toCenterPos());
        }
    }

    private boolean priv_nct(BlockPos var1, BlockPos var2, boolean var3) {
        int i = this.priv_jcu();
        if (i == -1) {
            return false;
        } else {
            float f = (float)mc.player.getBlockInteractionRange();
            BlockHitResult blockhitresult = PlaceFinder.find(var2, "Strict", f, f, var0 -> false);
            if (blockhitresult == null) {
                return false;
            } else {
                if (this.rotate.getValue()) {
                    CrystalUtil.aimAt(blockhitresult.getPos());
                    if (!CrystalUtil.verifySentRotation(blockhitresult)) {
                        return false;
                    }
                }

                this.priv_bbct(blockhitresult, i);
                if (var3) {
                    this.priv_yct(var1);
                }

                return true;
            }
        }
    }

    private void priv_bbct(BlockHitResult var1, int var2) {
        int i = mc.player.getInventory().getSelectedSlot();
        if (i != var2) {
            this.priv_ccu(var2);
        }

        CrystalUtil.sendSneak(true);
        InventoryUtil.sendSequencedPacket(var1xx -> new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, var1, var1xx));
        mc.player.swingHand(Hand.MAIN_HAND);
        CrystalUtil.sendSneak(false);
        if (i != var2) {
            this.priv_ccu(i);
        }
    }

    private void priv_ict() {
        PlayerListEntry playerlistentry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        this.longValue = System.currentTimeMillis() + 50L + (long)(playerlistentry == null ? 0 : Math.max(0, playerlistentry.getLatency()));
        this.cooldownTimer.reset();
    }

    private double priv_fct(BlockPos var1, List<PlayerEntity> var2) {
        Vec3d vec3d = var1.toCenterPos();
        double d0 = Double.MAX_VALUE;

        for (PlayerEntity playerentity : var2) {
            if (!(playerentity.getY() >= (double)var1.getY())) {
                d0 = Math.min(d0, Math.hypot(vec3d.x - playerentity.getX(), vec3d.z - playerentity.getZ()));
            }
        }

        return d0;
    }

    private boolean priv_gct(BlockPos var1) {
        BlockState blockstate = mc.world.getBlockState(var1);
        if (blockstate.getBlock() instanceof TrapdoorBlock && blockstate.get(TrapdoorBlock.HALF) == BlockHalf.BOTTOM) {
            BlockState blockstate1 = mc.world.getBlockState(var1.down());
            return blockstate1.isAir() || blockstate1.isOf(Blocks.POINTED_DRIPSTONE);
        } else {
            return false;
        }
    }

    private void priv_yct(BlockPos var1) {
        this.priv_acu(var1);
        if (this.fastOpen.getValue()) {
            this.priv_acu(var1);
        }
    }

    private BlockHitResult priv_mct(BlockPos var1, double var2) {
        Vec3d vec3d = mc.player.getEyePos();
        BlockHitResult blockhitresult = null;
        double d0 = Double.MAX_VALUE;

        for (Direction direction : Direction.Type.HORIZONTAL) {
            BlockPos blockpos = var1.offset(direction);
            Direction direction1 = direction.getOpposite();
            if (mc.world.getBlockState(blockpos).isSideSolidFullSquare(mc.world, blockpos, direction1)) {
                Vec3d vec3d1 = CrystalUtil.faceCenter(blockpos, direction1);
                Vec3d vec3d2 = new Vec3d(vec3d1.x, (double)var1.getY() + 0.25, vec3d1.z);
                double d1 = vec3d.distanceTo(vec3d2);
                if (!(d1 > var2) && !(d1 >= d0)) {
                    BlockHitResult blockhitresult1 = mc.world
                        .raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
                    if (blockhitresult1.getType() == Type.BLOCK && blockhitresult1.getBlockPos().equals(blockpos)) {
                        d0 = d1;
                        blockhitresult = new BlockHitResult(vec3d2, direction1, blockpos, false);
                    }
                }
            }
        }

        return blockhitresult;
    }

    private boolean priv_pct(PlayerEntity var1) {
        return Client.get().friendManager().isFriend(var1.getName().getString());
    }

    private void priv_ccu(int var1) {
        mc.player.getInventory().setSelectedSlot(var1);
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
    }

    private boolean priv_wct(List<PlayerEntity> var1) {
        int i = this.priv_hcu();
        if (i == -1) {
            return false;
        } else {
            double d0 = mc.player.getBlockInteractionRange();

            for (PlayerEntity playerentity : var1) {
                if (!(Math.hypot(playerentity.getX() - playerentity.lastX, playerentity.getZ() - playerentity.lastZ) > 0.1)) {
                    BlockHitResult blockhitresult = this.priv_lct(playerentity, d0);
                    if (blockhitresult != null) {
                        if (this.rotate.getValue()) {
                            CrystalUtil.aimAt(blockhitresult.getPos());
                            if (!CrystalUtil.verifySentRotation(blockhitresult)) {
                                return false;
                            }
                        }

                        this.priv_bbct(blockhitresult, i);
                        return true;
                    }
                }
            }

            return false;
        }
    }

    private BlockPos priv_oct(List<PlayerEntity> var1) {
        double d0 = mc.player.getBlockInteractionRange();
        int i = (int)Math.ceil(d0);
        BlockPos blockpos = mc.player.getBlockPos();
        Vec3d vec3d = mc.player.getEyePos();
        BlockPos blockpos1 = null;
        double d1 = this.armAway.getValue() ? 8.0 : 0.8;

        for (int j = -i; j <= i; j++) {
            for (int k = -i; k <= i; k++) {
                for (int l = -i; l <= i; l++) {
                    BlockPos blockpos2 = blockpos.add(j, k, l);
                    if (this.priv_gct(blockpos2) && !(vec3d.distanceTo(blockpos2.toCenterPos()) > d0)) {
                        double d2 = this.priv_fct(blockpos2, var1);
                        if (d2 < d1) {
                            d1 = d2;
                            blockpos1 = blockpos2;
                        }
                    }
                }
            }
        }

        return blockpos1;
    }

    private int priv_hcu() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof BlockItem blockitem
                && blockitem.getBlock() instanceof TrapdoorBlock
                && blockitem.getBlock() != Blocks.IRON_TRAPDOOR) {
                return i;
            }
        }

        return -1;
    }

    private void priv_tcu(BlockHitResult var1, int var2) {
        int i = mc.player.getInventory().getSelectedSlot();
        if (i != var2) {
            this.priv_ccu(var2);
        }

        if (mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, var1).isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        if (i != var2) {
            this.priv_ccu(i);
        }
    }

    private boolean priv_bcu(BlockHitResult var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && !mc.player.isSpectator()) {
            BlockPos blockpos = var1.getBlockPos();
            BlockState blockstate = mc.world.getBlockState(blockpos);
            if (blockstate.getBlock() instanceof TrapdoorBlock && !(Boolean)blockstate.get(TrapdoorBlock.OPEN)) {
                BlockPos blockpos1 = blockpos.down();
                Direction direction = (Direction)blockstate.get(TrapdoorBlock.FACING);
                BlockPos blockpos2 = blockpos1.offset(direction.getOpposite());
                if (mc.world.getBlockState(blockpos1).isReplaceable() && !mc.world.getBlockState(blockpos2).isReplaceable()) {
                    int i = this.priv_jcu();
                    if (i != -1 && this.cooldownTimer.finished((double)this.priv_ect())) {
                        Vec3d vec3d = new Vec3d(
                            (double)blockpos2.getX() + 0.5 + (double)direction.getOffsetX() * 0.5,
                            (double)blockpos2.getY() + 0.5,
                            (double)blockpos2.getZ() + 0.5 + (double)direction.getOffsetZ() * 0.5
                        );
                        double d0 = mc.player.getBlockInteractionRange();
                        if (mc.player.getEyePos().squaredDistanceTo(vec3d) > d0 * d0) {
                            return false;
                        } else {
                            this.cooldownTimer.reset();
                            this.flag = true;

                            try {
                                this.priv_tcu(new BlockHitResult(vec3d, direction, blockpos2, false), i);
                            } finally {
                                this.flag = false;
                            }

                            return true;
                        }
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private BlockHitResult priv_lct(PlayerEntity var1, double var2) {
        BlockPos blockpos = BlockPos.ofFloored(var1.getX(), var1.getEyeY(), var1.getZ());
        BlockHitResult blockhitresult = null;

        for (int i = 1; i <= 4; i++) {
            BlockPos blockpos1 = blockpos.up(i);
            if (!mc.world.getBlockState(blockpos1).isReplaceable()) {
                break;
            }

            if (i >= 2) {
                BlockHitResult blockhitresult1 = this.priv_mct(blockpos1, var2);
                if (blockhitresult1 != null) {
                    blockhitresult = blockhitresult1;
                }
            }
        }

        return blockhitresult;
    }

    private int priv_jcu() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.POINTED_DRIPSTONE)) {
                return i;
            }
        }

        return -1;
    }

    private void priv_acu(BlockPos var1) {
        double d0 = 0.5 + ThreadLocalRandom.current().nextDouble() * 0.1;
        Vec3d vec3d = new Vec3d((double)var1.getX() + d0, (double)var1.getY(), (double)var1.getZ() + d0);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(vec3d, Direction.DOWN, var1, false));
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private boolean priv_uct(BlockPos var1, boolean var2) {
        BlockPos blockpos = var1.down();
        boolean flagx = mc.world.getBlockState(blockpos).isOf(Blocks.POINTED_DRIPSTONE);
        if ((Boolean)mc.world.getBlockState(var1).get(TrapdoorBlock.OPEN)) {
            if (!flagx && this.priv_jcu() != -1) {
                this.priv_aact(var1);
                this.priv_acu(var1);
                return true;
            } else {
                return false;
            }
        } else if (flagx) {
            if (!var2) {
                return false;
            } else {
                this.priv_aact(var1);
                this.priv_yct(var1);
                return true;
            }
        } else {
            return this.priv_nct(var1, blockpos, var2);
        }
    }

    private long priv_ect() {
        return (long)Math.round(this.delay.getValue()) * 50L;
    }

    @Subscribe
    public void onInstantTick(TickEvent var1) {
        if (this.mode.is("Instant")
            && mc.player != null
            && mc.world != null
            && mc.currentScreen == null
            && mc.options.useKey.isPressed()
            && mc.crosshairTarget instanceof BlockHitResult blockhitresult) {
            this.priv_bcu(blockhitresult);
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (this.mode.is("Auto")
            && mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && this.cooldownTimer.finished((double)this.priv_ect())
            && System.currentTimeMillis() >= this.longValue) {
            List list = this.priv_vct();
            if (!list.isEmpty()) {
                BlockPos blockpos = this.priv_oct(list);
                boolean flagx = blockpos == null
                    ? this.placeTrapdoor.getValue() && this.priv_wct(list)
                    : this.priv_uct(blockpos, this.priv_fct(blockpos, list) < 0.8);
                if (flagx) {
                    this.priv_ict();
                }
            }
        }
    }
}
