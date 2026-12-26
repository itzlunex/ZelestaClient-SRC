package zelesta.topka.features.module.impl.movement;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.world.GameMode;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import zelesta.mixins.PlayerListEntryAccessor;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Phase",
    desc = "Phase through blocks",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Phase extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Clip", "Sand", "Pearl", "Force mine", "Spectator", "TP", "Packet");
    public final NumberSetting pitch = new NumberSetting(this, "Pitch", 80.0F, 70.0F, 90.0F, 1.0F).setVisible(() -> this.mode.is("Pearl"));
    public final NumberSetting distance = new NumberSetting(this, "Distance", 0.2F, 0.05F, 0.5F, 0.01F)
        .setVisible(() -> !this.mode.is("Pearl") && !this.mode.is("TP"));
    public final BooleanSetting swing = new BooleanSetting(this, "Swing", true).setVisible(() -> this.mode.is("Pearl"));
    public final NumberSetting depth = new NumberSetting(this, "Depth", 5.0F, 1.0F, 50.0F, 0.5F).setVisible(() -> this.mode.is("TP"));
    public final NumberSetting step = new NumberSetting(this, "Step", 0.3F, 0.1F, 2.0F, 0.05F).setVisible(() -> this.mode.is("TP"));
    public final NumberSetting delay = new NumberSetting(this, "Delay (ticks)", 1.0F, 0.0F, 10.0F, 1.0F).setVisible(() -> this.mode.is("TP"));
    public final BooleanSetting autoDisable = new BooleanSetting(this, "Auto disable", true).setVisible(() -> this.mode.is("TP"));
    private static final long LONG_VALUE = 150L;
    private static final double DOUBLE_VALUE = 5.941588215E-315;
    private GameMode gameMode;
    private Vec3d vec3d = Vec3d.ZERO;
    private long longValue;
    private boolean flag;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private double doubleValue;
    private double doubleValue2;
    private boolean flag2;
    private int intValue;
    private final List<Packet<?>> list = new ArrayList<>();
    private boolean flag3;
    private boolean flag4;

    public static Phase get() {
        return Modules.get(Phase.class);
    }

    private void priv_efo() {
        int i = -1;

        for (int j = 0; j < 9; j++) {
            if (mc.player.getInventory().getStack(j).isOf(Items.ENDER_PEARL)) {
                i = j;
                break;
            }
        }

        if (i != -1 && !mc.player.getItemCooldownManager().isCoolingDown(Items.ENDER_PEARL.getDefaultStack())) {
            Vec3d vec3dx = new Vec3d(Math.floor(mc.player.getX()) + 0.5, 0.0, Math.floor(mc.player.getZ()) + 0.5);
            double d0 = vec3dx.x - mc.player.getX();
            double d1 = vec3dx.z - mc.player.getZ();
            float f = (float)Math.toDegrees(Math.atan2(d1, d0)) - 90.0F + 180.0F;
            float f1 = this.pitch.getValue();
            int k = mc.player.getInventory().getSelectedSlot();
            boolean flagx = k != i;
            if (flagx) {
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.syncSelectedSlot();
            }

            RotationComponent.update(new Rotation(MathHelper.wrapDegrees(f), f1), 180.0F, 180.0F, 0, 12);
            InventoryUtil.sendSequencedPacket(var2x -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var2x, f, f1));
            if (this.swing.getValue()) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }

            if (flagx) {
                mc.player.getInventory().setSelectedSlot(k);
                mc.interactionManager.syncSelectedSlot();
            }

            this.setEnabled(false);
        } else {
            this.setEnabled(false);
        }
    }

    private void priv_ufo() {
        if (mc.player.horizontalCollision || !mc.world.getBlockState(mc.player.getBlockPos()).isReplaceable()) {
            BlockPos blockpos = mc.player.getBlockPos();

            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    for (int k = -1; k <= 1; k++) {
                        BlockPos blockpos1 = blockpos.add(i, j, k);
                        if (mc.player.getBoundingBox().intersects(new Box(blockpos1)) && !mc.world.getBlockState(blockpos1).isReplaceable()) {
                            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockpos1, Direction.UP));
                        }
                    }
                }
            }
        }
    }

    private void priv_ifo() {
        mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
        Box box = mc.player.getBoundingBox().expand(0.001);
        long i = 0L;
        long j = 0L;

        for (BlockPos blockpos : BlockPos.iterate(
            MathHelper.floor(box.minX),
            MathHelper.floor(box.minY),
            MathHelper.floor(box.minZ),
            MathHelper.floor(box.maxX),
            MathHelper.floor(box.maxY),
            MathHelper.floor(box.maxZ)
        )) {
            i++;
            BlockState blockstate = mc.world.getBlockState(blockpos);
            if (blockstate.isSolidBlock(mc.world, blockpos)) {
                j++;
            }
        }

        boolean flagx = j == 0L;
        boolean flag1 = j > 0L && j < i;
        if (!this.flag3 && flag1) {
            mc.player
                .networkHandler
                .sendPacket(
                    new Full(
                        mc.player.getX(),
                        mc.player.getY(),
                        mc.player.getZ(),
                        mc.player.getYaw(),
                        mc.player.getPitch(),
                        mc.player.isOnGround(),
                        mc.player.horizontalCollision
                    )
                );
            mc.player
                .networkHandler
                .sendPacket(
                    new Full(
                        mc.player.getX(),
                        mc.player.getY(),
                        mc.player.getZ(),
                        mc.player.getYaw(),
                        mc.player.getPitch(),
                        mc.player.isOnGround(),
                        mc.player.horizontalCollision
                    )
                );
            this.flag3 = true;
        } else if (this.flag3 && flagx) {
            this.flag4 = true;
            this.setEnabled(false);
        }
    }

    private void priv_vfo() {
        if (this.delay.getValue() > 0.0F) {
            this.intValue++;
            if ((float)this.intValue < this.delay.getValue()) {
                return;
            }

            this.intValue = 0;
        }

        if (this.doubleValue2 <= this.doubleValue) {
            this.flag2 = false;
            if (this.autoDisable.getValue()) {
                this.setEnabled(false);
            }
        } else {
            double d0 = Math.max(this.doubleValue, this.doubleValue2 - (double)this.step.getValue().floatValue());
            mc.player.setPosition(this.vec3d2.x, d0, this.vec3d2.z);
            mc.player.networkHandler.sendPacket(new PositionAndOnGround(this.vec3d2.x, d0, this.vec3d2.z, false, mc.player.horizontalCollision));
            this.doubleValue2 = d0;
        }
    }

    @Subscribe
    public void onMotion(MotionEvent var1) {
        if (this.flag && mc.player != null) {
            mc.player.noClip = true;
            mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
        }
    }

    @Subscribe
    public void onSpectatorTick(TickEvent var1) {
        if (this.flag && mc.player != null && System.currentTimeMillis() - this.longValue >= 150L) {
            this.setEnabled(false);
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (mc.player != null) {
            if (this.flag) {
                if (var1.isSend() && var1.getPacket() instanceof PlayerMoveC2SPacket) {
                    var1.cancel();
                }

                if (!var1.isSend() && var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    var1.cancel();
                }
            } else if (this.mode.is("Packet") && var1.isSend() && var1.getPacket() instanceof PlayerMoveC2SPacket playermovec2spacket) {
                this.list.add(playermovec2spacket);
                var1.cancel();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.flag2 = false;
        this.intValue = 0;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Sand")) {
                mc.player.noClip = true;
                mc.player.fallDistance = 0.0;
                double d2 = mc.player.getVelocity().y;
                if (mc.options.jumpKey.isPressed()) {
                    d2 = 0.3;
                } else if (mc.options.sneakKey.isPressed()) {
                    d2 = -0.3;
                } else {
                    d2 = 0.0;
                }

                mc.player.setVelocity(mc.player.getVelocity().x, d2, mc.player.getVelocity().z);
            } else if (this.mode.is("Force mine")) {
                this.priv_ufo();
            } else if (this.mode.is("Packet")) {
                this.priv_ifo();
            } else if (this.mode.is("TP") && this.flag2) {
                this.priv_vfo();
            } else if (this.mode.is("Clip") && mc.player.isOnGround() && !mc.player.hasVehicle()) {
                Vec3d vec3dx = mc.player.getBlockPos().toCenterPos();
                boolean flagx = vec3dx.x - mc.player.getX() > 0.0;
                boolean flag1 = vec3dx.z - mc.player.getZ() > 0.0;
                double d0 = vec3dx.x + (double)(this.distance.getValue() * (float)(flagx ? -1 : 1));
                double d1 = vec3dx.z + (double)(this.distance.getValue() * (float)(flag1 ? -1 : 1));
                mc.player.setPosition(d0, mc.player.getY(), d1);
                this.setEnabled(false);
            }
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.noClip = false;
            if (this.flag2) {
                this.flag2 = false;
                mc.player
                    .networkHandler
                    .sendPacket(new PositionAndOnGround(this.vec3d2.x, this.doubleValue2, this.vec3d2.z, false, mc.player.horizontalCollision));
            }

            if (this.flag) {
                this.flag = false;
                if (mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid()) instanceof PlayerListEntryAccessor PlayerListEntryAccessor) {
                    PlayerListEntryAccessor.setGameModeRaw(this.gameMode);
                }

                mc.player.setVelocity(Vec3d.ZERO);
                mc.player.setPosition(this.vec3d.x, this.vec3d.y, this.vec3d.z);

                for (int i = 0; i < 4; i++) {
                    mc.player
                        .networkHandler
                        .sendPacket(
                            new PositionAndOnGround(
                                mc.player.getX(),
                                mc.player.getY() + 5.941588215E-315,
                                mc.player.getZ(),
                                mc.player.isOnGround(),
                                mc.player.horizontalCollision
                            )
                        );
                }
            }

            if (this.mode.is("Packet")) {
                if (this.flag3 && !this.flag4) {
                    mc.player
                        .networkHandler
                        .sendPacket(
                            new Full(
                                mc.player.getX() - 5000.0,
                                mc.player.getY(),
                                mc.player.getZ() - 5000.0,
                                mc.player.getYaw(),
                                mc.player.getPitch(),
                                false,
                                false
                            )
                        );
                    mc.player
                        .networkHandler
                        .sendPacket(
                            new Full(
                                mc.player.getX(),
                                mc.player.getY(),
                                mc.player.getZ(),
                                mc.player.getYaw(),
                                mc.player.getPitch(),
                                mc.player.isOnGround(),
                                false
                            )
                        );
                }

                for (Packet packet : this.list) {
                    mc.player.networkHandler.sendPacket(packet);
                }

                this.list.clear();
            }
        }

        this.flag3 = false;
        this.flag4 = false;
        this.intValue = 0;
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Packet")) {
                this.list.clear();
                this.flag3 = false;
                this.flag4 = false;
            }

            if (this.mode.is("Pearl")) {
                this.priv_efo();
            }

            if (this.mode.is("Spectator")) {
                PlayerListEntry playerlistentry = mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid());
                if (playerlistentry == null) {
                    this.setEnabled(false);
                    return;
                }

                this.gameMode = playerlistentry.getGameMode();
                if (this.gameMode == GameMode.SPECTATOR) {
                    this.setEnabled(false);
                    return;
                }

                ((PlayerListEntryAccessor)playerlistentry).setGameModeRaw(GameMode.SPECTATOR);
                this.vec3d = mc.player.getEntityPos();
                this.longValue = System.currentTimeMillis();
                this.flag = true;
            }

            if (this.mode.is("TP")) {
                this.vec3d2 = mc.player.getEntityPos();
                this.doubleValue2 = this.vec3d2.y;
                this.doubleValue = this.vec3d2.y - (double)this.depth.getValue().floatValue();
                this.flag2 = true;
                this.intValue = 0;
            }
        } else {
            this.setEnabled(false);
        }
    }
}
