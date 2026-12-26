package zelesta.topka.features.module.impl.player.basefinder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.topka.features.module.impl.utils.cave.BlockTypes;

@Environment(EnvType.CLIENT)
public final class FlyTask {
    private static final int INT_VALUE = 60;
    private static final int INT_VALUE_2 = 14;
    private static final int INT_VALUE_3 = 60;
    private final AutoTotemTask autoTotemTask = new AutoTotemTask();
    private FlyTask.Mode_rb state = FlyTask.Mode_rb.IDLE;
    private String why = "";
    private double doubleValue;
    private double doubleValue2;
    private double doubleValue3;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private double doubleValue4;
    private boolean flag;
    private boolean isGliding;
    private double doubleValue5;
    private double doubleValue6;
    private int intValue4;
    private int intValue5;
    private int intValue6 = 1;
    private int intValue7;
    private int intValue8 = 1;
    private BlockPos blockPos;

    public boolean working() {
        return this.state == FlyTask.Mode_rb.WALKING || this.state == FlyTask.Mode_rb.FLYING || this.state == FlyTask.Mode_rb.LANDING;
    }

    public boolean landing() {
        return this.state == FlyTask.Mode_rb.LANDING;
    }

    public double x() {
        return this.doubleValue;
    }

    public void to(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, boolean elytra, double x, double z, double var9) {
        this.stop(client);
        this.doubleValue = x;
        this.doubleValue2 = z;
        this.doubleValue3 = var9;
        this.intValue = 0;
        this.intValue2 = 0;
        this.intValue3 = 0;
        this.doubleValue5 = player.getX();
        this.doubleValue6 = player.getZ();
        this.intValue4 = 0;
        double d0 = this.left(player);
        if (elytra
            && supplies.gliding
            && supplies.elytraUses >= 40
            && supplies.rockets >= 3
            && d0 > 90.0
            && client.world != null
            && (player.isGliding() || player.isTouchingWater() || openSky(client.world, player))) {
            this.state = FlyTask.Mode_rb.FLYING;
            this.doubleValue4 = this.terrainHeightAhead(client.world, player);
        } else {
            this.state = FlyTask.Mode_rb.WALKING;
        }
    }

    public void stop(MinecraftClient client) {
        this.autoTotemTask.stop(client);
        this.state = FlyTask.Mode_rb.IDLE;
        this.why = "";
        this.flag = false;
        this.isGliding = false;
        this.intValue7 = 0;
        this.intValue5 = 0;
    }

    public FlyTask.Mode_rb state() {
        return this.state;
    }

    public double z() {
        return this.doubleValue2;
    }

    public double left(ClientPlayerEntity player) {
        return Math.hypot(this.doubleValue - player.getX(), this.doubleValue2 - player.getZ());
    }

    public void tick(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, BotControls botControls) {
        this.intValue++;
        if (client.world != null && this.working()) {
            if (this.state == FlyTask.Mode_rb.WALKING) {
                this.tickGliding(client.world, player, botControls);
            } else {
                this.tickTakeoff(client, player, supplies, botControls);
            }
        }
    }

    public String why() {
        return this.why;
    }

    private void fail(String why) {
        this.state = FlyTask.Mode_rb.FAILED;
        this.why = why;
    }

