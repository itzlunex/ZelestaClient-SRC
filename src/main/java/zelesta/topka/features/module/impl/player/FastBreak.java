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
    private static final int INT_VALUE = 6;
    private static final int INT_VALUE_2 = 3;
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Damage", "Packet", "Double", "Instant");
    private final NumberSetting threshold = new NumberSetting(this, "Threshold", 0.3F, 0.05F, 0.9F, 0.05F).setVisible(() -> this.mode.is("Damage"));
    private final NumberSetting multiplier = new NumberSetting(this, "Multiplier", 1.0F, 1.0F, 5.0F, 1.0F).setVisible(() -> this.mode.is("Damage"));
    private final BooleanSetting haste = new BooleanSetting(this, "Haste", false).setVisible(() -> this.mode.is("Damage"));
    private final ModeSetting hasteWhen = new ModeSetting(this, "Haste when", "Always", "Air", "Water").setVisible(() -> this.mode.is("Damage"));
    private final NumberSetting breakAt = new NumberSetting(this, "Break at", 1.0F, 0.7F, 1.0F, 0.05F).setVisible(() -> !this.mode.is("Damage"));
    private final BooleanSetting render = new BooleanSetting(this, "Render", true).setVisible(() -> !this.mode.is("Damage"));
    private final BufferAllocator bufferAllocator = new BufferAllocator(4096);
    private boolean flag;
    private FastBreak.Inner_hm innerHm;
    private FastBreak.Inner_hm innerHm2;
    private FastBreak.Inner_hm innerHm3;
    private int intValue;
    private int intValue2 = -1;
    private int intValue3 = -1;

    public static FastBreak get() {
        return Modules.get(FastBreak.class);
    }

    public boolean mine(BlockPos var1, Direction var2, boolean var3) {
        if (!this.isEnabled()
            || this.mode.is("Damage")
            || mc.player == null
            || mc.world == null
            || mc.interactionManager == null
            || mc.player.getAbilities().creativeMode
            || !this.priv_qgp(var1)) {
            return false;
        } else if (!priv_rgp(this.innerHm, var1) && !priv_rgp(this.innerHm2, var1)) {
            boolean flagx = this.innerHm != null && !mc.world.getBlockState(this.innerHm.blockPos).isAir();
            if (flagx && !var3) {
                return true;
            } else {
                if (flagx) {
                    if (this.mode.is("Double") && this.innerHm2 == null) {
                        this.priv_cgp(Action.STOP_DESTROY_BLOCK, this.innerHm);
                        this.innerHm2 = this.innerHm;
                    } else {
                        this.priv_cgp(Action.ABORT_DESTROY_BLOCK, this.innerHm);
                    }
                }

                this.innerHm = new FastBreak.Inner_hm(var1.toImmutable(), var2);
                this.priv_tgp(this.innerHm);
                return true;
            }
        } else {
            return true;
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.networkHandler != null) {
            this.priv_egp();
            if (this.mode.is("Damage")) {
                this.priv_jgp();
                this.priv_ygo();
            } else if (mc.player.isAlive() && !mc.player.getAbilities().creativeMode) {
                this.priv_aago();
            } else {
                this.priv_jgp();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.flag = false;
        this.priv_hgp();
        this.intValue3 = -1;
    }

    private boolean priv_qgp(BlockPos var1) {
        BlockState blockstate = mc.world.getBlockState(var1);
        return !blockstate.isAir()
            && blockstate.getHardness(mc.world, var1) >= 0.0F
            && mc.player.canInteractWithBlockAt(var1, 0.0)
            && !mc.player.isBlockBreakingRestricted(mc.world, var1, mc.interactionManager.getCurrentGameMode());
    }

    private void priv_tgp(FastBreak.Inner_hm var1) {
        var1.intValue = 0;
        var1.floatValue = 0.0F;
        var1.floatValue2 = 0.0F;
        this.priv_cgp(Action.START_DESTROY_BLOCK, var1);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void priv_egp() {
        String s = this.hasteWhen.getValue();

        boolean flagx = switch (s) {
            case "Air" -> !mc.player.isOnGround();
            case "Water" -> mc.player.isTouchingWater() || mc.player.isInLava();
            default -> true;
        };
        if (this.haste.getValue() && this.mode.is("Damage") && flagx) {
            if (!mc.player.hasStatusEffect(StatusEffects.HASTE)) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 40, 0, true, false, false));
                this.flag = true;
            }
        } else if (this.flag) {
            mc.player.removeStatusEffect(StatusEffects.HASTE);
            this.flag = false;
        }
    }

    private void priv_cgp(Action var1, FastBreak.Inner_hm var2) {
        InventoryUtil.sendSequencedPacket(var2xx -> new PlayerActionC2SPacket(var1, var2.blockPos, var2.direction, var2xx));
    }

    private void priv_ygo() {
        Direction direction = mc.crosshairTarget instanceof BlockHitResult blockhitresult ? blockhitresult.getSide() : Direction.UP;
        BlockPos blockpos = mc.interactionManager.currentBreakingPos;
        float f = mc.interactionManager.currentBreakingProgress;
        if (blockpos != null && f > 0.0F && f <= this.threshold.getValue() && this.multiplier.getValue() > 1.0F) {
            for (int i = 1; i < this.multiplier.getValue().intValue(); i++) {
                mc.interactionManager.updateBlockBreakingProgress(blockpos, direction);
            }
        }

        if (blockpos != null && mc.interactionManager.currentBreakingProgress > this.threshold.getValue()) {
            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockpos, direction));
            mc.interactionManager.currentBreakingProgress = 0.0F;
        }
    }

    private void priv_aago() {
        if (mc.interactionManager.isBreakingBlock()) {
            this.innerHm = null;
        }

        if (this.innerHm != null && !mc.player.canInteractWithBlockAt(this.innerHm.blockPos, 1.0)) {
            this.innerHm = null;
        }

        this.priv_bbgo(this.innerHm);
        this.priv_bbgo(this.innerHm2);
        if (this.innerHm3 != null) {
            this.priv_bgp();
        } else {
            if (this.innerHm2 != null && mc.world.getBlockState(this.innerHm2.blockPos).isAir()) {
                this.innerHm2 = null;
            }

            if (this.innerHm != null && !this.mode.is("Instant") && mc.world.getBlockState(this.innerHm.blockPos).isAir()) {
                this.innerHm = null;
            }

            if (!mc.player.isUsingItem()) {
                if (this.innerHm2 != null && this.innerHm2.floatValue >= 1.0F) {
                    this.priv_agp(this.innerHm2);
                } else if (this.innerHm != null && this.innerHm.floatValue >= this.breakAt.getValue() && mc.player.canInteractWithBlockAt(this.innerHm.blockPos, 0.0)
                    )
                 {
                    this.priv_agp(this.innerHm);
                    this.priv_cgp(Action.STOP_DESTROY_BLOCK, this.innerHm);
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            }
        }
    }

    private void priv_jgp() {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            this.priv_dgp();
            if (this.innerHm != null && !mc.world.getBlockState(this.innerHm.blockPos).isAir()) {
                this.priv_cgp(Action.ABORT_DESTROY_BLOCK, this.innerHm);
            }
        }

        this.priv_hgp();
    }

    private void priv_hgp() {
        this.innerHm = null;
        this.innerHm2 = null;
        this.innerHm3 = null;
        this.intValue = 0;
    }

    private static boolean priv_rgp(FastBreak.Inner_hm var0, BlockPos var1) {
        return var0 != null && var0.blockPos.equals(var1);
    }

    private float priv_sgp(BlockState var1, BlockPos var2, int var3) {
        float f = var1.getHardness(mc.world, var2);
        if (f < 0.0F) {
            return 0.0F;
        } else if (f == 0.0F) {
            return 1.0F;
        } else {
            ItemStack itemstack = mc.player.getInventory().getStack(var3);
            float f1 = itemstack.getMiningSpeedMultiplier(var1);
            if (f1 > 1.0F) {
                int i = mc.world
                    .getRegistryManager()
                    .getOrThrow(RegistryKeys.ENCHANTMENT)
                    .getEntry(Enchantments.EFFICIENCY.getValue())
                    .map(var1x -> EnchantmentHelper.getLevel(var1x, itemstack))
                    .orElse(0);
                if (i > 0) {
                    f1 += (float)(i * i + 1);
                }
            }

            if (StatusEffectUtil.hasHaste(mc.player)) {
                f1 *= 1.0F + (float)(StatusEffectUtil.getHasteAmplifier(mc.player) + 1) * 0.2F;
            }

            StatusEffectInstance statuseffectinstance = mc.player.getStatusEffect(StatusEffects.MINING_FATIGUE);
            if (statuseffectinstance != null) {
                f1 *= switch (statuseffectinstance.getAmplifier()) {
                    case 0 -> 0.3F;
                    case 1 -> 0.09F;
                    case 2 -> 0.0027F;
                    default -> 8.1E-4F;
                };
            }

            f1 *= (float)mc.player.getAttributeValue(EntityAttributes.BLOCK_BREAK_SPEED);
            if (mc.player.isSubmergedIn(FluidTags.WATER)) {
                f1 *= (float)mc.player.getAttributeValue(EntityAttributes.SUBMERGED_MINING_SPEED);
            }

            if (!mc.player.isOnGround()) {
                f1 /= 5.0F;
            }

            boolean flagx = !var1.isToolRequired() || itemstack.isSuitableFor(var1);
            return f1 / f / (flagx ? 30.0F : 100.0F);
        }
    }

    private void priv_kgp(int var1) {
        mc.player.getInventory().setSelectedSlot(var1);
        mc.interactionManager.syncSelectedSlot();
    }

    private void priv_dgp() {
        if (this.intValue3 != -1 && mc.player.getInventory().getSelectedSlot() == this.intValue2) {
            this.priv_kgp(this.intValue3);
        }

        this.intValue3 = -1;
    }

    private void priv_bbgo(FastBreak.Inner_hm var1) {
        if (var1 != null) {
            var1.intValue++;
            var1.floatValue2 = var1.floatValue;
            BlockState blockstate = mc.world.getBlockState(var1.blockPos);
            var1.floatValue = blockstate.isAir()
                ? 0.0F
                : Math.min(1.0F, this.priv_sgp(blockstate, var1.blockPos, this.priv_zgp(blockstate, var1.blockPos)) * (float)var1.intValue);
        }
    }

    private void priv_agp(FastBreak.Inner_hm var1) {
        BlockState blockstate = mc.world.getBlockState(var1.blockPos);
        int i = this.priv_zgp(blockstate, var1.blockPos);
        int j = mc.player.getInventory().getSelectedSlot();
        if (i != j) {
            this.intValue3 = j;
            this.intValue2 = i;
            this.priv_kgp(i);
        }

        this.innerHm3 = var1;
        this.intValue = 0;
    }

    private void priv_bgp() {
        boolean flagx = mc.world.getBlockState(this.innerHm3.blockPos).isAir();
        if (flagx || ++this.intValue > 6) {
            FastBreak.Inner_hm fastbreak$inner_hm = this.innerHm3;
            this.innerHm3 = null;
            this.priv_dgp();
            if (fastbreak$inner_hm == this.innerHm2) {
                this.innerHm2 = null;
            } else if (fastbreak$inner_hm == this.innerHm) {
                if (flagx) {
                    fastbreak$inner_hm.intValue2 = 0;
                    if (!this.mode.is("Instant")) {
                        this.innerHm = null;
                    }
                } else if (++fastbreak$inner_hm.intValue2 < 3) {
                    this.priv_tgp(fastbreak$inner_hm);
                } else {
                    this.innerHm = null;
                }
            }
        }
    }

    private int priv_zgp(BlockState var1, BlockPos var2) {
        int i = mc.player.getInventory().getSelectedSlot();
        float f = this.priv_sgp(var1, var2, i);

        for (int j = 0; j < 9; j++) {
            float f1 = this.priv_sgp(var1, var2, j);
            if (f1 > f) {
                i = j;
                f = f1;
            }
        }

        return i;
    }

    private void priv_xgp(RenderEvent var1, FastBreak.Inner_hm var2) {
        if (var2 != null && !mc.world.getBlockState(var2.blockPos).isAir()) {
            Vec3d vec3d = Vec3d.ofCenter(var2.blockPos).subtract(mc.gameRenderer.getCamera().getCameraPos());
            double d0 = 0.5 * (double)MathHelper.lerp(var1.getTickDelta(), var2.floatValue2, var2.floatValue);
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            int i = ColorUtil.getClientColor1(1);
            int[] aint = new int[]{i, i, i, i};
            EntityEsp.drawBoxFill(
                immediate.getBuffer(EntityEsp.BOX_FILL_LAYER),
                matrix4f,
                vec3d.x - d0,
                vec3d.y - d0,
                vec3d.z - d0,
                vec3d.x + d0,
                vec3d.y + d0,
                vec3d.z + d0,
                aint,
                60
            );
            immediate.draw(EntityEsp.BOX_FILL_LAYER);
            EntityEsp.drawBoxOutline(
                immediate.getBuffer(EntityEsp.BOX_LINE_LAYER),
                matrix4f,
                vec3d.x - 0.5,
                vec3d.y - 0.5,
                vec3d.z - 0.5,
                vec3d.x + 0.5,
                vec3d.y + 0.5,
                vec3d.z + 0.5,
                aint,
                255,
                1000000.0,
                0.0
            );
            immediate.draw(EntityEsp.BOX_LINE_LAYER);
        }
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (this.render.getValue() && mc.world != null && (this.innerHm != null || this.innerHm2 != null)) {
            this.priv_xgp(var1, this.innerHm);
            this.priv_xgp(var1, this.innerHm2);
        }
    }

    @Override
    public void onDisable() {
        if (this.flag && mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.HASTE);
            this.flag = false;
        }

        this.priv_jgp();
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

        private Inner_hm(BlockPos var1, Direction var2) {
            this.blockPos = var1;
            this.direction = var2;
        }
    }
}
