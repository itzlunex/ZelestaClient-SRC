package zelesta.topka.features.module.impl.player.basefinder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TrappedChestBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.block.BarrelBlock;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.impl.utils.cave.BlockTypes;

@Environment(EnvType.CLIENT)
public final class PillarUpTask {
    private static final Set<String> SET = Set.of(
        "stone",
        "cobblestone",
        "deepslate",
        "cobbled_deepslate",
        "tuff",
        "dirt",
        "coarse_dirt",
        "grass_block",
        "gravel",
        "sand",
        "red_sand",
        "sandstone",
        "granite",
        "diorite",
        "andesite",
        "calcite",
        "netherrack",
        "clay_ball",
        "flint",
        "stick",
        "rotten_flesh",
        "spider_eye",
        "poisonous_potato",
        "wheat_seeds",
        "beetroot_seeds",
        "melon_seeds",
        "pumpkin_seeds",
        "bowl",
        "snowball",
        "egg",
        "feather",
        "kelp",
        "bamboo",
        "cactus",
        "torch",
        "ladder",
        "furnace",
        "crafting_table",
        "chest",
        "hopper",
        "leather_boots",
        "leather_helmet",
        "stone_pickaxe",
        "stone_sword",
        "stone_axe",
        "stone_shovel",
        "wooden_pickaxe",
        "wooden_sword",
        "wooden_axe",
        "wooden_shovel",
        "wooden_hoe",
        "stone_hoe",
        "glass_bottle",
        "string",
        "ink_sac",
        "vine",
        "moss_block",
        "pointed_dripstone",
        "dripstone_block",
        "cobweb"
    );
    private static final Set<String> SET_2 = Set.of(
        "spawner",
        "beacon",
        "elytra",
        "totem_of_undying",
        "nether_star",
        "netherite_ingot",
        "netherite_block",
        "netherite_scrap",
        "ancient_debris",
        "enchanted_golden_apple",
        "diamond_block",
        "emerald_block",
        "gold_block",
        "iron_block",
        "mace",
        "heavy_core",
        "trident",
        "netherite_upgrade_smithing_template",
        "dragon_egg",
        "dragon_head",
        "conduit",
        "heart_of_the_sea"
    );
    private static final double DOUBLE_VALUE = 4.2;
    private static final int INT_VALUE = 24;
    private static final int INT_VALUE_2 = 40;
    private static final int INT_VALUE_3 = 2000;
    private static final int INT_VALUE_4 = 4;
    private static final int INT_VALUE_5 = 45;
    private static final int INT_VALUE_6 = 500;
    private static final int INT_VALUE_7 = 2;
    private static final int INT_VALUE_8 = 9;
    private BaseSites.Site site;
    private final List<BlockPos> list = new ArrayList<>();
    private final Set<BlockPos> set = new HashSet<>();
    private final List<SpawnerScan.All> list2 = new ArrayList<>();
    private SpawnerScan spawners;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private int intValue4;
    private int intValue5;
    private int intValue6;
    private boolean working;
    private boolean flag;
    private boolean flag2;
    private int intValue7;
    private int intValue8;
    private int intValue9;
    private int intValue10;
    private int intValue11;
    private boolean touching;
    private int intValue12;
    private BlockPos blockPos;
    private BlockPos blockPos2;
    private CrystalScan.Damage damage = CrystalScan.Damage.CLEAR;

    public boolean working() {
        return this.working;
    }

    public void begin(MinecraftClient client, ClientPlayerEntity player, BaseSites.Site site, SpawnerScan spawners, ChunkRect chunkRect) {
        this.site = site;
        this.spawners = spawners;
        this.list.clear();
        this.set.clear();
        this.list2.clear();
        this.intValue = this.intValue2 = this.intValue3 = this.intValue4 = this.intValue5 = this.intValue6 = this.intValue12 = 0;
        this.intValue8 = this.intValue9 = this.intValue10 = this.intValue11 = 0;
        this.flag = false;
        this.flag2 = false;
        this.touching = false;
        this.blockPos2 = null;
        this.blockPos = null;
        this.damage = CrystalScan.Damage.CLEAR;
        this.working = true;
        if (client.world != null) {
            this.collectTargets(client.world, site, true);
            Vec3d entityPos = player.getEntityPos();
            this.list2.addAll(spawners.of(site, SpawnerScan.Kind.OWN));
            this.list2.addAll(spawners.of(site, SpawnerScan.Kind.DOUBT));
            this.list2.removeIf(all -> chunkRect != null && chunkRect.shut(all.x(), all.z()));
            this.list2.sort(Comparator.comparingDouble(all -> all.away(entityPos)));
            if (this.damage != CrystalScan.Damage.CLEAR) {
                this.list.clear();
                this.list2.clear();
                this.working = false;
            }
        }
    }

