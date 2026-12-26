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
    private static final int INT_VALUE_212 = 25;
    private static final float FLOAT_VALUE_164 = 25.0F;
    private final BufferAllocator bufferAllocator54 = new BufferAllocator(1536);
    private final TimerUtil timerUtil16 = new TimerUtil();
    private BlockPos blockPos15;
    private Direction direction;
    private Vec3d vec3d9;
    private Block block;
    private boolean isPressed6;

    public static Nuker get() {
        return Modules.get(Nuker.class);
    }

    private static Direction facingTowards(Vec3d eyePos, BlockPos pos) {
        Vec3d vec = Vec3d.ofCenter(pos);
        Direction facing = Direction.getFacing(
            eyePos.x - vec.x, eyePos.y - vec.y, eyePos.z - vec.z
        );
        return facing != null ? facing : Direction.UP;
    }

    private void findTarget() {
        Set set = !this.selection.is("Whitelist") && !this.selection.is("Blacklist") ? Set.of() : this.blocks.resolveBlocks();
        int i = this.noDigUnderSelf.getValue() ? mc.player.getBlockPos().getY() : Integer.MIN_VALUE;
        float digDistance = this.digDistance.getValue();
        double d0 = (double)digDistance * (double)digDistance;
        Vec3d eyePos = mc.player.getEyePos();
        int digDistance2 = MathHelper.ceil(digDistance);
        int blocksPerTick = this.blocksPerTick.getValue().intValue();
        this.clearTarget();
        BlockPos pos = BlockPos.ofFloored(eyePos);

        for (BlockPos pos2 : BlockPos.iterateOutwards(pos, digDistance2, digDistance2, digDistance2)) {
            if (blocksPerTick <= 0) {
                return;
            }

            BlockState blockState = mc.world.getBlockState(pos2);
            if (this.isMineable(pos2, blockState, eyePos, d0, i, set) && (this.ignoreWalls.getValue() || this.aimAtBlock(eyePos, pos2) != null)) {
                BlockPos pos3 = pos2.toImmutable();
                Direction direction = facingTowards(eyePos, pos3);
                if (this.blockPos15 == null) {
                    this.blockPos15 = pos3;
                    this.direction = direction;
                }

                InventoryUtil.sendSequencedPacket(var2x -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos3, direction, var2x));
                if (mc.player.getAbilities().creativeMode) {
                    mc.interactionManager.breakBlock(pos3);
                } else {
                    InventoryUtil.sendSequencedPacket(var2x -> new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos3, direction, var2x));
                }

                if (this.swing.getValue()) {
                    mc.player.swingHand(Hand.MAIN_HAND);
                }

                blocksPerTick--;
            }
        }
    }

    private Nuker.Data_jb searchTarget(Vec3d eyePos, float digDistance, double var3, int var5, Set<Block> set) {
        int digDistance2 = MathHelper.ceil(digDistance);
        BlockPos pos = BlockPos.ofFloored(eyePos);
        Nuker.Data_jb data = null;
        double maxValue = Double.MAX_VALUE;

        for (BlockPos pos2 : BlockPos.iterateOutwards(pos, digDistance2, digDistance2, digDistance2)) {
            BlockState blockState = mc.world.getBlockState(pos2);
            if (this.isMineable(pos2, blockState, eyePos, var3, var5, set)) {
                Nuker.Data_gn data2 = this.aimAtBlock(eyePos, pos2);
                if (data2 != null) {
                    double squaredDistance = eyePos.squaredDistanceTo(data2.pos());
                    double squaredDistance2 = squaredDistance;
                    if (this.orePriority.getValue()) {
                        int j = orePriority(blockState.getBlock());
                        if (j < 100) {
                            squaredDistance2 = (double)j * 1000.0 + squaredDistance;
                        } else {
                            squaredDistance2 = 100000.0 + squaredDistance;
                        }
                    }

                    if (squaredDistance2 < maxValue) {
                        maxValue = squaredDistance2;
                        data = new Nuker.Data_jb(pos2.toImmutable(), data2.side(), data2.pos());
                    }
                }
            }
        }

        return data;
    }

    private boolean isMineable(BlockPos pos, BlockState blockState, Vec3d eyePos, double var4, int var6, Set<Block> set) {
        if (pos.getY() < var6) {
            return false;
        } else if (!blockState.isAir() && !(blockState.getBlock() instanceof FluidBlock)) {
            Block block = blockState.getBlock();
            if (block != Blocks.BEDROCK && block != Blocks.BARRIER && block != Blocks.END_PORTAL_FRAME) {
                if (blockState.getHardness(mc.world, pos) < 0.0F) {
                    return false;
                } else if (eyePos.squaredDistanceTo(Vec3d.ofCenter(pos)) > var4) {
                    return false;
                } else {
                    return !this.matchesSelection(block, set) ? false : !this.avoidLava.getValue() || !this.isNextToLava(pos);
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private Nuker.Data_gn aimAtBlock(Vec3d eyePos, BlockPos pos) {
        Vec3d pos2 = Vec3d.ofCenter(pos);
        if (this.ignoreWalls.getValue()) {
            return new Nuker.Data_gn(facingTowards(eyePos, pos), pos2);
        } else {
            BlockHitResult hit = mc.world.raycast(new RaycastContext(eyePos, pos2, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
            if (hit.getType() == Type.BLOCK && hit.getBlockPos().equals(pos)) {
                return new Nuker.Data_gn(hit.getSide(), hit.getPos());
            } else {
                Box box = new Box(pos).expand(-0.08);
                Vec3d[] vecs = new Vec3d[]{
                    new Vec3d(box.minX, pos2.y, pos2.z),
                    new Vec3d(box.maxX, pos2.y, pos2.z),
                    new Vec3d(pos2.x, box.minY, pos2.z),
                    new Vec3d(pos2.x, box.maxY, pos2.z),
                    new Vec3d(pos2.x, pos2.y, box.minZ),
                    new Vec3d(pos2.x, pos2.y, box.maxZ),
                    new Vec3d(box.minX, box.minY, box.minZ),
                    new Vec3d(box.maxX, box.minY, box.minZ),
                    new Vec3d(box.minX, box.maxY, box.minZ),
                    new Vec3d(box.maxX, box.maxY, box.minZ),
                    new Vec3d(box.minX, box.minY, box.maxZ),
                    new Vec3d(box.maxX, box.minY, box.maxZ),
                    new Vec3d(box.minX, box.maxY, box.maxZ),
                    new Vec3d(box.maxX, box.maxY, box.maxZ)
                };

                for (Vec3d vec : vecs) {
                    BlockHitResult hit2 = mc.world
                        .raycast(new RaycastContext(eyePos, vec, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
                    if (hit2.getType() == Type.BLOCK && hit2.getBlockPos().equals(pos)) {
                        return new Nuker.Data_gn(hit2.getSide(), hit2.getPos());
                    }
                }

                return null;
            }
        }
    }

    private boolean isNextToLava(BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (mc.world.getBlockState(pos.offset(direction)).getBlock() == Blocks.LAVA) {
                return true;
            }
        }

        return false;
    }

    private boolean matchesSelection(Block block, Set<Block> set) {
        String selection = this.selection.getValue();

        return switch (selection) {
            case "Select" -> block == this.block;
            case "Whitelist" -> set.contains(block);
            case "Blacklist" -> !set.contains(block);
            default -> true;
        };
    }

    private static int orePriority(Block block) {
        if (block == Blocks.ANCIENT_DEBRIS) {
            return 0;
        } else if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) {
            return 1;
        } else if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) {
            return 2;
        } else if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE) {
            return 3;
        } else if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) {
            return 4;
        } else if (block != Blocks.LAPIS_ORE && block != Blocks.DEEPSLATE_LAPIS_ORE) {
            return block != Blocks.REDSTONE_ORE && block != Blocks.DEEPSLATE_REDSTONE_ORE ? 100 : 6;
        } else {
            return 5;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.clearTarget();
        this.block = null;
    }

    private void clearTarget() {
        this.blockPos15 = null;
        this.direction = null;
        this.vec3d9 = null;
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (this.render.getValue() && this.blockPos15 != null && mc.player != null && mc.world != null) {
            BlockState blockState = mc.world.getBlockState(this.blockPos15);
            if (!blockState.isAir()) {
                VoxelShape outlineShape = blockState.getOutlineShape(mc.world, this.blockPos15);
                Box box = outlineShape.isEmpty() ? new Box(this.blockPos15) : outlineShape.getBoundingBox().offset(this.blockPos15);
                BoxPipeline.draw(renderEvent, this.bufferAllocator54, box, this.renderColor.getValue(), true, true, false, 0.0F, 0.0F, 65, 220);
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            boolean isPressed = mc.options.attackKey.isPressed();
            if (this.selection.is("Select") && isPressed && !this.isPressed6 && mc.crosshairTarget instanceof BlockHitResult hit) {
                BlockState blockState = mc.world.getBlockState(hit.getBlockPos());
                if (!blockState.isAir()) {
                    Block block = blockState.getBlock();
                    if (block != this.block) {
                        this.block = block;
                        ChatUtil.addChatMessage("Nuker selected: " + block.getName().getString());
                    }
                }
            }

            this.isPressed6 = isPressed;
            if (this.pauseOnMining.getValue() && isPressed) {
                this.clearTarget();
            } else {
                if (this.protectTool.getValue() && !mc.player.getAbilities().creativeMode) {
                    ItemStack mainHandStack = mc.player.getMainHandStack();
                    if (mainHandStack.getMaxDamage() > 0 && mainHandStack.getMaxDamage() - mainHandStack.getDamage() < 25) {
                        ChatUtil.addChatMessage("Mining stopped to protect your tool.");
                        this.setEnabled(false);
                        return;
                    }
                }

                if (this.selection.is("Select") && this.block == null) {
                    this.clearTarget();
                } else if (this.mode.is("Packet")) {
                    this.findTarget();
                } else if (!this.mode.is("Fast") || this.timerUtil16.isReached(this.delay.getValue().longValue())) {
                    Set set = !this.selection.is("Whitelist") && !this.selection.is("Blacklist") ? Set.of() : this.blocks.resolveBlocks();
                    Vec3d eyePos = mc.player.getEyePos();
                    float digDistance = this.digDistance.getValue();
                    double d0 = (double)digDistance * (double)digDistance;
                    int i = this.noDigUnderSelf.getValue() ? mc.player.getBlockPos().getY() : Integer.MIN_VALUE;
                    if (this.blockPos15 != null) {
                        BlockState blockState = mc.world.getBlockState(this.blockPos15);
                        if (!this.isMineable(this.blockPos15, blockState, eyePos, d0, i, set)) {
                            this.clearTarget();
                        } else {
                            Nuker.Data_gn data = this.aimAtBlock(eyePos, this.blockPos15);
                            if (data == null) {
                                this.clearTarget();
                            } else {
                                this.direction = data.side();
                                this.vec3d9 = data.pos();
                            }
                        }
                    }

                    if (this.blockPos15 == null) {
                        Nuker.Data_jb data = this.searchTarget(eyePos, digDistance, d0, i, set);
                        if (data == null) {
                            return;
                        }

                        this.blockPos15 = data.pos();
                        this.direction = data.side();
                        this.vec3d9 = data.hitPos();
                    }

                    boolean flag1 = true;
                    if (this.rotate.getValue()) {
                        Vec3d vec = this.vec3d9 != null ? this.vec3d9 : Vec3d.ofCenter(this.blockPos15);
                        float angle = (float)Math.toDegrees(Math.atan2(-(vec.x - eyePos.x), vec.z - eyePos.z));
                        float clamped = (float)MathHelper.clamp(
                            -Math.toDegrees(
                                Math.atan2(
                                    vec.y - eyePos.y,
                                    Math.hypot(vec.x - eyePos.x, vec.z - eyePos.z)
                                )
                            ),
                            -90.0,
                            90.0
                        );
                        RotationComponent.update(new Rotation(angle, clamped), 180.0F, 180.0F, 1, 5);
                        if (this.mode.is("Legit")) {
                            float f2 = Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - angle));
                            float f3 = Math.abs(mc.player.getPitch() - clamped);
                            flag1 = f2 < 25.0F && f3 < 25.0F;
                        }
                    }

                    if (flag1) {
                        Direction direction = this.direction != null ? this.direction : facingTowards(eyePos, this.blockPos15);
                        if (mc.player.getAbilities().creativeMode && this.mode.is("Fast")) {
                            InventoryUtil.sendSequencedPacket(var2x -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.blockPos15, direction, var2x));
                            mc.interactionManager.breakBlock(this.blockPos15);
                        } else {
                            int digSpeed = Math.max(1, this.digSpeed.getValue().intValue());

                            for (int k = 0; k < digSpeed; k++) {
                                mc.interactionManager.updateBlockBreakingProgress(this.blockPos15, direction);
                            }
                        }

                        if (this.swing.getValue()) {
                            mc.player.swingHand(Hand.MAIN_HAND);
                        }

                        if (this.mode.is("Fast")) {
                            this.timerUtil16.reset();
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.clearTarget();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.clearTarget();
        this.timerUtil16.reset();
        this.isPressed6 = false;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gn(Direction side, Vec3d pos) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_jb(BlockPos pos, Direction side, Vec3d hitPos) {
    }
}
