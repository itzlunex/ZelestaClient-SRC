package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.EntityEsp;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.player.InventoryUtil;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Fast Break",
    category = Category.PLAYER,
    desc = "Speeds up block breaking"
)
@Environment(EnvType.CLIENT)
public class FastBreak extends Module {
    private static final int INT_VALUE_95 = 6;
    private static final int INT_VALUE_96 = 3;
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Damage", "Packet", "Double", "Instant");
    private final NumberSetting threshold = new NumberSetting(this, "Threshold", 0.3F, 0.05F, 0.9F, 0.05F).setVisible(() -> this.mode.is("Damage"));
    private final NumberSetting multiplier = new NumberSetting(this, "Multiplier", 1.0F, 1.0F, 5.0F, 1.0F).setVisible(() -> this.mode.is("Damage"));
    private final BooleanSetting haste = new BooleanSetting(this, "Haste", false).setVisible(() -> this.mode.is("Damage"));
    private final ModeSetting hasteWhen = new ModeSetting(this, "Haste when", "Always", "Air", "Water").setVisible(() -> this.mode.is("Damage"));
    private final NumberSetting breakAt = new NumberSetting(this, "Break at", 1.0F, 0.7F, 1.0F, 0.05F).setVisible(() -> !this.mode.is("Damage"));
    private final BooleanSetting render = new BooleanSetting(this, "Render", true).setVisible(() -> !this.mode.is("Damage"));
    private final BufferAllocator bufferAllocator8 = new BufferAllocator(4096);
    private boolean flag120;
    private FastBreak.Inner_hm innerHm;
    private FastBreak.Inner_hm innerHm2;
    private FastBreak.Inner_hm innerHm3;
    private int intValue109;
    private int bestTool2 = -1;
    private int selectedSlot22 = -1;

    public static FastBreak get() {
        return Modules.get(FastBreak.class);
    }

    public boolean mine(BlockPos pos, Direction direction, boolean var3) {
        if (!this.isEnabled()
            || this.mode.is("Damage")
            || mc.player == null
            || mc.world == null
            || mc.interactionManager == null
            || mc.player.getAbilities().creativeMode
            || !this.canBreak(pos)) {
            return false;
        } else if (!isBreakingAt(this.innerHm, pos) && !isBreakingAt(this.innerHm2, pos)) {
            boolean flagx = this.innerHm != null && !mc.world.getBlockState(this.innerHm.blockPos).isAir();
            if (flagx && !var3) {
                return true;
            } else {
                if (flagx) {
                    if (this.mode.is("Double") && this.innerHm2 == null) {
                        this.sendDigAction(Action.STOP_DESTROY_BLOCK, this.innerHm);
                        this.innerHm2 = this.innerHm;
                    } else {
                        this.sendDigAction(Action.ABORT_DESTROY_BLOCK, this.innerHm);
                    }
                }

                this.innerHm = new FastBreak.Inner_hm(pos.toImmutable(), direction);
                this.startBreaking(this.innerHm);
                return true;
            }
        } else {
            return true;
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.networkHandler != null) {
            this.applyHaste();
            if (this.mode.is("Damage")) {
                this.tickQueued();
                this.tickInstantBreak();
            } else if (mc.player.isAlive() && !mc.player.getAbilities().creativeMode) {
                this.tickBreaking();
            } else {
                this.tickQueued();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.flag120 = false;
        this.resetState();
        this.selectedSlot22 = -1;
    }

    private boolean canBreak(BlockPos pos) {
        BlockState blockState = mc.world.getBlockState(pos);
        return !blockState.isAir()
            && blockState.getHardness(mc.world, pos) >= 0.0F
            && mc.player.canInteractWithBlockAt(pos, 0.0)
            && !mc.player.isBlockBreakingRestricted(mc.world, pos, mc.interactionManager.getCurrentGameMode());
    }

    private void startBreaking(FastBreak.Inner_hm inner) {
        inner.intValue = 0;
        inner.floatValue = 0.0F;
        inner.floatValue2 = 0.0F;
        this.sendDigAction(Action.START_DESTROY_BLOCK, inner);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void applyHaste() {
        String hasteWhen = this.hasteWhen.getValue();

        boolean flagx = switch (hasteWhen) {
            case "Air" -> !mc.player.isOnGround();
            case "Water" -> mc.player.isTouchingWater() || mc.player.isInLava();
            default -> true;
        };
        if (this.haste.getValue() && this.mode.is("Damage") && flagx) {
            if (!mc.player.hasStatusEffect(StatusEffects.HASTE)) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 40, 0, true, false, false));
                this.flag120 = true;
            }
        } else if (this.flag120) {
            mc.player.removeStatusEffect(StatusEffects.HASTE);
            this.flag120 = false;
        }
    }

    private void sendDigAction(Action stopDestroyBlock, FastBreak.Inner_hm inner) {
        InventoryUtil.sendSequencedPacket(var2xx -> new PlayerActionC2SPacket(stopDestroyBlock, inner.blockPos, inner.direction, var2xx));
    }