    public void stop(MinecraftClient client) {
        this.working = false;
        this.flag = false;
        this.blockPos2 = null;
        this.blockPos = null;
        if (client.player != null && client.currentScreen instanceof HandledScreen) {
            client.player.closeHandledScreen();
        }
    }

    public PillarUpTask.Finish finish(MinecraftClient client, BaseSites.Site site, boolean var3) {
        this.working = false;
        this.flag = false;
        if (client.player != null && client.currentScreen instanceof HandledScreen) {
            client.player.closeHandledScreen();
        }

        if (client.world == null) {
            return PillarUpTask.Finish.UNSURE;
        } else {
            if (this.damage == CrystalScan.Damage.CLEAR) {
                this.collectTargets(client.world, site, false);
            }

            if (this.damage != CrystalScan.Damage.CLEAR) {
                return PillarUpTask.Finish.RAIDED;
            } else if (this.flag2) {
                return PillarUpTask.Finish.UNSURE;
            } else if (var3) {
                return PillarUpTask.Finish.WHOLE;
            } else {
                int i = this.list.size();
                int j = Math.max(this.intValue, this.intValue4 + i);
                int k = Math.min(j, enough(j));
                if (this.intValue4 == 0 && this.intValue == 0) {
                    return this.intValue12 <= 0 && this.intValue3 <= 0 && !site.certain() ? PillarUpTask.Finish.UNSURE : PillarUpTask.Finish.WHOLE;
                } else if (this.intValue4 < k) {
                    return i > 0 ? PillarUpTask.Finish.LOOK : PillarUpTask.Finish.UNSURE;
                } else if (this.intValue4 == 0) {
                    return PillarUpTask.Finish.UNSURE;
                } else {
                    return (this.intValue5 * 2 <= this.intValue4 || this.intValue6 < Math.max(8, this.intValue4 * 3))
                            && this.intValue12 <= 0
                            && this.intValue3 <= 0
                        ? PillarUpTask.Finish.RAIDED
                        : PillarUpTask.Finish.WHOLE;
                }
            }
        }
    }

    public boolean owns(Screen screen) {
        return this.working && screen instanceof HandledScreen;
    }

    public void now(BaseSites.Site site) {
        this.site = site;
    }