    public static boolean openSky(ClientWorld world, ClientPlayerEntity player) {
        BlockPos pos = player.getBlockPos().up(2);

        for (int i = 0; i < 28; i++) {
            BlockState blockState = world.getBlockState(pos.up(i));
            if (!blockState.getCollisionShape(world, pos.up(i)).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private void tickGliding(ClientWorld world, ClientPlayerEntity player, BotControls botControls) {
        double d0 = this.left(player);
        if (d0 <= this.doubleValue3) {
            this.state = FlyTask.Mode_rb.THERE;
            botControls.keys(false, false, false, false, false, false);
        } else {
            if (this.intValue - this.intValue4 >= 60) {
                double length = Math.hypot(player.getX() - this.doubleValue5, player.getZ() - this.doubleValue6);
                this.intValue4 = this.intValue;
                this.doubleValue5 = player.getX();
                this.doubleValue6 = player.getZ();
                if (length < 2.0) {
                    this.intValue6 = -this.intValue6;
                    this.intValue5 = 30;
                    if (++this.intValue7 > 6) {
                        this.fail("no way there");
                        return;
                    }
                }
            }

            float yaw = BotControls.yawTo(player.getX(), player.getZ(), this.doubleValue, this.doubleValue2);
            if (this.intValue5 > 0) {
                this.intValue5--;
                yaw += 75.0F * (float)this.intValue6;
            }

            for (int i = 0; i < 5; i++) {
                BlockPos pos = positionAhead(player, yaw, 1.4);
                byte b0 = BlockTypes.of(world.getBlockState(pos.down()));
                byte b1 = BlockTypes.of(world.getBlockState(pos));
                byte b2 = BlockTypes.of(world.getBlockState(pos.down(2)));
                boolean flagx = b1 == 9 || b0 == 9 || b2 == 9 && b0 == 0;
                boolean flag1 = b0 == 0 && b2 == 0 && BlockTypes.of(world.getBlockState(pos.down(3))) == 0;
                if (!flagx && !flag1) {
                    break;
                }

                yaw += 50.0F * (float)this.intValue6;
            }

            BlockPos blockPos = player.getBlockPos();
            BlockPos pos = positionAhead(player, yaw, 0.9);
            boolean flag2x = !world.getBlockState(pos).getCollisionShape(world, pos).isEmpty();
            boolean flag3 = flag2x
                && world.getBlockState(pos.up()).getCollisionShape(world, pos.up()).isEmpty()
                && world.getBlockState(blockPos.up(2)).getCollisionShape(world, blockPos.up(2)).isEmpty();
            boolean flag4 = player.isTouchingWater() || player.isInLava();
            botControls.look(yaw, 6.0F);
            botControls.walk(player, yaw, flag4 || flag3 && player.isOnGround() || player.horizontalCollision && player.isOnGround(), false);
            if (flag2x && !flag3 && player.horizontalCollision && this.intValue5 == 0) {
                this.intValue6 = -this.intValue6;
                this.intValue5 = 20;
            }

            if (player.isTouchingWater() && world.getFluidState(blockPos.up()).isIn(FluidTags.WATER)) {
                botControls.keys(true, false, false, false, true, false);
            }
        }
    }

    public void pace(String pace) {
        this.intValue8 = pace.equals("Fast") ? 2 : (pace.equals("Save fireworks") ? 0 : 1);
    }

    public boolean flying() {
        return this.state == FlyTask.Mode_rb.FLYING || this.state == FlyTask.Mode_rb.LANDING;
    }

    private double terrainHeightAhead(ClientWorld world, ClientPlayerEntity player) {
        double d0 = Math.toRadians((double)BotControls.yawTo(player.getX(), player.getZ(), this.doubleValue, this.doubleValue2));
        int bottomY = world.getBottomY();

        for (int j = 0; j <= 12; j++) {
            int k = MathHelper.floor(player.getX() - Math.sin(d0) * (double)j * 8.0);
            int l = MathHelper.floor(player.getZ() + Math.cos(d0) * (double)j * 8.0);
            if (world.getChunkManager().getWorldChunk(k >> 4, l >> 4, false) != null) {
                bottomY = Math.max(bottomY, world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, k, l));
            }
        }

        double d1 = (double)(world.getBottomY() + world.getHeight() - 8);
        return Math.min(d1, Math.max((double)bottomY + 22.0, player.getY() + 12.0));
    }

    public void land(ClientPlayerEntity player) {
        this.state = FlyTask.Mode_rb.LANDING;
        this.doubleValue = player.getX();
        this.doubleValue2 = player.getZ();
        this.doubleValue3 = 3.0;
        this.flag = true;
        this.isGliding = player.isGliding();
    }

    private void useRocket(MinecraftClient client, ClientPlayerEntity player, Supplies supplies) {
        if (client.interactionManager != null) {
            int rocketSlot = supplies.rocketSlot;
            Hand mainHand = Hand.MAIN_HAND;
            if (rocketSlot == 40) {
                mainHand = Hand.OFF_HAND;
            } else {
                if (rocketSlot >= 9) {
                    InventoryActions.toHotbar(client, player, rocketSlot, supplies.hotbarRoom(player));
                    this.intValue3 = 4;
                    return;
                }

                if (rocketSlot < 0) {
                    return;
                }

                InventoryActions.select(player, rocketSlot);
            }

            if (mainHand == Hand.MAIN_HAND && player.getInventory().getSelectedSlot() != rocketSlot) {
                this.intValue3 = 1;
            } else {
                client.interactionManager.interactItem(player, mainHand);
                player.swingHand(mainHand);
                this.intValue3 = 14;
            }
        }
    }

    private double heightAboveGround(ClientWorld world, ClientPlayerEntity player) {
        BlockHitResult hit = world.raycast(
            new RaycastContext(player.getEntityPos(), player.getEntityPos().add(0.0, -80.0, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, player)
        );
        return hit.getType() == Type.BLOCK ? player.getY() - hit.getPos().y : 80.0;
    }

    public static BlockPos dry(ClientWorld world, int var1, int var2, int var3, boolean var4, SearchedArea searchedArea) {
        for (int b0 = 0; b0 <= var3; b0 += 6) {
            int i = b0 == 0 ? 1 : Math.max(8, b0 / 2);

            for (int j = 0; j < i; j++) {
                double d0 = (Math.PI * 2) * (double)j / (double)i;
                int x = var1 + (int)Math.round(Math.cos(d0) * (double)b0);
                int z = var2 + (int)Math.round(Math.sin(d0) * (double)b0);
                if (searchedArea == null || searchedArea.contains((double)x, (double)z)) {
                    if (world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false) == null) {
                        if (b0 == 0) {
                            return new BlockPos(x, 0, z);
                        }
                    } else {
                        int topY = world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, x, z);
                        BlockPos pos = new BlockPos(x, topY - 1, z);
                        if (!world.getFluidState(pos).isIn(FluidTags.WATER)
                            && !world.getFluidState(pos).isIn(FluidTags.LAVA)) {
                            return new BlockPos(x, topY, z);
                        }
                    }
                }
            }

            if (var4) {
                break;
            }
        }

        return null;
    }

    private void updateLanding(ClientPlayerEntity player, double var2) {
        if (!(var2 <= this.doubleValue3 + 30.0) && this.state != FlyTask.Mode_rb.LANDING) {
            this.state = FlyTask.Mode_rb.WALKING;
            this.isGliding = false;
            this.flag = false;
            this.intValue = 0;
        } else {
            this.state = FlyTask.Mode_rb.THERE;
        }
    }

    private static BlockPos positionAhead(ClientPlayerEntity player, float angle, double var2) {
        double yaw = Math.toRadians((double)angle);
        return BlockPos.ofFloored(player.getX() - Math.sin(yaw) * var2, player.getY(), player.getZ() + Math.cos(yaw) * var2);
    }

    private void tickTakeoff(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, BotControls botControls) {
        double d0 = this.left(player);
        float yaw = BotControls.yawTo(player.getX(), player.getZ(), this.doubleValue, this.doubleValue2);
        if (!player.isGliding()) {
            if (!player.isOnGround() && !player.isTouchingWater()) {
                if (this.isGliding) {
                    this.updateLanding(player, d0);
                } else {
                    botControls.look(yaw, -35.0F);
                    botControls.keys(false, false, false, false, false, false);
                    if (++this.intValue2 >= 3 && player.getVelocity().y < 0.0 && player.checkGliding()) {
                        player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, Mode.START_FALL_FLYING));
                    }

                    if (this.intValue2 > 40) {
                        this.fail("could not take off");
                    }
                }
            } else if (!this.isGliding && (!this.flag || this.intValue <= 60)) {
                if (!supplies.gliding) {
                    this.fail("no elytra on");
                } else {
                    if (!this.isGliding && !this.flag && this.autoTotemTask.can(player, supplies)) {
                        botControls.look(yaw, -38.0F);
                        botControls.keys(false, false, false, false, false, false);
                        if (this.autoTotemTask.tick(client, player, supplies, this.intValue > 4)) {
                            return;
                        }
                    }

                    if (this.intValue > 180) {
                        this.fail("could not take off");
                    } else {
                        botControls.look(yaw, -50.0F);
                        botControls.keys(false, false, false, false, true, false);
                        this.flag = true;
                        this.intValue2 = 0;
                    }
                }
            } else {
                this.updateLanding(player, d0);
            }
        } else {
            this.autoTotemTask.stop(client);
            this.isGliding = true;
            this.flag = true;
            botControls.keys(false, false, false, false, false, false);
            Vec3d velocity = player.getVelocity();
            double d1 = velocity.horizontalLength();
            boolean flagx = this.state == FlyTask.Mode_rb.LANDING || d0 <= this.doubleValue3 + 70.0 || supplies.rockets < 1 && d1 < 0.9 || supplies.elytraUses < 12;
            if (flagx && this.state == FlyTask.Mode_rb.FLYING && d0 > this.doubleValue3 + 70.0) {
                this.state = FlyTask.Mode_rb.LANDING;
            }

            if (d0 <= this.doubleValue3 + 70.0) {
                this.state = FlyTask.Mode_rb.LANDING;
            }

            double d2 = this.heightAboveGround(client.world, player);
            float clamped;
            if (flagx) {
                double d3 = Math.min(d2, 60.0);
                double angle = Math.toDegrees(Math.atan2(d3, Math.max(d0, 12.0)));
                clamped = (float)MathHelper.clamp(angle * 1.3, 6.0, 38.0);
                if (d0 < 14.0 || d2 < 6.0) {
                    clamped = Math.min(clamped, 16.0F);
                }
            } else if (player.getY() < this.doubleValue4 - 4.0) {
                clamped = -34.0F;
            } else if (player.getY() > this.doubleValue4 + 14.0) {
                clamped = 12.0F;
            } else {
                clamped = -6.0F;
            }

            Vec3d vec = velocity.lengthSquared() > 0.04 ? velocity.normalize() : player.getRotationVec(1.0F);
            double d4 = Math.min(48.0, 10.0 + velocity.length() * 14.0);
            BlockHitResult hit = client.world
                .raycast(
                    new RaycastContext(
                        player.getEyePos(), player.getEyePos().add(vec.multiply(d4)), ShapeType.COLLIDER, FluidHandling.NONE, player
                    )
                );
            if (hit.getType() == Type.BLOCK
                && (!flagx || !(d0 < 20.0) || !(hit.getPos().y < player.getY() - 3.0))) {
                clamped = -42.0F;
            }

            botControls.lookFast(yaw, clamped);
            if (this.intValue3 > 0) {
                this.intValue3--;
            }

            double d6 = this.intValue8 == 2 ? 1.9 : (this.intValue8 == 0 ? 1.0 : 1.45);
            if (!flagx && this.intValue3 == 0 && d1 < d6 && supplies.rockets > 0) {
                this.useRocket(client, player, supplies);
            }

            if (this.state == FlyTask.Mode_rb.LANDING && d2 < 2.5 && player.isOnGround()) {
                this.updateLanding(player, d0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_rb {
        IDLE,
        WALKING,
        FLYING,
        LANDING,
        THERE,
        FAILED;
    }
}
