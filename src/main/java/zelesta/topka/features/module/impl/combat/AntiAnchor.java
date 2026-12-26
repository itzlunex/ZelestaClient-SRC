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
    private final InteractionSettings interactionSettings2 = new InteractionSettings(this);
    private final ModeSetting anchors = new ModeSetting(this, "Anchors", "All", "Enemy", "Own");
    private final BooleanSetting chargedOnly = new BooleanSetting(this, "Charged only", false);
    private final NumberSetting shieldDelayMs = new NumberSetting(this, "Shield delay (ms)", 0.0F, 0.0F, 500.0F, 25.0F);
    private long lastTime2;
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
    private BlockPos blockPos2;
    private BlockPos blockPos3;

    public static AntiAnchor get() {
        return Modules.get(AntiAnchor.class);
    }

    public void shieldNow(BlockPos enemyAnchor, Vec3d pos) {
        if (this.isEnabled()
            && !this.interactionSettings2.singleAction()
            && !AutoTotem.get().isSwapping()
            && this.isDelayPassed()
            && this.isAnchorTarget(enemyAnchor, this.isOwnAnchor(enemyAnchor))) {
            int ownAnchorBlocks = this.rotate.getValue() ? 1 : this.ownAnchorBlocks.getValue().intValue();

            for (int j = 0; j < ownAnchorBlocks; j++) {
                BlockHitResult shieldHit = this.findShieldHit(enemyAnchor, pos);
                int blockSlot = this.findBlockSlot(true);
                if (shieldHit == null || blockSlot == -1) {
                    return;
                }

                if (this.rotate.getValue() && !CrystalUtil.aimInTick(shieldHit)) {
                    return;
                }

                if (!this.tryPlace(enemyAnchor, shieldHit, blockSlot) || !this.isDelayPassed()) {
                    return;
                }
            }
        }
    }

    public boolean isShielding() {
        return this.isEnabled() && this.blockPos2 != null;
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null
            && packetEvent.isSend()
            && packetEvent.getPacket() instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket
            && mc.player.getStackInHand(playerInteractBlockC2SPacket.getHand()).isOf(Items.RESPAWN_ANCHOR)) {
            BlockHitResult blockHitResult = playerInteractBlockC2SPacket.getBlockHitResult();
            this.set.add(blockHitResult.getBlockPos().offset(blockHitResult.getSide()).toImmutable());
        }
    }

    private boolean tryPlace(BlockPos enemyAnchor, BlockHitResult hit, int blockSlot) {
        if (!CrystalUtil.place(hit, blockSlot, this.swing.getValue())) {
            return false;
        } else {
            if (enemyAnchor != null) {
                this.map.merge(enemyAnchor, 1, Integer::sum);
            }

            this.lastTime2 = System.currentTimeMillis();
            this.blockPos3 = hit.getBlockPos().offset(hit.getSide());
            return true;
        }
    }

    private BlockPos findEnemyAnchor() {
        int scanRange = (int)Math.ceil((double)this.scanRange.getValue().floatValue());
        double d0 = (double)(this.scanRange.getValue() * this.scanRange.getValue());
        Vec3d center = mc.player.getBoundingBox().getCenter();
        BlockPos enemyAnchor = null;
        float minDamage = Math.max(this.minDamage.getValue(), 0.01F);

        for (BlockPos pos : BlockPos.iterateOutwards(mc.player.getBlockPos(), scanRange, scanRange, scanRange)) {
            if (mc.world.getBlockState(pos).isOf(Blocks.RESPAWN_ANCHOR)) {
                Vec3d entityPos = pos.toCenterPos();
                if (!(entityPos.squaredDistanceTo(center) > d0)) {
                    BlockPos pos2 = pos.toImmutable();
                    if (!AnchorMacro.get().isShieldingAnchor(pos2)) {
                        boolean isOwnAnchor = this.isOwnAnchor(pos2);
                        if (this.isAnchorTarget(pos2, isOwnAnchor) && (!isOwnAnchor || this.map.getOrDefault(pos2, 0) < this.ownAnchorBlocks.getValue().intValue())) {
                            float minDamage2 = ExplosionUtil.damage(entityPos, 5.0F, mc.player, pos2);
                            if (!(minDamage2 < minDamage)) {
                                minDamage = minDamage2;
                                enemyAnchor = pos2;
                            }
                        }
                    }
                }
            }
        }

        return enemyAnchor;
    }

    private boolean isAnchorTarget(BlockPos enemyAnchor, boolean isOwnAnchor) {
        if (isOwnAnchor ? !this.anchors.is("Enemy") : !this.anchors.is("Own")) {
            BlockState blockState = mc.world.getBlockState(enemyAnchor);
            return blockState.isOf(Blocks.RESPAWN_ANCHOR)
                && (!this.chargedOnly.getValue() || (Integer)blockState.get(RespawnAnchorBlock.CHARGES) > 0);
        } else {
            return false;
        }
    }

    private Vec3d anchorPoint(BlockPos enemyAnchor) {
        BlockHitResult interactHit = CrystalUtil.buildInteractHit(enemyAnchor);
        return interactHit != null ? interactHit.getPos() : enemyAnchor.toCenterPos().add(0.0, 0.5, 0.0);
    }

    private boolean isOwnAnchor(BlockPos enemyAnchor) {
        return AutoAnchor.get().owns(enemyAnchor) || this.set.contains(enemyAnchor);
    }

    private boolean isDelayPassed() {
        return System.currentTimeMillis() - this.lastTime2 >= this.interactionSettings2.delay(this.shieldDelayMs.getValue().longValue());
    }

    private BlockHitResult findShieldHit(BlockPos enemyAnchor, Vec3d pos) {
        if (this.map.getOrDefault(enemyAnchor, 0) >= this.ownAnchorBlocks.getValue().intValue()) {
            return null;
        } else {
            float f = ExplosionUtil.damage(enemyAnchor.toCenterPos(), 5.0F, mc.player, enemyAnchor);
            if (f < Math.max(this.minDamage.getValue(), 0.01F)) {
                return null;
            } else {
                Vec3d eyePos = mc.player.getEyePos();
                return CrystalUtil.blastShieldHit(enemyAnchor, pos2 -> new Box(pos2).raycast(eyePos, pos).isEmpty());
            }
        }
    }

    private int findBlockSlot(boolean isOwnAnchor) {
        int hotbarSlot = CrystalUtil.findHotbarSlot(Items.OBSIDIAN, Items.CRYING_OBSIDIAN);
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        boolean isOf = mc.player.getInventory().getStack(selectedSlot).isOf(Items.GLOWSTONE);
        int k = isOf ? selectedSlot : CrystalUtil.findHotbarSlot(Items.GLOWSTONE);
        if (this.block.is("Obsidian")) {
            return hotbarSlot;
        } else if (this.block.is("Glowstone")) {
            return k;
        } else if (!isOwnAnchor && !isOf) {
            return hotbarSlot != -1 ? hotbarSlot : k;
        } else {
            return k != -1 ? k : hotbarSlot;
        }
    }

    private void resetState() {
        this.blockPos2 = null;
        this.blockPos3 = null;
        this.lastTime2 = 0L;
        this.set.clear();
        this.map.clear();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (this.render.getValue() && this.blockPos3 != null) {
            BoxPipeline.draw(renderEvent, this.bufferAllocator, new Box(this.blockPos3), ColorUtil.getClientColor1(1), true, true, true, 0.45F, 1.8F, 40, 180);
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        this.blockPos2 = null;
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            this.set.removeIf(pos -> !mc.world.getBlockState(pos).isOf(Blocks.RESPAWN_ANCHOR));
            this.map.keySet().removeIf(pos -> !mc.world.getBlockState(pos).isOf(Blocks.RESPAWN_ANCHOR));
            if (ExplosionUtil.anchorsExplode(mc.player.getBlockPos())
                && !AutoTotem.get().isSwapping()
                && mc.currentScreen == null
                && mc.player.isAlive()
                && !mc.player.isSpectator()
                && this.isDelayPassed()) {
                BlockPos enemyAnchor = this.findEnemyAnchor();
                if (enemyAnchor != null) {
                    boolean isOwnAnchor = this.isOwnAnchor(enemyAnchor);
                    int blockSlot = this.findBlockSlot(isOwnAnchor);
                    if (blockSlot != -1) {
                        BlockHitResult hit = isOwnAnchor
                            ? this.findShieldHit(enemyAnchor, this.anchorPoint(enemyAnchor))
                            : CrystalUtil.blastShieldHit(enemyAnchor, pos -> true);
                        if (hit != null && this.interactionSettings2.reachable(hit, mc.player.getBlockInteractionRange())) {
                            this.blockPos2 = hit.getBlockPos().offset(hit.getSide());
                            if (this.interactionSettings2.custom()
                                ? !this.rotate.getValue() || CrystalUtil.aimInTick(hit)
                                : this.interactionSettings2.aim(hit, this.rotate.getValue())) {
                                this.tryPlace(isOwnAnchor ? enemyAnchor : null, hit, blockSlot);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
        super.onDisable();
    }
}