    public void tick(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, DigDownTask digDownTask, BotControls botControls) {
        if (this.working && client.world != null) {
            if (++this.intValue8 > 2000) {
                digDownTask.stop();
                this.working = false;
            } else if (this.flag) {
                this.lootContainer(client, player);
                botControls.keys(false, false, false, false, false, false);
            } else {
                this.touching = !this.list2.isEmpty();
                boolean flagx = !this.list2.isEmpty();
                BlockPos pos;
                if (flagx) {
                    SpawnerScan.All all = this.list2.get(0);
                    pos = new BlockPos(all.x(), all.y(), all.z());
                } else {
                    if (this.blockPos == null) {
                        this.blockPos = this.nearestTarget(client.world, player);
                    }

                    pos = this.blockPos;
                }

                if (pos == null) {
                    this.working = false;
                } else if (!flagx && BlockTypes.of(client.world.getBlockState(pos)) == 0) {
                    this.skipTarget(pos);
                } else {
                    BlockHitResult visibleHit = flagx ? null : findVisibleHit(client.world, player, pos);
                    boolean flag1 = flagx
                        ? player.getEyePos().distanceTo(Vec3d.ofCenter(pos)) <= 4.2 && isVisible(client.world, player, pos)
                        : visibleHit != null;
                    if (!flag1) {
                        this.digTowards(client, player, supplies, digDownTask, botControls, pos, flagx);
                    } else {
                        digDownTask.stop();
                        this.blockPos2 = null;
                        this.intValue10 = this.intValue11 = 0;
                        botControls.keys(false, false, false, false, player.isTouchingWater(), false);
                        if (flagx) {
                            botControls.lookAt(player, Vec3d.ofCenter(pos), true);
                            SpawnerScan.All all = this.list2.remove(0);
                            boolean isOf = client.world.getBlockState(pos).isOf(Blocks.SPAWNER);
                            this.spawners.touched(all, isOf);
                            if (isOf) {
                                this.intValue12++;
                            }

                            this.touching = !this.list2.isEmpty();
                        } else {
                            boolean var10000;
                            label94: {
                                botControls.lookAt(player, visibleHit.getPos(), true);
                                this.intValue9++;
                                if (client.crosshairTarget instanceof BlockHitResult hit
                                    && hit.getType() == Type.BLOCK
                                    && isSameContainer(client.world, hit.getBlockPos(), pos)) {
                                    var10000 = true;
                                    break label94;
                                }

                                var10000 = false;
                            }

                            boolean flag2x = var10000;
                            if (this.intValue9 >= 4 && (flag2x || this.intValue9 >= 15)) {
                                if (this.intValue9 <= 45 && client.interactionManager != null && !player.isSneaking()) {
                                    BlockHitResult hit = flag2x ? (BlockHitResult)client.crosshairTarget : visibleHit;
                                    client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit);
                                    player.swingHand(Hand.MAIN_HAND);
                                    this.flag = true;
                                    this.intValue7 = 0;
                                    this.intValue9 = 0;
                                } else if (this.intValue9 > 45) {
                                    this.skipTarget(pos);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public CrystalScan.Damage damage() {
        return this.damage;
    }

    private void skipTarget(BlockPos pos) {
        this.list.remove(pos);
        this.set.add(pos);
        this.blockPos = null;
        this.intValue9 = 0;
        this.intValue10 = this.intValue11 = 0;
    }

    private static BlockHitResult findVisibleHit(ClientWorld world, ClientPlayerEntity player, BlockPos pos) {
        Vec3d eyePos = player.getEyePos();
        Vec3d vec = Vec3d.ofCenter(pos);
        if (eyePos.distanceTo(vec) > 4.8) {
            return null;
        } else {
            BlockHitResult hit = null;
            double maxValue = Double.MAX_VALUE;

            for (Direction direction : Direction.values()) {
                for (double d1 : new double[]{0.0, -0.28, 0.28}) {
                    double d2 = 0.43;
                    double d3 = direction == Direction.UP ? 0.37 : 0.49;
                    Vec3d vec2 = vec.add(
                        (double)direction.getOffsetX() * d2 + (direction.getOffsetX() == 0 ? d1 : 0.0),
                        (double)direction.getOffsetY() * d3,
                        (double)direction.getOffsetZ() * d2 + (direction.getOffsetX() != 0 ? d1 : 0.0)
                    );
                    double distance = eyePos.distanceTo(vec2);
                    if (!(distance > 4.2) && !(distance >= maxValue)) {
                        Vec3d vec3 = vec2.add(vec2.subtract(eyePos).normalize().multiply(0.2));
                        BlockHitResult hit2 = world.raycast(new RaycastContext(eyePos, vec3, ShapeType.OUTLINE, FluidHandling.NONE, player));
                        if (hit2.getType() == Type.BLOCK && isSameContainer(world, hit2.getBlockPos(), pos)) {
                            hit = hit2;
                            maxValue = distance;
                        }
                    }
                }
            }

            return hit;
        }
    }

    private static boolean canOpenChest(ClientWorld world, BlockPos pos, BlockState blockState) {
        return ChestBlock.isChestBlocked(world, pos)
            ? false
            : blockState.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE
                || !ChestBlock.isChestBlocked(world, pos.offset(ChestBlock.getFacing(blockState)));
    }

    public boolean touching() {
        return this.touching;
    }

    private void lootContainer(MinecraftClient client, ClientPlayerEntity player) {
        this.intValue7++;
        if (client.currentScreen instanceof HandledScreen && player.currentScreenHandler != player.playerScreenHandler) {
            ScreenHandler currentScreenHandler = player.currentScreenHandler;
            int i = 0;
            boolean flagx = false;

            for (Slot slot : currentScreenHandler.slots) {
                if (slot.inventory != player.getInventory()) {
                    ItemStack stack = slot.getStack();
                    if (!stack.isEmpty()) {
                        flagx = true;
                        i += worth(Registries.ITEM.getId(stack.getItem()).getPath());
                    }
                }
            }

            if (this.intValue7 >= 5 || flagx && this.intValue7 >= 3) {
                this.intValue4++;
                if (i >= 3) {
                    this.intValue5++;
                }

                this.intValue6 = this.intValue6 + Math.min(i, 8);
                if (this.blockPos != null) {
                    this.skipTarget(this.blockPos);
                }

                player.closeHandledScreen();
                this.flag = false;
            }
        } else if (this.intValue7 > 24) {
            this.flag = false;
            if (this.blockPos != null) {
                this.skipTarget(this.blockPos);
            }
        }
    }

    private void collectTargets(ClientWorld world, BaseSites.Site site, boolean var3) {
        int i = MathHelper.floor(site.x());
        int j = MathHelper.floor(site.y());
        int k = MathHelper.floor(site.z());
        CrystalScan crystalScan = new CrystalScan();
        ArrayList<BlockPos> list = new ArrayList<>();
        int l = 0;
        int i1 = 0;
        boolean flagx = false;
        Mutable mutable = new Mutable();

        for (int j1 = -14; j1 <= 14; j1++) {
            for (int k1 = -24; k1 <= 24; k1++) {
                for (int l1 = -24; l1 <= 24; l1++) {
                    mutable.set(i + l1, j + j1, k + k1);
                    if (!world.isOutOfHeightLimit(mutable)) {
                        if (!world.isChunkLoaded(mutable.getX() >> 4, mutable.getZ() >> 4)) {
                            if (Math.abs(l1) <= 9 && Math.abs(k1) <= 9) {
                                flagx = true;
                            }
                        } else {
                            BlockState blockState = world.getBlockState(mutable);
                            Block block = blockState.getBlock();
                            boolean flag1 = block instanceof ChestBlock || block instanceof BarrelBlock || block instanceof ShulkerBoxBlock;
                            int i2 = blockState.isAir()
                                ? 1
                                : (blockState.isOf(Blocks.OBSIDIAN) ? 4 : (flag1 ? 3 : (blockState.isOpaqueFullCube() ? 2 : 5)));
                            crystalScan.put(l1, j1, k1, (byte)i2);
                            if (!blockState.isAir()) {
                                if (block instanceof ShulkerBoxBlock) {
                                    BlockPos pos = mutable.offset((Direction)blockState.get(ShulkerBoxBlock.FACING));
                                    if (world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()) {
                                        list.add(mutable.toImmutable());
                                    } else {
                                        l++;
                                    }
                                } else if (block instanceof BeaconBlock) {
                                    i1++;
                                } else if (block instanceof BarrelBlock) {
                                    list.add(mutable.toImmutable());
                                } else if (block instanceof ChestBlock && blockState.get(ChestBlock.CHEST_TYPE) != ChestType.RIGHT) {
                                    if (!(block instanceof TrappedChestBlock) && canOpenChest(world, mutable, blockState)) {
                                        list.add(mutable.toImmutable());
                                    } else {
                                        l++;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Box box = new Box(new BlockPos(i, j, k)).expand(24.0, 14.0, 24.0);

        for (Entity entity : world.getEntitiesByClass(
            Entity.class,
            box,
            entity2 -> entity2.isAlive()
                    && (entity2 instanceof EndCrystalEntity || entity2 instanceof ItemEntity itemEntity && itemEntity.getStack().isOf(Items.END_CRYSTAL))
        )) {
            crystalScan.crystal(entity.getBlockX() - i, entity.getBlockY() - j, entity.getBlockZ() - k, entity instanceof ItemEntity);
        }

        this.damage = crystalScan.reason();
        this.flag2 = flagx;
        this.intValue2 = l;
        this.intValue3 = i1;
        if (var3) {
            list.sort(Comparator.comparingDouble(pos -> pos.getSquaredDistance((double)i, (double)j, (double)k)));
            if (list.size() > 40) {
                list.subList(40, list.size()).clear();
            }

            this.list.clear();
            this.list.addAll(list);
            this.intValue = list.size();
        }
    }

    private double towerScore(ClientWorld world, BlockPos blockPos, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        double d0 = 8.0;
        int i = 0;

        for (BlockPos pos2 : this.set) {
            d0 = Math.min(d0, Math.sqrt(pos2.getSquaredDistance(pos)));
            if (world.getBlockState(pos2).isOf(block)) {
                i++;
            }
        }

        return Math.sqrt(pos.getSquaredDistance(blockPos)) + 5.0 * (double)i - 1.2 * d0 - (block instanceof ShulkerBoxBlock ? 16.0 : 0.0);
    }

    private BlockPos nearestTarget(ClientWorld world, ClientPlayerEntity player) {
        BlockPos pos = null;
        double maxValue = Double.MAX_VALUE;
        BlockPos blockPos = player.getBlockPos();

        for (BlockPos pos2 : this.list) {
            double maxValue2 = this.towerScore(world, blockPos, pos2);
            if (maxValue2 < maxValue) {
                maxValue = maxValue2;
                pos = pos2;
            }
        }

        return pos;
    }

    private static boolean isVisible(ClientWorld world, ClientPlayerEntity player, BlockPos pos) {
        Vec3d eyePos = player.getEyePos();
        BlockHitResult hit = world.raycast(new RaycastContext(eyePos, Vec3d.ofCenter(pos), ShapeType.OUTLINE, FluidHandling.NONE, player));
        return hit.getBlockPos().equals(pos) || hit.getType() == Type.MISS;
    }

    private static boolean isSameContainer(ClientWorld world, BlockPos blockPos, BlockPos pos) {
        if (blockPos.equals(pos)) {
            return true;
        } else {
            BlockState blockState = world.getBlockState(pos);
            return blockState.getBlock() instanceof ChestBlock
                && blockState.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE
                && blockPos.equals(pos.offset(ChestBlock.getFacing(blockState)));
        }
    }

    private static BlockPos standPositionNear(ClientPlayerEntity player, BlockPos pos, int var2) {
        ArrayList<BlockPos> list = new ArrayList<>(List.of(pos.north(), pos.south(), pos.west(), pos.east()));
        Vec3d entityPos = player.getEntityPos();
        list.sort(
            Comparator.comparingDouble(
                pos2 -> Math.abs((double)pos2.getX() + 0.5 - entityPos.x)
                        + Math.abs((double)pos2.getY() - entityPos.y)
                        + Math.abs((double)pos2.getZ() + 0.5 - entityPos.z)
            )
        );
        list.add(pos.up());
        return list.get(Math.min(var2, list.size() - 1));
    }

    public static int worth(String path) {
        if (path.equals("end_crystal") || path.equals("obsidian")) {
            return 0;
        } else if (!SET_2.contains(path) && !path.endsWith("shulker_box") && !path.startsWith("netherite_")) {
            return !SET.contains(path) && !path.endsWith("_sapling") && !path.endsWith("_leaves") ? 1 : 0;
        } else {
            return 100;
        }
    }

    private void finishTarget(BlockPos pos, boolean var2) {
        this.intValue10 = this.intValue11 = 0;
        if (var2) {
            if (!this.list2.isEmpty()) {
                this.list2.remove(0);
            }
        } else {
            this.skipTarget(pos);
        }
    }

    public static int enough(int var0) {
        return Math.clamp((long)(4 + (var0 - 8) / 5), 4, 9);
    }

    private void digTowards(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, DigDownTask digDownTask, BotControls botControls, BlockPos pos, boolean var7) {
        this.intValue9 = 0;
        if (++this.intValue10 > 500) {
            digDownTask.stop();
            this.finishTarget(pos, var7);
        } else {
            if (digDownTask.state() == DigDownTask.Mode_qw.IDLE || !pos.equals(this.blockPos2)) {
                BlockPos pos2 = this.intValue11 >= 2 ? standPositionNear(player, pos, this.intValue11 - 2) : pos;
                this.blockPos2 = pos;
                digDownTask.to(player, supplies, pos2.getX(), pos2.getY(), pos2.getZ(), this.intValue11 >= 2 ? 0 : 3);
            }

            digDownTask.tick(client, player, supplies, botControls);
            if (digDownTask.state() == DigDownTask.Mode_qw.STUCK || digDownTask.state() == DigDownTask.Mode_qw.THERE) {
                digDownTask.stop();
                this.blockPos2 = null;
                if (++this.intValue11 >= 6) {
                    this.finishTarget(pos, var7);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Finish {
        WHOLE,
        RAIDED,
        LOOK,
        UNSURE;
    }
}
