package zelesta.topka.features.module.impl.combat;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.util.BufferAllocator;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.combat.CrystalUtil;
import zelesta.topka.other.utils.combat.ExplosionUtil;
import zelesta.topka.other.utils.render.BoxPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Anti Anchor",
    desc = "Blocks enemy anchors",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AntiAnchor extends Module {
    private final InteractionSettings interactionSettings = new InteractionSettings(this);
    private final ModeSetting anchors = new ModeSetting(this, "Anchors", "All", "Enemy", "Own");
    private final BooleanSetting chargedOnly = new BooleanSetting(this, "Charged only", false);
    private final NumberSetting shieldDelayMs = new NumberSetting(this, "Shield delay (ms)", 0.0F, 0.0F, 500.0F, 25.0F);
    private long longValue;
    private final NumberSetting scanRange = new NumberSetting(this, "Scan range", 6.0F, 3.0F, 10.0F, 0.5F);
    private final NumberSetting minDamage = new NumberSetting(this, "Min damage", 2.0F, 0.0F, 20.0F, 0.5F);
    private final ModeSetting block = new ModeSetting(this, "Block", "Auto", "Obsidian", "Glowstone");
    private final NumberSetting ownAnchorBlocks = new NumberSetting(this, "Own anchor blocks", 2.0F, 1.0F, 4.0F, 1.0F);
    private final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true);
    private final BooleanSetting swing = new BooleanSetting(this, "Swing", true);
    private final BooleanSetting render = new BooleanSetting(this, "Render", true);
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);
    private final Set<BlockPos> set = ConcurrentHashMap.newKeySet();
    private final Map<BlockPos, Integer> map = new ConcurrentHashMap<>();
    private BlockPos blockPos;
    private BlockPos blockPos2;

    public static AntiAnchor get() {
        return Modules.get(AntiAnchor.class);
    }

    public void shieldNow(BlockPos var1, Vec3d var2) {
        if (this.isEnabled()
            && !this.interactionSettings.singleAction()
            && !AutoTotem.get().isSwapping()
            && this.priv_bbci()
            && this.priv_acj(var1, this.priv_bcj(var1))) {
            int i = this.rotate.getValue() ? 1 : this.ownAnchorBlocks.getValue().intValue();

            for (int j = 0; j < i; j++) {
                BlockHitResult blockhitresult = this.priv_yci(var1, var2);
                int k = this.priv_tcj(true);
                if (blockhitresult == null || k == -1) {
                    return;
                }

                if (this.rotate.getValue() && !CrystalUtil.aimInTick(blockhitresult)) {
                    return;
                }

                if (!this.priv_nci(var1, blockhitresult, k) || !this.priv_bbci()) {
                    return;
                }
            }
        }
    }

    public boolean isShielding() {
        return this.isEnabled() && this.blockPos != null;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null
            && var1.isSend()
            && var1.getPacket() instanceof PlayerInteractBlockC2SPacket playerinteractblockc2spacket
            && mc.player.getStackInHand(playerinteractblockc2spacket.getHand()).isOf(Items.RESPAWN_ANCHOR)) {
            BlockHitResult blockhitresult = playerinteractblockc2spacket.getBlockHitResult();
            this.set.add(blockhitresult.getBlockPos().offset(blockhitresult.getSide()).toImmutable());
        }
    }

    private boolean priv_nci(BlockPos var1, BlockHitResult var2, int var3) {
        if (!CrystalUtil.place(var2, var3, this.swing.getValue())) {
            return false;
        } else {
            if (var1 != null) {
                this.map.merge(var1, 1, Integer::sum);
            }

            this.longValue = System.currentTimeMillis();
            this.blockPos2 = var2.getBlockPos().offset(var2.getSide());
            return true;
        }
    }

    private BlockPos priv_ccj() {
        int i = (int)Math.ceil((double)this.scanRange.getValue().floatValue());
        double d0 = (double)(this.scanRange.getValue() * this.scanRange.getValue());
        Vec3d vec3d = mc.player.getBoundingBox().getCenter();
        BlockPos blockpos = null;
        float f = Math.max(this.minDamage.getValue(), 0.01F);

        for (BlockPos blockpos1 : BlockPos.iterateOutwards(mc.player.getBlockPos(), i, i, i)) {
            if (mc.world.getBlockState(blockpos1).isOf(Blocks.RESPAWN_ANCHOR)) {
                Vec3d vec3d1 = blockpos1.toCenterPos();
                if (!(vec3d1.squaredDistanceTo(vec3d) > d0)) {
                    BlockPos blockpos2 = blockpos1.toImmutable();
                    if (!AnchorMacro.get().isShieldingAnchor(blockpos2)) {
                        boolean flag = this.priv_bcj(blockpos2);
                        if (this.priv_acj(blockpos2, flag) && (!flag || this.map.getOrDefault(blockpos2, 0) < this.ownAnchorBlocks.getValue().intValue())) {
                            float f1 = ExplosionUtil.damage(vec3d1, 5.0F, mc.player, blockpos2);
                            if (!(f1 < f)) {
                                f = f1;
                                blockpos = blockpos2;
                            }
                        }
                    }
                }
            }
        }

        return blockpos;
    }

    private boolean priv_acj(BlockPos var1, boolean var2) {
        if (var2 ? !this.anchors.is("Enemy") : !this.anchors.is("Own")) {
            BlockState blockstate = mc.world.getBlockState(var1);
            return blockstate.isOf(Blocks.RESPAWN_ANCHOR)
                && (!this.chargedOnly.getValue() || (Integer)blockstate.get(RespawnAnchorBlock.CHARGES) > 0);
        } else {
            return false;
        }
    }

    private Vec3d priv_aaci(BlockPos var1) {
        BlockHitResult blockhitresult = CrystalUtil.buildInteractHit(var1);
        return blockhitresult != null ? blockhitresult.getPos() : var1.toCenterPos().add(0.0, 0.5, 0.0);
    }

    private boolean priv_bcj(BlockPos var1) {
        return AutoAnchor.get().owns(var1) || this.set.contains(var1);
    }

    private boolean priv_bbci() {
        return System.currentTimeMillis() - this.longValue >= this.interactionSettings.delay(this.shieldDelayMs.getValue().longValue());
    }

    private BlockHitResult priv_yci(BlockPos var1, Vec3d var2) {
        if (this.map.getOrDefault(var1, 0) >= this.ownAnchorBlocks.getValue().intValue()) {
            return null;
        } else {
            float f = ExplosionUtil.damage(var1.toCenterPos(), 5.0F, mc.player, var1);
            if (f < Math.max(this.minDamage.getValue(), 0.01F)) {
                return null;
            } else {
                Vec3d vec3d = mc.player.getEyePos();
                return CrystalUtil.blastShieldHit(var1, var2xx -> new Box(var2xx).raycast(vec3d, var2).isEmpty());
            }
        }
    }

    private int priv_tcj(boolean var1) {
        int i = CrystalUtil.findHotbarSlot(Items.OBSIDIAN, Items.CRYING_OBSIDIAN);
        int j = mc.player.getInventory().getSelectedSlot();
        boolean flag = mc.player.getInventory().getStack(j).isOf(Items.GLOWSTONE);
        int k = flag ? j : CrystalUtil.findHotbarSlot(Items.GLOWSTONE);
        if (this.block.is("Obsidian")) {
            return i;
        } else if (this.block.is("Glowstone")) {
            return k;
        } else if (!var1 && !flag) {
            return i != -1 ? i : k;
        } else {
            return k != -1 ? k : i;
        }
    }

    private void priv_jcj() {
        this.blockPos = null;
        this.blockPos2 = null;
        this.longValue = 0L;
        this.set.clear();
        this.map.clear();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_jcj();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (this.render.getValue() && this.blockPos2 != null) {
            BoxPipeline.draw(var1, this.bufferAllocator, new Box(this.blockPos2), ColorUtil.getClientColor1(1), true, true, true, 0.45F, 1.8F, 40, 180);
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        this.blockPos = null;
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            this.set.removeIf(var0 -> !mc.world.getBlockState(var0).isOf(Blocks.RESPAWN_ANCHOR));
            this.map.keySet().removeIf(var0 -> !mc.world.getBlockState(var0).isOf(Blocks.RESPAWN_ANCHOR));
            if (ExplosionUtil.anchorsExplode(mc.player.getBlockPos())
                && !AutoTotem.get().isSwapping()
                && mc.currentScreen == null
                && mc.player.isAlive()
                && !mc.player.isSpectator()
                && this.priv_bbci()) {
                BlockPos blockpos = this.priv_ccj();
                if (blockpos != null) {
                    boolean flag = this.priv_bcj(blockpos);
                    int i = this.priv_tcj(flag);
                    if (i != -1) {
                        BlockHitResult blockhitresult = flag
                            ? this.priv_yci(blockpos, this.priv_aaci(blockpos))
                            : CrystalUtil.blastShieldHit(blockpos, var0 -> true);
                        if (blockhitresult != null && this.interactionSettings.reachable(blockhitresult, mc.player.getBlockInteractionRange())) {
                            this.blockPos = blockhitresult.getBlockPos().offset(blockhitresult.getSide());
                            if (this.interactionSettings.custom()
                                ? !this.rotate.getValue() || CrystalUtil.aimInTick(blockhitresult)
                                : this.interactionSettings.aim(blockhitresult, this.rotate.getValue())) {
                                this.priv_nci(flag ? blockpos : null, blockhitresult, i);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_jcj();
        super.onDisable();
    }
}
