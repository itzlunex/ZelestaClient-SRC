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
    private SpawnerScan spawnerScan;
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

    public void begin(MinecraftClient var1, ClientPlayerEntity var2, BaseSites.Site var3, SpawnerScan var4, ChunkRect var5) {
        this.site = var3;
        this.spawnerScan = var4;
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
        if (var1.world != null) {
            this.priv_vha(var1.world, var3, true);
            Vec3d vec3d = var2.getEntityPos();
            this.list2.addAll(var4.of(var3, SpawnerScan.Kind.OWN));
            this.list2.addAll(var4.of(var3, SpawnerScan.Kind.DOUBT));
            this.list2.removeIf(var1x -> var5 != null && var5.shut(var1x.x(), var1x.z()));
            this.list2.sort(Comparator.comparingDouble(var1x -> var1x.away(vec3d)));
            if (this.damage != CrystalScan.Damage.CLEAR) {
                this.list.clear();
                this.list2.clear();
                this.working = false;
            }
        }
    }

    public void stop(MinecraftClient var1) {
        this.working = false;
        this.flag = false;
        this.blockPos2 = null;
        this.blockPos = null;
        if (var1.player != null && var1.currentScreen instanceof HandledScreen) {
            var1.player.closeHandledScreen();
        }
    }

    public PillarUpTask.Finish finish(MinecraftClient var1, BaseSites.Site var2, boolean var3) {
        this.working = false;
        this.flag = false;
        if (var1.player != null && var1.currentScreen instanceof HandledScreen) {
            var1.player.closeHandledScreen();
        }

        if (var1.world == null) {
            return PillarUpTask.Finish.UNSURE;
        } else {
            if (this.damage == CrystalScan.Damage.CLEAR) {
                this.priv_vha(var1.world, var2, false);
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
                    return this.intValue12 <= 0 && this.intValue3 <= 0 && !var2.certain() ? PillarUpTask.Finish.UNSURE : PillarUpTask.Finish.WHOLE;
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

    public boolean owns(Screen var1) {
        return this.working && var1 instanceof HandledScreen;
    }

    public void now(BaseSites.Site var1) {
        this.site = var1;
    }

    public void tick(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, DigDownTask var4, BotControls var5) {
        if (this.working && var1.world != null) {
            if (++this.intValue8 > 2000) {
                var4.stop();
                this.working = false;
            } else if (this.flag) {
                this.priv_bbha(var1, var2);
                var5.keys(false, false, false, false, false, false);
            } else {
                this.touching = !this.list2.isEmpty();
                boolean flagx = !this.list2.isEmpty();
                BlockPos blockpos;
                if (flagx) {
                    SpawnerScan.All spawnerscan$all = this.list2.get(0);
                    blockpos = new BlockPos(spawnerscan$all.x(), spawnerscan$all.y(), spawnerscan$all.z());
                } else {
                    if (this.blockPos == null) {
                        this.blockPos = this.priv_fha(var1.world, var2);
                    }

                    blockpos = this.blockPos;
                }

                if (blockpos == null) {
                    this.working = false;
                } else if (!flagx && BlockTypes.of(var1.world.getBlockState(blockpos)) == 0) {
                    this.priv_lha(blockpos);
                } else {
                    BlockHitResult blockhitresult1 = flagx ? null : priv_yha(var1.world, var2, blockpos);
                    boolean flag1 = flagx
                        ? var2.getEyePos().distanceTo(Vec3d.ofCenter(blockpos)) <= 4.2 && priv_aaha(var1.world, var2, blockpos)
                        : blockhitresult1 != null;
                    if (!flag1) {
                        this.priv_pha(var1, var2, var3, var4, var5, blockpos, flagx);
                    } else {
                        var4.stop();
                        this.blockPos2 = null;
                        this.intValue10 = this.intValue11 = 0;
                        var5.keys(false, false, false, false, var2.isTouchingWater(), false);
                        if (flagx) {
                            var5.lookAt(var2, Vec3d.ofCenter(blockpos), true);
                            SpawnerScan.All spawnerscan$all1 = this.list2.remove(0);
                            boolean flag3 = var1.world.getBlockState(blockpos).isOf(Blocks.SPAWNER);
                            this.spawnerScan.touched(spawnerscan$all1, flag3);
                            if (flag3) {
                                this.intValue12++;
                            }

                            this.touching = !this.list2.isEmpty();
                        } else {
                            boolean var10000;
                            label94: {
                                var5.lookAt(var2, blockhitresult1.getPos(), true);
                                this.intValue9++;
                                if (var1.crosshairTarget instanceof BlockHitResult blockhitresult
                                    && blockhitresult.getType() == Type.BLOCK
                                    && priv_nha(var1.world, blockhitresult.getBlockPos(), blockpos)) {
                                    var10000 = true;
                                    break label94;
                                }

                                var10000 = false;
                            }

                            boolean flag2x = var10000;
                            if (this.intValue9 >= 4 && (flag2x || this.intValue9 >= 15)) {
                                if (this.intValue9 <= 45 && var1.interactionManager != null && !var2.isSneaking()) {
                                    BlockHitResult blockhitresult2 = flag2x ? (BlockHitResult)var1.crosshairTarget : blockhitresult1;
                                    var1.interactionManager.interactBlock(var2, Hand.MAIN_HAND, blockhitresult2);
                                    var2.swingHand(Hand.MAIN_HAND);
                                    this.flag = true;
                                    this.intValue7 = 0;
                                    this.intValue9 = 0;
                                } else if (this.intValue9 > 45) {
                                    this.priv_lha(blockpos);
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

    private void priv_lha(BlockPos var1) {
        this.list.remove(var1);
        this.set.add(var1);
        this.blockPos = null;
        this.intValue9 = 0;
        this.intValue10 = this.intValue11 = 0;
    }

    private static BlockHitResult priv_yha(ClientWorld var0, ClientPlayerEntity var1, BlockPos var2) {
        Vec3d vec3d = var1.getEyePos();
        Vec3d vec3d1 = Vec3d.ofCenter(var2);
        if (vec3d.distanceTo(vec3d1) > 4.8) {
            return null;
        } else {
            BlockHitResult blockhitresult = null;
            double d0 = Double.MAX_VALUE;

            for (Direction direction : Direction.values()) {
                for (double d1 : new double[]{0.0, -0.28, 0.28}) {
                    double d2 = 0.43;
                    double d3 = direction == Direction.UP ? 0.37 : 0.49;
                    Vec3d vec3d2 = vec3d1.add(
                        (double)direction.getOffsetX() * d2 + (direction.getOffsetX() == 0 ? d1 : 0.0),
                        (double)direction.getOffsetY() * d3,
                        (double)direction.getOffsetZ() * d2 + (direction.getOffsetX() != 0 ? d1 : 0.0)
                    );
                    double d4 = vec3d.distanceTo(vec3d2);
                    if (!(d4 > 4.2) && !(d4 >= d0)) {
                        Vec3d vec3d3 = vec3d2.add(vec3d2.subtract(vec3d).normalize().multiply(0.2));
                        BlockHitResult blockhitresult1 = var0.raycast(new RaycastContext(vec3d, vec3d3, ShapeType.OUTLINE, FluidHandling.NONE, var1));
                        if (blockhitresult1.getType() == Type.BLOCK && priv_nha(var0, blockhitresult1.getBlockPos(), var2)) {
                            blockhitresult = blockhitresult1;
                            d0 = d4;
                        }
                    }
                }
            }

            return blockhitresult;
        }
    }

    private static boolean priv_oha(ClientWorld var0, BlockPos var1, BlockState var2) {
        return ChestBlock.isChestBlocked(var0, var1)
            ? false
            : var2.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE
                || !ChestBlock.isChestBlocked(var0, var1.offset(ChestBlock.getFacing(var2)));
    }

    public boolean touching() {
        return this.touching;
    }

    private void priv_bbha(MinecraftClient var1, ClientPlayerEntity var2) {
        this.intValue7++;
        if (var1.currentScreen instanceof HandledScreen && var2.currentScreenHandler != var2.playerScreenHandler) {
            ScreenHandler screenhandler = var2.currentScreenHandler;
            int i = 0;
            boolean flagx = false;

            for (Slot slot : screenhandler.slots) {
                if (slot.inventory != var2.getInventory()) {
                    ItemStack itemstack = slot.getStack();
                    if (!itemstack.isEmpty()) {
                        flagx = true;
                        i += worth(Registries.ITEM.getId(itemstack.getItem()).getPath());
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
                    this.priv_lha(this.blockPos);
                }

                var2.closeHandledScreen();
                this.flag = false;
            }
        } else if (this.intValue7 > 24) {
            this.flag = false;
            if (this.blockPos != null) {
                this.priv_lha(this.blockPos);
            }
        }
    }

    private void priv_vha(ClientWorld var1, BaseSites.Site var2, boolean var3) {
        int i = MathHelper.floor(var2.x());
        int j = MathHelper.floor(var2.y());
        int k = MathHelper.floor(var2.z());
        CrystalScan crystalscan = new CrystalScan();
        ArrayList<BlockPos> arraylist = new ArrayList<>();
        int l = 0;
        int i1 = 0;
        boolean flagx = false;
        Mutable mutable = new Mutable();

        for (int j1 = -14; j1 <= 14; j1++) {
            for (int k1 = -24; k1 <= 24; k1++) {
                for (int l1 = -24; l1 <= 24; l1++) {
                    mutable.set(i + l1, j + j1, k + k1);
                    if (!var1.isOutOfHeightLimit(mutable)) {
                        if (!var1.isChunkLoaded(mutable.getX() >> 4, mutable.getZ() >> 4)) {
                            if (Math.abs(l1) <= 9 && Math.abs(k1) <= 9) {
                                flagx = true;
                            }
                        } else {
                            BlockState blockstate = var1.getBlockState(mutable);
                            Block block = blockstate.getBlock();
                            boolean flag1 = block instanceof ChestBlock || block instanceof BarrelBlock || block instanceof ShulkerBoxBlock;
                            int i2 = blockstate.isAir()
                                ? 1
                                : (blockstate.isOf(Blocks.OBSIDIAN) ? 4 : (flag1 ? 3 : (blockstate.isOpaqueFullCube() ? 2 : 5)));
                            crystalscan.put(l1, j1, k1, (byte)i2);
                            if (!blockstate.isAir()) {
                                if (block instanceof ShulkerBoxBlock) {
                                    BlockPos blockpos = mutable.offset((Direction)blockstate.get(ShulkerBoxBlock.FACING));
                                    if (var1.getBlockState(blockpos).getCollisionShape(var1, blockpos).isEmpty()) {
                                        arraylist.add(mutable.toImmutable());
                                    } else {
                                        l++;
                                    }
                                } else if (block instanceof BeaconBlock) {
                                    i1++;
                                } else if (block instanceof BarrelBlock) {
                                    arraylist.add(mutable.toImmutable());
                                } else if (block instanceof ChestBlock && blockstate.get(ChestBlock.CHEST_TYPE) != ChestType.RIGHT) {
                                    if (!(block instanceof TrappedChestBlock) && priv_oha(var1, mutable, blockstate)) {
                                        arraylist.add(mutable.toImmutable());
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

        for (Entity entity : var1.getEntitiesByClass(
            Entity.class,
            box,
            var0 -> var0.isAlive()
                    && (var0 instanceof EndCrystalEntity || var0 instanceof ItemEntity itementity && itementity.getStack().isOf(Items.END_CRYSTAL))
        )) {
            crystalscan.crystal(entity.getBlockX() - i, entity.getBlockY() - j, entity.getBlockZ() - k, entity instanceof ItemEntity);
        }

        this.damage = crystalscan.reason();
        this.flag2 = flagx;
        this.intValue2 = l;
        this.intValue3 = i1;
        if (var3) {
            arraylist.sort(Comparator.comparingDouble(var3x -> var3x.getSquaredDistance((double)i, (double)j, (double)k)));
            if (arraylist.size() > 40) {
                arraylist.subList(40, arraylist.size()).clear();
            }

            this.list.clear();
            this.list.addAll(arraylist);
            this.intValue = arraylist.size();
        }
    }

    private double priv_gha(ClientWorld var1, BlockPos var2, BlockPos var3) {
        Block block = var1.getBlockState(var3).getBlock();
        double d0 = 8.0;
        int i = 0;

        for (BlockPos blockpos : this.set) {
            d0 = Math.min(d0, Math.sqrt(blockpos.getSquaredDistance(var3)));
            if (var1.getBlockState(blockpos).isOf(block)) {
                i++;
            }
        }

        return Math.sqrt(var3.getSquaredDistance(var2)) + 5.0 * (double)i - 1.2 * d0 - (block instanceof ShulkerBoxBlock ? 16.0 : 0.0);
    }

    private BlockPos priv_fha(ClientWorld var1, ClientPlayerEntity var2) {
        BlockPos blockpos = null;
        double d0 = Double.MAX_VALUE;
        BlockPos blockpos1 = var2.getBlockPos();

        for (BlockPos blockpos2 : this.list) {
            double d1 = this.priv_gha(var1, blockpos1, blockpos2);
            if (d1 < d0) {
                d0 = d1;
                blockpos = blockpos2;
            }
        }

        return blockpos;
    }

    private static boolean priv_aaha(ClientWorld var0, ClientPlayerEntity var1, BlockPos var2) {
        Vec3d vec3d = var1.getEyePos();
        BlockHitResult blockhitresult = var0.raycast(new RaycastContext(vec3d, Vec3d.ofCenter(var2), ShapeType.OUTLINE, FluidHandling.NONE, var1));
        return blockhitresult.getBlockPos().equals(var2) || blockhitresult.getType() == Type.MISS;
    }

    private static boolean priv_nha(ClientWorld var0, BlockPos var1, BlockPos var2) {
        if (var1.equals(var2)) {
            return true;
        } else {
            BlockState blockstate = var0.getBlockState(var2);
            return blockstate.getBlock() instanceof ChestBlock
                && blockstate.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE
                && var1.equals(var2.offset(ChestBlock.getFacing(blockstate)));
        }
    }

    private static BlockPos priv_mha(ClientPlayerEntity var0, BlockPos var1, int var2) {
        ArrayList<BlockPos> arraylist = new ArrayList<>(List.of(var1.north(), var1.south(), var1.west(), var1.east()));
        Vec3d vec3d = var0.getEntityPos();
        arraylist.sort(
            Comparator.comparingDouble(
                var1x -> Math.abs((double)var1x.getX() + 0.5 - vec3d.x)
                        + Math.abs((double)var1x.getY() - vec3d.y)
                        + Math.abs((double)var1x.getZ() + 0.5 - vec3d.z)
            )
        );
        arraylist.add(var1.up());
        return arraylist.get(Math.min(var2, arraylist.size() - 1));
    }

    public static int worth(String var0) {
        if (var0.equals("end_crystal") || var0.equals("obsidian")) {
            return 0;
        } else if (!SET_2.contains(var0) && !var0.endsWith("shulker_box") && !var0.startsWith("netherite_")) {
            return !SET.contains(var0) && !var0.endsWith("_sapling") && !var0.endsWith("_leaves") ? 1 : 0;
        } else {
            return 100;
        }
    }

    private void priv_wha(BlockPos var1, boolean var2) {
        this.intValue10 = this.intValue11 = 0;
        if (var2) {
            if (!this.list2.isEmpty()) {
                this.list2.remove(0);
            }
        } else {
            this.priv_lha(var1);
        }
    }

    public static int enough(int var0) {
        return Math.clamp((long)(4 + (var0 - 8) / 5), 4, 9);
    }

    private void priv_pha(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, DigDownTask var4, BotControls var5, BlockPos var6, boolean var7) {
        this.intValue9 = 0;
        if (++this.intValue10 > 500) {
            var4.stop();
            this.priv_wha(var6, var7);
        } else {
            if (var4.state() == DigDownTask.Mode_qw.IDLE || !var6.equals(this.blockPos2)) {
                BlockPos blockpos = this.intValue11 >= 2 ? priv_mha(var2, var6, this.intValue11 - 2) : var6;
                this.blockPos2 = var6;
                var4.to(var2, var3, blockpos.getX(), blockpos.getY(), blockpos.getZ(), this.intValue11 >= 2 ? 0 : 3);
            }

            var4.tick(var1, var2, var3, var5);
            if (var4.state() == DigDownTask.Mode_qw.STUCK || var4.state() == DigDownTask.Mode_qw.THERE) {
                var4.stop();
                this.blockPos2 = null;
                if (++this.intValue11 >= 6) {
                    this.priv_wha(var6, var7);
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
