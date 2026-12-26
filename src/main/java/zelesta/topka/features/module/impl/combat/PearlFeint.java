package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.fluid.FluidState;
import net.minecraft.world.RaycastContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;

@ModuleInfo(
    name = "PearlFeint",
    desc = "Double pearl feint",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public final class PearlFeint extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final int INT_VALUE = 20;
    private static final double DOUBLE_VALUE = 1.5;
    private int intValue;
    private EnderPearlEntity enderPearlEntity;
    private boolean flag;
    private int intValue2;

    private int priv_idt() {
        ClientPlayNetworkHandler clientplaynetworkhandler = mc.getNetworkHandler();
        PlayerListEntry playerlistentry;
        if (clientplaynetworkhandler != null) {
            playerlistentry = clientplaynetworkhandler.getPlayerListEntry(mc.player.getUuid());
        } else {
            playerlistentry = null;
        }

        int i2;
        if (playerlistentry != null) {
            int i = playerlistentry.getLatency();
            int j1 = (i + 49) / 50;
            i2 = Math.clamp((long)j1, 0, 20);
        } else {
            i2 = 0;
        }

        return i2;
    }

    private int priv_edt(EnderPearlEntity var1, Vec3d var2, Vec3d var3) {
        Object object;
        if (var1 != null) {
            object = var1;
        } else {
            object = mc.player;
        }

        boolean flagx;
        if (var1 != null && var1.hasNoGravity()) {
            flagx = true;
        } else {
            flagx = false;
        }

        Box box;
        if (var1 != null) {
            box = var1.getBoundingBox().offset(var2.negate());
        } else {
            box = null;
        }

        int i = 1;
        Vec3d vec3d = var2;
        Box box1 = box;
        Vec3d vec3d1 = var3;

        int i1;
        while (true) {
            if (i > 20) {
                i1 = 0;
                break;
            }

            BlockPos blockpos = BlockPos.ofFloored(vec3d);
            if (!mc.world.getBlockState(blockpos).isOf(Blocks.BUBBLE_COLUMN)) {
                FluidState fluidstate = mc.world.getFluidState(blockpos);
                boolean flag1;
                if (i == 1 && var1 != null) {
                    flag1 = var1.isTouchingWater();
                } else {
                    label91: {
                        if (fluidstate.isIn(FluidTags.WATER)) {
                            double d0 = vec3d.y;
                            int l = blockpos.getY();
                            float f = fluidstate.getHeight(mc.world, blockpos);
                            if (!(d0 > (double)(f + (float)l)) && d0 != (double)(f + (float)l) && (double)(f + (float)l) > d0) {
                                flag1 = true;
                                break label91;
                            }
                        }

                        flag1 = false;
                    }
                }

                double d1;
                if (!flagx) {
                    d1 = -0.03;
                } else {
                    d1 = 0.0;
                }

                Vec3d vec3d2 = vec3d1.add(0.0, d1, 0.0);
                double d2;
                if (!flag1) {
                    d2 = 0.99F;
                } else {
                    d2 = 0.8F;
                }

                Vec3d vec3d3 = vec3d2.multiply(d2);
                Vec3d vec3d4 = vec3d.add(vec3d3);
                BlockPos blockpos1 = BlockPos.ofFloored(vec3d4);
                if (mc.world.isChunkLoaded(blockpos1.getX() >> 4, blockpos1.getZ() >> 4)) {
                    label57:
                    if (mc.world
                            .raycast(new RaycastContext(vec3d, vec3d4, ShapeType.COLLIDER, FluidHandling.NONE, (Entity)object))
                            .getType()
                        == Type.MISS) {
                        Box box2;
                        if (var1 == null) {
                            box2 = box1;
                        } else {
                            if (ProjectileUtil.getEntityCollision(
                                    mc.world,
                                    var1,
                                    vec3d,
                                    vec3d4,
                                    box1.offset(vec3d).stretch(vec3d3).expand(1.0),
                                    var0 -> var0 != mc.player && var0.canBeHitByProjectile()
                                )
                                != null) {
                                break label57;
                            }

                            box2 = box;
                        }

                        i++;
                        vec3d = vec3d4;
                        box1 = box2;
                        vec3d1 = vec3d3;
                        continue;
                    }

                    i1 = i;
                    break;
                }
            }

            i1 = 0;
            break;
        }

        return i1;
    }

    private void priv_udt(Rotation var1) {
        Hand hand2;
        if (!this.priv_vdt(mc.player.getMainHandStack())) {
            if (!this.priv_vdt(mc.player.getOffHandStack())) {
                PlayerInventory playerinventory = mc.player.getInventory();

                for (int i = 0; i < 36; i++) {
                    if (this.priv_vdt(playerinventory.getStack(i))) {
                        int l = playerinventory.getSelectedSlot();
                        if (i >= 9) {
                            if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
                                return;
                            }

                            int k1 = mc.player.playerScreenHandler.syncId;
                            mc.interactionManager.clickSlot(k1, i, l, SlotActionType.SWAP, mc.player);

                            MinecraftClient minecraftclient;
                            try {
                                minecraftclient = mc;
                            } catch (Throwable var11) {
                                mc.interactionManager.clickSlot(k1, i, l, SlotActionType.SWAP, mc.player);
                                throw var11;
                            }

                            if (this.priv_vdt(minecraftclient.player.getMainHandStack())) {
                                Hand hand;
                                try {
                                    hand = Hand.MAIN_HAND;
                                } catch (Throwable var10) {
                                    mc.interactionManager.clickSlot(k1, i, l, SlotActionType.SWAP, mc.player);
                                    throw var10;
                                }

                                this.priv_odt(hand, var1);
                            }

                            mc.interactionManager.clickSlot(k1, i, l, SlotActionType.SWAP, mc.player);
                            return;
                        }

                        playerinventory.setSelectedSlot(i);

                        Hand hand1;
                        try {
                            hand1 = Hand.MAIN_HAND;
                        } catch (Throwable var12) {
                            playerinventory.setSelectedSlot(l);
                            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(l));
                            throw var12;
                        }

                        this.priv_odt(hand1, var1);
                        playerinventory.setSelectedSlot(l);
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(l));
                        return;
                    }
                }

                return;
            }

            hand2 = Hand.OFF_HAND;
        } else {
            hand2 = Hand.MAIN_HAND;
        }

        this.priv_odt(hand2, var1);
    }

    private void priv_odt(Hand var1, Rotation var2) {
        if (mc.player != null && mc.interactionManager != null && var1 != null && var2 != null) {
            float prevYaw = mc.player.getYaw();
            float prevPitch = mc.player.getPitch();
            this.flag = true;

            try {
                mc.player.setYaw(var2.yaw);
                mc.player.setPitch(var2.pitch);
                mc.interactionManager.interactItem(mc.player, var1);
                mc.player.swingHand(var1);
            } finally {
                mc.player.setYaw(prevYaw);
                mc.player.setPitch(prevPitch);
                this.flag = false;
            }
        }
    }

    private boolean priv_vdt(ItemStack var1) {
        boolean flagx;
        if (var1.isOf(Items.ENDER_PEARL) && !mc.player.getItemCooldownManager().isCoolingDown(var1)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    public static PearlFeint get() {
        return Modules.get(PearlFeint.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (nativeModuleGate) {
            this.intValue2++;
            if (mc.world != null && mc.player != null && mc.player.isAlive() && !mc.player.isSpectator()) {
                EnderPearlEntity enderpearlentity = this.enderPearlEntity;
                if (enderpearlentity != null) {
                    if (!enderpearlentity.isAlive() || enderpearlentity.getOwner() != mc.player) {
                        this.enderPearlEntity = null;
                    } else if (this.intValue <= this.intValue2 && mc.currentScreen == null && !mc.player.isUsingItem() && mc.interactionManager != null) {
                        int i = this.priv_edt(enderpearlentity, enderpearlentity.getEntityPos(), enderpearlentity.getVelocity());
                        int j = this.priv_idt();
                        if (i >= Math.max(1, j)) {
                            Vec3d vec3d = mc.player.getMovement();
                            double d0 = vec3d.horizontalLengthSquared();
                            if (!(d0 > 2.25) && d0 != 2.25) {
                                double d1 = Math.sqrt(2.25 - d0);
                                Vec3d vec3d1 = new Vec3d(-vec3d.x, -d1, -vec3d.z);
                                double d2;
                                if (!mc.player.isOnGround()) {
                                    d2 = vec3d.y;
                                } else {
                                    d2 = 0.0;
                                }

                                Vec3d vec3d2 = new Vec3d(0.0, -d1 + d2, 0.0);
                                Vec3d vec3d3 = mc.player.getEyePos().add(0.0, -0.1, 0.0);
                                int k = this.priv_edt(null, vec3d3, vec3d2);
                                if (k != 0 && i <= j + Math.max(1, k + -1)) {
                                    Rotation rotation;
                                    if (!(d0 > 0.0) && d0 == 0.0) {
                                        rotation = new Rotation(mc.player.getYaw(), 90.0F);
                                    } else {
                                        rotation = Rotation.between(Vec3d.ZERO, vec3d1);
                                    }

                                    this.priv_udt(rotation);
                                }
                            }
                        }
                    }
                }
            } else {
                this.priv_gdt();
            }
        }
    }

    private void priv_gdt() {
        this.enderPearlEntity = null;
        this.intValue = 0;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_gdt();
    }

    public void observeSpawn(EnderPearlEntity var1) {
        if (this.intValue > this.intValue2 && mc.player != null && var1.getOwner() == mc.player) {
            this.enderPearlEntity = var1;
            this.intValue = 0;
        }
    }

    public void observeItemUse(Hand var1) {
        ClientPlayerEntity clientplayerentity = mc.player;
        if (!this.flag
            && clientplayerentity != null
            && mc.world != null
            && !clientplayerentity.isSpectator()
            && this.priv_vdt(clientplayerentity.getStackInHand(var1))) {
            int i = this.intValue2;
            int l = this.priv_idt();
            this.intValue = i + 20 + l;
        }
    }

    @Override
    public void onDisable() {
        this.priv_gdt();
    }

    static {
        PreLaunch.confirmNativeTrust(PearlFeint.class);
    }
}
