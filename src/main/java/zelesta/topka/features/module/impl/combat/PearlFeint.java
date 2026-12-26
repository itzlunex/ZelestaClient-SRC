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
    private static final int INT_VALUE_36 = 20;
    private static final double DOUBLE_VALUE_42 = 1.5;
    private int intValue26;
    private EnderPearlEntity player;
    private boolean flag35;
    private int intValue27;

    private int latencyTicks() {
        ClientPlayNetworkHandler networkHandler = mc.getNetworkHandler();
        PlayerListEntry playerListEntry;
        if (networkHandler != null) {
            playerListEntry = networkHandler.getPlayerListEntry(mc.player.getUuid());
        } else {
            playerListEntry = null;
        }

        int clamped;
        if (playerListEntry != null) {
            int latency = playerListEntry.getLatency();
            int j1 = (latency + 49) / 50;
            clamped = Math.clamp((long)j1, 0, 20);
        } else {
            clamped = 0;
        }

        return clamped;
    }

    private int simulateFlightTicks(EnderPearlEntity player, Vec3d entityPos, Vec3d velocity) {
        Object player2;
        if (player != null) {
            player2 = player;
        } else {
            player2 = mc.player;
        }

        boolean flagx;
        if (player != null && player.hasNoGravity()) {
            flagx = true;
        } else {
            flagx = false;
        }

        Box box;
        if (player != null) {
            box = player.getBoundingBox().offset(entityPos.negate());
        } else {
            box = null;
        }

        int i = 1;
        Vec3d entityPos2 = entityPos;
        Box box1 = box;
        Vec3d velocity2 = velocity;

        int i1;
        while (true) {
            if (i > 20) {
                i1 = 0;
                break;
            }

            BlockPos pos = BlockPos.ofFloored(entityPos2);
            if (!mc.world.getBlockState(pos).isOf(Blocks.BUBBLE_COLUMN)) {
                FluidState fluidState = mc.world.getFluidState(pos);
                boolean isTouchingWater;
                if (i == 1 && player != null) {
                    isTouchingWater = player.isTouchingWater();
                } else {
                    label91: {
                        if (fluidState.isIn(FluidTags.WATER)) {
                            double y = entityPos2.y;
                            int y2 = pos.getY();
                            float height = fluidState.getHeight(mc.world, pos);
                            if (!(y > (double)(height + (float)y2)) && y != (double)(height + (float)y2) && (double)(height + (float)y2) > y) {
                                isTouchingWater = true;
                                break label91;
                            }
                        }

                        isTouchingWater = false;
                    }
                }

                double d1;
                if (!flagx) {
                    d1 = -0.03;
                } else {
                    d1 = 0.0;
                }

                Vec3d vec = velocity2.add(0.0, d1, 0.0);
                double d2;
                if (!isTouchingWater) {
                    d2 = 0.99F;
                } else {
                    d2 = 0.8F;
                }

                Vec3d velocity3 = vec.multiply(d2);
                Vec3d entityPos3 = entityPos2.add(velocity3);
                BlockPos pos2 = BlockPos.ofFloored(entityPos3);
                if (mc.world.isChunkLoaded(pos2.getX() >> 4, pos2.getZ() >> 4)) {
                    label57:
                    if (mc.world
                            .raycast(new RaycastContext(entityPos2, entityPos3, ShapeType.COLLIDER, FluidHandling.NONE, (Entity)player2))
                            .getType()
                        == Type.MISS) {
                        Box box2;
                        if (player == null) {
                            box2 = box1;
                        } else {
                            if (ProjectileUtil.getEntityCollision(
                                    mc.world,
                                    player,
                                    entityPos2,
                                    entityPos3,
                                    box1.offset(entityPos2).stretch(velocity3).expand(1.0),
                                    entity -> entity != mc.player && entity.canBeHitByProjectile()
                                )
                                != null) {
                                break label57;
                            }

                            box2 = box;
                        }

                        i++;
                        entityPos2 = entityPos3;
                        box1 = box2;
                        velocity2 = velocity3;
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

    private void throwPearl(Rotation rotation) {
        Hand mainHand;
        if (!this.isReadyPearl(mc.player.getMainHandStack())) {
            if (!this.isReadyPearl(mc.player.getOffHandStack())) {
                PlayerInventory inventory = mc.player.getInventory();

                for (int i = 0; i < 36; i++) {
                    if (this.isReadyPearl(inventory.getStack(i))) {
                        int selectedSlot = inventory.getSelectedSlot();
                        if (i >= 9) {
                            if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
                                return;
                            }

                            int syncId = mc.player.playerScreenHandler.syncId;
                            mc.interactionManager.clickSlot(syncId, i, selectedSlot, SlotActionType.SWAP, mc.player);

                            MinecraftClient client;
                            try {
                                client = mc;
                            } catch (Throwable throwable) {
                                mc.interactionManager.clickSlot(syncId, i, selectedSlot, SlotActionType.SWAP, mc.player);
                                throw throwable;
                            }

                            if (this.isReadyPearl(client.player.getMainHandStack())) {
                                Hand mainHand2;
                                try {
                                    mainHand2 = Hand.MAIN_HAND;
                                } catch (Throwable throwable) {
                                    mc.interactionManager.clickSlot(syncId, i, selectedSlot, SlotActionType.SWAP, mc.player);
                                    throw throwable;
                                }

                                this.usePearl(mainHand2, rotation);
                            }

                            mc.interactionManager.clickSlot(syncId, i, selectedSlot, SlotActionType.SWAP, mc.player);
                            return;
                        }

                        inventory.setSelectedSlot(i);

                        Hand mainHand2;
                        try {
                            mainHand2 = Hand.MAIN_HAND;
                        } catch (Throwable throwable) {
                            inventory.setSelectedSlot(selectedSlot);
                            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                            throw throwable;
                        }

                        this.usePearl(mainHand2, rotation);
                        inventory.setSelectedSlot(selectedSlot);
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                        return;
                    }
                }

                return;
            }

            mainHand = Hand.OFF_HAND;
        } else {
            mainHand = Hand.MAIN_HAND;
        }

        this.usePearl(mainHand, rotation);
    }

    private void usePearl(Hand mainHand, Rotation rotation) {
        if (mc.player != null && mc.interactionManager != null && mainHand != null && rotation != null) {
            float prevYaw = mc.player.getYaw();
            float prevPitch = mc.player.getPitch();
            this.flag35 = true;

            try {
                mc.player.setYaw(rotation.yaw);
                mc.player.setPitch(rotation.pitch);
                mc.interactionManager.interactItem(mc.player, mainHand);
                mc.player.swingHand(mainHand);
            } finally {
                mc.player.setYaw(prevYaw);
                mc.player.setPitch(prevPitch);
                this.flag35 = false;
            }
        }
    }

    private boolean isReadyPearl(ItemStack mainHandStack) {
        boolean flagx;
        if (mainHandStack.isOf(Items.ENDER_PEARL) && !mc.player.getItemCooldownManager().isCoolingDown(mainHandStack)) {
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
    public void onTick(TickEvent tickEvent) {
        if (nativeModuleGate) {
            this.intValue27++;
            if (mc.world != null && mc.player != null && mc.player.isAlive() && !mc.player.isSpectator()) {
                EnderPearlEntity player = this.player;
                if (player != null) {
                    if (!player.isAlive() || player.getOwner() != mc.player) {
                        this.player = null;
                    } else if (this.intValue26 <= this.intValue27 && mc.currentScreen == null && !mc.player.isUsingItem() && mc.interactionManager != null) {
                        int i = this.simulateFlightTicks(player, player.getEntityPos(), player.getVelocity());
                        int latencyTicks = this.latencyTicks();
                        if (i >= Math.max(1, latencyTicks)) {
                            Vec3d movement = mc.player.getMovement();
                            double d0 = movement.horizontalLengthSquared();
                            if (!(d0 > 2.25) && d0 != 2.25) {
                                double length = Math.sqrt(2.25 - d0);
                                Vec3d vec = new Vec3d(-movement.x, -length, -movement.z);
                                double y;
                                if (!mc.player.isOnGround()) {
                                    y = movement.y;
                                } else {
                                    y = 0.0;
                                }

                                Vec3d velocity = new Vec3d(0.0, -length + y, 0.0);
                                Vec3d entityPos = mc.player.getEyePos().add(0.0, -0.1, 0.0);
                                int k = this.simulateFlightTicks(null, entityPos, velocity);
                                if (k != 0 && i <= latencyTicks + Math.max(1, k + -1)) {
                                    Rotation rotation;
                                    if (!(d0 > 0.0) && d0 == 0.0) {
                                        rotation = new Rotation(mc.player.getYaw(), 90.0F);
                                    } else {
                                        rotation = Rotation.between(Vec3d.ZERO, vec);
                                    }

                                    this.throwPearl(rotation);
                                }
                            }
                        }
                    }
                }
            } else {
                this.resetState();
            }
        }
    }

    private void resetState() {
        this.player = null;
        this.intValue26 = 0;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    public void observeSpawn(EnderPearlEntity player) {
        if (this.intValue26 > this.intValue27 && mc.player != null && player.getOwner() == mc.player) {
            this.player = player;
            this.intValue26 = 0;
        }
    }

    public void observeItemUse(Hand hand) {
        ClientPlayerEntity player = mc.player;
        if (!this.flag35
            && player != null
            && mc.world != null
            && !player.isSpectator()
            && this.isReadyPearl(player.getStackInHand(hand))) {
            int i = this.intValue27;
            int latencyTicks = this.latencyTicks();
            this.intValue26 = i + 20 + latencyTicks;
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
    }

    static {
        PreLaunch.confirmNativeTrust(PearlFeint.class);
    }
}
