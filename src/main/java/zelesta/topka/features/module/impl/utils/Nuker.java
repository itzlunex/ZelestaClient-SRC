package zelesta.topka.features.module.impl.utils;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.FluidBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BlockListSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.other.ChatUtil;
import zelesta.topka.other.utils.other.TimerUtil;
import zelesta.topka.other.utils.player.InventoryUtil;
import zelesta.topka.other.utils.render.BoxPipeline;

@ModuleInfo(
    name = "Nuker",
    desc = "Mines nearby blocks",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class Nuker extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Legit", "Fast", "Packet");
    public final ModeSetting selection = new ModeSetting(this, "Selection", "All", "Select", "Whitelist", "Blacklist");
    public final BlockListSetting blocks = new BlockListSetting(this, "Blocks")
        .setVisible(() -> this.selection.is("Whitelist") || this.selection.is("Blacklist"));
    public final NumberSetting digDistance = new NumberSetting(this, "Dig distance", 4.5F, 1.0F, 6.0F, 0.5F);
    public final NumberSetting digSpeed = new NumberSetting(this, "Dig speed", 1.0F, 1.0F, 5.0F, 1.0F).setVisible(() -> !this.mode.is("Packet"));
    public final NumberSetting delay = new NumberSetting(this, "Delay", 25.0F, 0.0F, 500.0F, 5.0F).setVisible(() -> this.mode.is("Fast"));
    public final NumberSetting blocksPerTick = new NumberSetting(this, "Blocks per tick", 5.0F, 1.0F, 20.0F, 1.0F).setVisible(() -> this.mode.is("Packet"));
    public final BooleanSetting noDigUnderSelf = new BooleanSetting(this, "Don't dig under self", true);
    public final BooleanSetting orePriority = new BooleanSetting(this, "Ore priority", true);
    public final BooleanSetting avoidLava = new BooleanSetting(this, "Avoid lava", true);
    public final BooleanSetting ignoreWalls = new BooleanSetting(this, "Ignore walls", false);
    public final BooleanSetting rotate = new BooleanSetting(this, "Rotate", true).setVisible(() -> !this.mode.is("Packet"));
    public final BooleanSetting pauseOnMining = new BooleanSetting(this, "Pause on manual mine", false);
    public final BooleanSetting protectTool = new BooleanSetting(this, "Protect tool", true);
    public final BooleanSetting swing = new BooleanSetting(this, "Swing", true);
    public final BooleanSetting render = new BooleanSetting(this, "Render", true);
    public final ColorSetting renderColor = new ColorSetting(this, "Render color", -42414).setVisible(this.render::getValue);
    private static final int INT_VALUE = 25;
    private static final float FLOAT_VALUE = 25.0F;
    private final BufferAllocator bufferAllocator = new BufferAllocator(1536);
    private final TimerUtil timerUtil = new TimerUtil();
    private BlockPos blockPos;
    private Direction direction;
    private Vec3d vec3d;
    private Block block;
    private boolean flag;

    public static Nuker get() {
        return Modules.get(Nuker.class);
    }

    private static Direction priv_aamw(Vec3d var0, BlockPos var1) {
        Vec3d vec3dx = Vec3d.ofCenter(var1);
        Direction directionx = Direction.getFacing(
            var0.x - vec3dx.x, var0.y - vec3dx.y, var0.z - vec3dx.z
        );
        return directionx != null ? directionx : Direction.UP;
    }

    private void priv_pmw() {
        Set set = !this.selection.is("Whitelist") && !this.selection.is("Blacklist") ? Set.of() : this.blocks.resolveBlocks();
        int i = this.noDigUnderSelf.getValue() ? mc.player.getBlockPos().getY() : Integer.MIN_VALUE;
        float f = this.digDistance.getValue();
        double d0 = (double)f * (double)f;
        Vec3d vec3dx = mc.player.getEyePos();
        int j = MathHelper.ceil(f);
        int k = this.blocksPerTick.getValue().intValue();
        this.priv_fmw();
        BlockPos blockpos = BlockPos.ofFloored(vec3dx);

        for (BlockPos blockpos1 : BlockPos.iterateOutwards(blockpos, j, j, j)) {
            if (k <= 0) {
                return;
            }

            BlockState blockstate = mc.world.getBlockState(blockpos1);
            if (this.priv_lmw(blockpos1, blockstate, vec3dx, d0, i, set) && (this.ignoreWalls.getValue() || this.priv_ymw(vec3dx, blockpos1) != null)) {
                BlockPos blockpos2 = blockpos1.toImmutable();
                Direction directionx = priv_aamw(vec3dx, blockpos2);
                if (this.blockPos == null) {
                    this.blockPos = blockpos2;
                    this.direction = directionx;
                }

                InventoryUtil.sendSequencedPacket(var2x -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, blockpos2, directionx, var2x));
                if (mc.player.getAbilities().creativeMode) {
                    mc.interactionManager.breakBlock(blockpos2);
                } else {
                    InventoryUtil.sendSequencedPacket(var2x -> new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockpos2, directionx, var2x));
                }

                if (this.swing.getValue()) {
                    mc.player.swingHand(Hand.MAIN_HAND);
                }

                k--;
            }
        }
    }

    private Nuker.Data_jb priv_wmw(Vec3d var1, float var2, double var3, int var5, Set<Block> var6) {
        int i = MathHelper.ceil(var2);
        BlockPos blockpos = BlockPos.ofFloored(var1);
        Nuker.Data_jb nuker$data_jb = null;
        double d0 = Double.MAX_VALUE;

        for (BlockPos blockpos1 : BlockPos.iterateOutwards(blockpos, i, i, i)) {
            BlockState blockstate = mc.world.getBlockState(blockpos1);
            if (this.priv_lmw(blockpos1, blockstate, var1, var3, var5, var6)) {
                Nuker.Data_gn nuker$data_gn = this.priv_ymw(var1, blockpos1);
                if (nuker$data_gn != null) {
                    double d1 = var1.squaredDistanceTo(nuker$data_gn.pos());
                    double d2 = d1;
                    if (this.orePriority.getValue()) {
                        int j = priv_bbmw(blockstate.getBlock());
                        if (j < 100) {
                            d2 = (double)j * 1000.0 + d1;
                        } else {
                            d2 = 100000.0 + d1;
                        }
                    }

                    if (d2 < d0) {
                        d0 = d2;
                        nuker$data_jb = new Nuker.Data_jb(blockpos1.toImmutable(), nuker$data_gn.side(), nuker$data_gn.pos());
                    }
                }
            }
        }

        return nuker$data_jb;
    }

    private boolean priv_lmw(BlockPos var1, BlockState var2, Vec3d var3, double var4, int var6, Set<Block> var7) {
        if (var1.getY() < var6) {
            return false;
        } else if (!var2.isAir() && !(var2.getBlock() instanceof FluidBlock)) {
            Block blockx = var2.getBlock();
            if (blockx != Blocks.BEDROCK && blockx != Blocks.BARRIER && blockx != Blocks.END_PORTAL_FRAME) {
                if (var2.getHardness(mc.world, var1) < 0.0F) {
                    return false;
                } else if (var3.squaredDistanceTo(Vec3d.ofCenter(var1)) > var4) {
                    return false;
                } else {
                    return !this.priv_mmw(blockx, var7) ? false : !this.avoidLava.getValue() || !this.priv_nmw(var1);
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private Nuker.Data_gn priv_ymw(Vec3d var1, BlockPos var2) {
        Vec3d vec3dx = Vec3d.ofCenter(var2);
        if (this.ignoreWalls.getValue()) {
            return new Nuker.Data_gn(priv_aamw(var1, var2), vec3dx);
        } else {
            BlockHitResult blockhitresult = mc.world.raycast(new RaycastContext(var1, vec3dx, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
            if (blockhitresult.getType() == Type.BLOCK && blockhitresult.getBlockPos().equals(var2)) {
                return new Nuker.Data_gn(blockhitresult.getSide(), blockhitresult.getPos());
            } else {
                Box box = new Box(var2).expand(-0.08);
                Vec3d[] avec3d = new Vec3d[]{
                    new Vec3d(box.minX, vec3dx.y, vec3dx.z),
                    new Vec3d(box.maxX, vec3dx.y, vec3dx.z),
                    new Vec3d(vec3dx.x, box.minY, vec3dx.z),
                    new Vec3d(vec3dx.x, box.maxY, vec3dx.z),
                    new Vec3d(vec3dx.x, vec3dx.y, box.minZ),
                    new Vec3d(vec3dx.x, vec3dx.y, box.maxZ),
                    new Vec3d(box.minX, box.minY, box.minZ),
                    new Vec3d(box.maxX, box.minY, box.minZ),
                    new Vec3d(box.minX, box.maxY, box.minZ),
                    new Vec3d(box.maxX, box.maxY, box.minZ),
                    new Vec3d(box.minX, box.minY, box.maxZ),
                    new Vec3d(box.maxX, box.minY, box.maxZ),
                    new Vec3d(box.minX, box.maxY, box.maxZ),
                    new Vec3d(box.maxX, box.maxY, box.maxZ)
                };

                for (Vec3d vec3d1 : avec3d) {
                    BlockHitResult blockhitresult1 = mc.world
                        .raycast(new RaycastContext(var1, vec3d1, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                    if (blockhitresult1.getType() == Type.BLOCK && blockhitresult1.getBlockPos().equals(var2)) {
                        return new Nuker.Data_gn(blockhitresult1.getSide(), blockhitresult1.getPos());
                    }
                }

                return null;
            }
        }
    }

    private boolean priv_nmw(BlockPos var1) {
        for (Direction directionx : Direction.values()) {
            if (mc.world.getBlockState(var1.offset(directionx)).getBlock() == Blocks.LAVA) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_mmw(Block var1, Set<Block> var2) {
        String s = this.selection.getValue();

        return switch (s) {
            case "Select" -> var1 == this.block;
            case "Whitelist" -> var2.contains(var1);
            case "Blacklist" -> !var2.contains(var1);
            default -> true;
        };
    }

    private static int priv_bbmw(Block var0) {
        if (var0 == Blocks.ANCIENT_DEBRIS) {
            return 0;
        } else if (var0 == Blocks.DIAMOND_ORE || var0 == Blocks.DEEPSLATE_DIAMOND_ORE) {
            return 1;
        } else if (var0 == Blocks.EMERALD_ORE || var0 == Blocks.DEEPSLATE_EMERALD_ORE) {
            return 2;
        } else if (var0 == Blocks.GOLD_ORE || var0 == Blocks.DEEPSLATE_GOLD_ORE || var0 == Blocks.NETHER_GOLD_ORE) {
            return 3;
        } else if (var0 == Blocks.IRON_ORE || var0 == Blocks.DEEPSLATE_IRON_ORE) {
            return 4;
        } else if (var0 != Blocks.LAPIS_ORE && var0 != Blocks.DEEPSLATE_LAPIS_ORE) {
            return var0 != Blocks.REDSTONE_ORE && var0 != Blocks.DEEPSLATE_REDSTONE_ORE ? 100 : 6;
        } else {
            return 5;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_fmw();
        this.block = null;
    }

    private void priv_fmw() {
        this.blockPos = null;
        this.direction = null;
        this.vec3d = null;
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (this.render.getValue() && this.blockPos != null && mc.player != null && mc.world != null) {
            BlockState blockstate = mc.world.getBlockState(this.blockPos);
            if (!blockstate.isAir()) {
                VoxelShape voxelshape = blockstate.getOutlineShape(mc.world, this.blockPos);
                Box box = voxelshape.isEmpty() ? new Box(this.blockPos) : voxelshape.getBoundingBox().offset(this.blockPos);
                BoxPipeline.draw(var1, this.bufferAllocator, box, this.renderColor.getValue(), true, true, false, 0.0F, 0.0F, 65, 220);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean flagx = mc.options.attackKey.isPressed();
            if (this.selection.is("Select") && flagx && !this.flag && mc.crosshairTarget instanceof BlockHitResult blockhitresult) {
                BlockState blockstate1 = mc.world.getBlockState(blockhitresult.getBlockPos());
                if (!blockstate1.isAir()) {
                    Block blockx = blockstate1.getBlock();
                    if (blockx != this.block) {
                        this.block = blockx;
                        ChatUtil.addChatMessage("Nuker selected: " + blockx.getName().getString());
                    }
                }
            }

            this.flag = flagx;
            if (this.pauseOnMining.getValue() && flagx) {
                this.priv_fmw();
            } else {
                if (this.protectTool.getValue() && !mc.player.getAbilities().creativeMode) {
                    ItemStack itemstack = mc.player.getMainHandStack();
                    if (itemstack.getMaxDamage() > 0 && itemstack.getMaxDamage() - itemstack.getDamage() < 25) {
                        ChatUtil.addChatMessage("Mining stopped to protect your tool.");
                        this.setEnabled(false);
                        return;
                    }
                }

                if (this.selection.is("Select") && this.block == null) {
                    this.priv_fmw();
                } else if (this.mode.is("Packet")) {
                    this.priv_pmw();
                } else if (!this.mode.is("Fast") || this.timerUtil.isReached(this.delay.getValue().longValue())) {
                    Set set = !this.selection.is("Whitelist") && !this.selection.is("Blacklist") ? Set.of() : this.blocks.resolveBlocks();
                    Vec3d vec3dx = mc.player.getEyePos();
                    float f4 = this.digDistance.getValue();
                    double d0 = (double)f4 * (double)f4;
                    int i = this.noDigUnderSelf.getValue() ? mc.player.getBlockPos().getY() : Integer.MIN_VALUE;
                    if (this.blockPos != null) {
                        BlockState blockstate = mc.world.getBlockState(this.blockPos);
                        if (!this.priv_lmw(this.blockPos, blockstate, vec3dx, d0, i, set)) {
                            this.priv_fmw();
                        } else {
                            Nuker.Data_gn nuker$data_gn = this.priv_ymw(vec3dx, this.blockPos);
                            if (nuker$data_gn == null) {
                                this.priv_fmw();
                            } else {
                                this.direction = nuker$data_gn.side();
                                this.vec3d = nuker$data_gn.pos();
                            }
                        }
                    }

                    if (this.blockPos == null) {
                        Nuker.Data_jb nuker$data_jb = this.priv_wmw(vec3dx, f4, d0, i, set);
                        if (nuker$data_jb == null) {
                            return;
                        }

                        this.blockPos = nuker$data_jb.pos();
                        this.direction = nuker$data_jb.side();
                        this.vec3d = nuker$data_jb.hitPos();
                    }

                    boolean flag1 = true;
                    if (this.rotate.getValue()) {
                        Vec3d vec3d1 = this.vec3d != null ? this.vec3d : Vec3d.ofCenter(this.blockPos);
                        float f = (float)Math.toDegrees(Math.atan2(-(vec3d1.x - vec3dx.x), vec3d1.z - vec3dx.z));
                        float f1 = (float)MathHelper.clamp(
                            -Math.toDegrees(
                                Math.atan2(
                                    vec3d1.y - vec3dx.y,
                                    Math.hypot(vec3d1.x - vec3dx.x, vec3d1.z - vec3dx.z)
                                )
                            ),
                            -90.0,
                            90.0
                        );
                        RotationComponent.update(new Rotation(f, f1), 180.0F, 180.0F, 1, 5);
                        if (this.mode.is("Legit")) {
                            float f2 = Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - f));
                            float f3 = Math.abs(mc.player.getPitch() - f1);
                            flag1 = f2 < 25.0F && f3 < 25.0F;
                        }
                    }

                    if (flag1) {
                        Direction directionx = this.direction != null ? this.direction : priv_aamw(vec3dx, this.blockPos);
                        if (mc.player.getAbilities().creativeMode && this.mode.is("Fast")) {
                            InventoryUtil.sendSequencedPacket(var2x -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.blockPos, directionx, var2x));
                            mc.interactionManager.breakBlock(this.blockPos);
                        } else {
                            int j = Math.max(1, this.digSpeed.getValue().intValue());

                            for (int k = 0; k < j; k++) {
                                mc.interactionManager.updateBlockBreakingProgress(this.blockPos, directionx);
                            }
                        }

                        if (this.swing.getValue()) {
                            mc.player.swingHand(Hand.MAIN_HAND);
                        }

                        if (this.mode.is("Fast")) {
                            this.timerUtil.reset();
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_fmw();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_fmw();
        this.timerUtil.reset();
        this.flag = false;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gn(Direction side, Vec3d pos) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_jb(BlockPos pos, Direction side, Vec3d hitPos) {
    }
}