    private void tickInstantBreak() {
        Direction direction = mc.crosshairTarget instanceof BlockHitResult hit ? hit.getSide() : Direction.UP;
        BlockPos currentBreakingPos = mc.interactionManager.currentBreakingPos;
        float currentBreakingProgress = mc.interactionManager.currentBreakingProgress;
        if (currentBreakingPos != null && currentBreakingProgress > 0.0F && currentBreakingProgress <= this.threshold.getValue() && this.multiplier.getValue() > 1.0F) {
            for (int i = 1; i < this.multiplier.getValue().intValue(); i++) {
                mc.interactionManager.updateBlockBreakingProgress(currentBreakingPos, direction);
            }
        }

        if (currentBreakingPos != null && mc.interactionManager.currentBreakingProgress > this.threshold.getValue()) {
            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, currentBreakingPos, direction));
            mc.interactionManager.currentBreakingProgress = 0.0F;
        }
    }

    private void tickBreaking() {
        if (mc.interactionManager.isBreakingBlock()) {
            this.innerHm = null;
        }

        if (this.innerHm != null && !mc.player.canInteractWithBlockAt(this.innerHm.blockPos, 1.0)) {
            this.innerHm = null;
        }

        this.updateProgress(this.innerHm);
        this.updateProgress(this.innerHm2);
        if (this.innerHm3 != null) {
            this.tickRebreak();
        } else {
            if (this.innerHm2 != null && mc.world.getBlockState(this.innerHm2.blockPos).isAir()) {
                this.innerHm2 = null;
            }

            if (this.innerHm != null && !this.mode.is("Instant") && mc.world.getBlockState(this.innerHm.blockPos).isAir()) {
                this.innerHm = null;
            }

            if (!mc.player.isUsingItem()) {
                if (this.innerHm2 != null && this.innerHm2.floatValue >= 1.0F) {
                    this.finishBreaking(this.innerHm2);
                } else if (this.innerHm != null && this.innerHm.floatValue >= this.breakAt.getValue() && mc.player.canInteractWithBlockAt(this.innerHm.blockPos, 0.0)
                    )
                 {
                    this.finishBreaking(this.innerHm);
                    this.sendDigAction(Action.STOP_DESTROY_BLOCK, this.innerHm);
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            }
        }
    }

    private void tickQueued() {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            this.restoreSlot();
            if (this.innerHm != null && !mc.world.getBlockState(this.innerHm.blockPos).isAir()) {
                this.sendDigAction(Action.ABORT_DESTROY_BLOCK, this.innerHm);
            }
        }

        this.resetState();
    }

    private void resetState() {
        this.innerHm = null;
        this.innerHm2 = null;
        this.innerHm3 = null;
        this.intValue109 = 0;
    }

    private static boolean isBreakingAt(FastBreak.Inner_hm inner, BlockPos pos) {
        return inner != null && inner.blockPos.equals(pos);
    }

    private float breakProgressPerTick(BlockState blockState, BlockPos pos, int selectedSlot) {
        float hardness = blockState.getHardness(mc.world, pos);
        if (hardness < 0.0F) {
            return 0.0F;
        } else if (hardness == 0.0F) {
            return 1.0F;
        } else {
            ItemStack stack = mc.player.getInventory().getStack(selectedSlot);
            float miningSpeedMultiplier = stack.getMiningSpeedMultiplier(blockState);
            if (miningSpeedMultiplier > 1.0F) {
                int i = mc.world
                    .getRegistryManager()
                    .getOrThrow(RegistryKeys.ENCHANTMENT)
                    .getEntry(Enchantments.EFFICIENCY.getValue())
                    .map(reference -> EnchantmentHelper.getLevel(reference, stack))
                    .orElse(0);
                if (i > 0) {
                    miningSpeedMultiplier += (float)(i * i + 1);
                }
            }

            if (StatusEffectUtil.hasHaste(mc.player)) {
                miningSpeedMultiplier *= 1.0F + (float)(StatusEffectUtil.getHasteAmplifier(mc.player) + 1) * 0.2F;
            }

            StatusEffectInstance statusEffect = mc.player.getStatusEffect(StatusEffects.MINING_FATIGUE);
            if (statusEffect != null) {
                miningSpeedMultiplier *= switch (statusEffect.getAmplifier()) {
                    case 0 -> 0.3F;
                    case 1 -> 0.09F;
                    case 2 -> 0.0027F;
                    default -> 8.1E-4F;
                };
            }

            miningSpeedMultiplier *= (float)mc.player.getAttributeValue(EntityAttributes.BLOCK_BREAK_SPEED);
            if (mc.player.isSubmergedIn(FluidTags.WATER)) {
                miningSpeedMultiplier *= (float)mc.player.getAttributeValue(EntityAttributes.SUBMERGED_MINING_SPEED);
            }

            if (!mc.player.isOnGround()) {
                miningSpeedMultiplier /= 5.0F;
            }

            boolean flagx = !blockState.isToolRequired() || stack.isSuitableFor(blockState);
            return miningSpeedMultiplier / hardness / (flagx ? 30.0F : 100.0F);
        }
    }

    private void selectSlot(int selectedSlot) {
        mc.player.getInventory().setSelectedSlot(selectedSlot);
        mc.interactionManager.syncSelectedSlot();
    }

    private void restoreSlot() {
        if (this.selectedSlot22 != -1 && mc.player.getInventory().getSelectedSlot() == this.bestTool2) {
            this.selectSlot(this.selectedSlot22);
        }

        this.selectedSlot22 = -1;
    }

    private void updateProgress(FastBreak.Inner_hm inner) {
        if (inner != null) {
            inner.intValue++;
            inner.floatValue2 = inner.floatValue;
            BlockState blockState = mc.world.getBlockState(inner.blockPos);
            inner.floatValue = blockState.isAir()
                ? 0.0F
                : Math.min(1.0F, this.breakProgressPerTick(blockState, inner.blockPos, this.findBestTool(blockState, inner.blockPos)) * (float)inner.intValue);
        }
    }

    private void finishBreaking(FastBreak.Inner_hm inner) {
        BlockState blockState = mc.world.getBlockState(inner.blockPos);
        int bestTool = this.findBestTool(blockState, inner.blockPos);
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        if (bestTool != selectedSlot) {
            this.selectedSlot22 = selectedSlot;
            this.bestTool2 = bestTool;
            this.selectSlot(bestTool);
        }

        this.innerHm3 = inner;
        this.intValue109 = 0;
    }

    private void tickRebreak() {
        boolean isAir = mc.world.getBlockState(this.innerHm3.blockPos).isAir();
        if (isAir || ++this.intValue109 > 6) {
            FastBreak.Inner_hm inner = this.innerHm3;
            this.innerHm3 = null;
            this.restoreSlot();
            if (inner == this.innerHm2) {
                this.innerHm2 = null;
            } else if (inner == this.innerHm) {
                if (isAir) {
                    inner.intValue2 = 0;
                    if (!this.mode.is("Instant")) {
                        this.innerHm = null;
                    }
                } else if (++inner.intValue2 < 3) {
                    this.startBreaking(inner);
                } else {
                    this.innerHm = null;
                }
            }
        }
    }

    private int findBestTool(BlockState blockState, BlockPos pos) {
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        float f = this.breakProgressPerTick(blockState, pos, selectedSlot);

        for (int selectedSlot2 = 0; selectedSlot2 < 9; selectedSlot2++) {
            float f1 = this.breakProgressPerTick(blockState, pos, selectedSlot2);
            if (f1 > f) {
                selectedSlot = selectedSlot2;
                f = f1;
            }
        }

        return selectedSlot;
    }

    private void renderProgress(RenderEvent renderEvent, FastBreak.Inner_hm inner) {
        if (inner != null && !mc.world.getBlockState(inner.blockPos).isAir()) {
            Vec3d vec = Vec3d.ofCenter(inner.blockPos).subtract(mc.gameRenderer.getCamera().getCameraPos());
            double d0 = 0.5 * (double)MathHelper.lerp(renderEvent.getTickDelta(), inner.floatValue2, inner.floatValue);
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator8);
            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            int clientColor1 = ColorUtil.getClientColor1(1);
            int[] colors = new int[]{clientColor1, clientColor1, clientColor1, clientColor1};
            EntityEsp.drawBoxFill(
                consumers.getBuffer(EntityEsp.BOX_FILL_LAYER),
                positionMatrix,
                vec.x - d0,
                vec.y - d0,
                vec.z - d0,
                vec.x + d0,
                vec.y + d0,
                vec.z + d0,
                colors,
                60
            );
            consumers.draw(EntityEsp.BOX_FILL_LAYER);
            EntityEsp.drawBoxOutline(
                consumers.getBuffer(EntityEsp.BOX_LINE_LAYER),
                positionMatrix,
                vec.x - 0.5,
                vec.y - 0.5,
                vec.z - 0.5,
                vec.x + 0.5,
                vec.y + 0.5,
                vec.z + 0.5,
                colors,
                255,
                1000000.0,
                0.0
            );
            consumers.draw(EntityEsp.BOX_LINE_LAYER);
        }
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (this.render.getValue() && mc.world != null && (this.innerHm != null || this.innerHm2 != null)) {
            this.renderProgress(renderEvent, this.innerHm);
            this.renderProgress(renderEvent, this.innerHm2);
        }
    }

    @Override
    public void onDisable() {
        if (this.flag120 && mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.HASTE);
            this.flag120 = false;
        }

        this.tickQueued();
        super.onDisable();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_hm {
        private final BlockPos blockPos;
        private final Direction direction;
        private int intValue;
        private int intValue2;
        private float floatValue;
        private float floatValue2;

        private Inner_hm(BlockPos pos, Direction direction) {
            this.blockPos = pos;
            this.direction = direction;
        }
    }
}
