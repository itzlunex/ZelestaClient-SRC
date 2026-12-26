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
    private static final long LONG_VALUE_22 = 150L;
    private static final double DOUBLE_VALUE_79 = 5.941588215E-315;
    private GameMode gameModeRaw;
    private Vec3d zero7 = Vec3d.ZERO;
    private long lastTime15;
    private boolean flag74;
    private Vec3d zero8 = Vec3d.ZERO;
    private double doubleValue12;
    private double doubleValue13;
    private boolean flag75;
    private int intValue59;
    private final List<Packet<?>> list4 = new ArrayList<>();
    private boolean flag76;
    private boolean flag77;

    public static Phase get() {
        return Modules.get(Phase.class);
    }

    private void throwPearlDown() {
        int i = -1;

        for (int j = 0; j < 9; j++) {
            if (mc.player.getInventory().getStack(j).isOf(Items.ENDER_PEARL)) {
                i = j;
                break;
            }
        }

        if (i != -1 && !mc.player.getItemCooldownManager().isCoolingDown(Items.ENDER_PEARL.getDefaultStack())) {
            Vec3d vec = new Vec3d(Math.floor(mc.player.getX()) + 0.5, 0.0, Math.floor(mc.player.getZ()) + 0.5);
            double deltaX = vec.x - mc.player.getX();
            double deltaZ = vec.z - mc.player.getZ();
            float f = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F + 180.0F;
            float pitch = this.pitch.getValue();
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            boolean flagx = selectedSlot != i;
            if (flagx) {
                mc.player.getInventory().setSelectedSlot(i);
                mc.interactionManager.syncSelectedSlot();
            }

            RotationComponent.update(new Rotation(MathHelper.wrapDegrees(f), pitch), 180.0F, 180.0F, 0, 12);
            InventoryUtil.sendSequencedPacket(var2x -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var2x, f, pitch));
            if (this.swing.getValue()) {
                mc.player.swingHand(Hand.MAIN_HAND);
            }

            if (flagx) {
                mc.player.getInventory().setSelectedSlot(selectedSlot);
                mc.interactionManager.syncSelectedSlot();
            }

            this.setEnabled(false);
        } else {
            this.setEnabled(false);
        }
    }

    private void tickCollision() {
        if (mc.player.horizontalCollision || !mc.world.getBlockState(mc.player.getBlockPos()).isReplaceable()) {
            BlockPos blockPos = mc.player.getBlockPos();

            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    for (int k = -1; k <= 1; k++) {
                        BlockPos pos = blockPos.add(i, j, k);
                        if (mc.player.getBoundingBox().intersects(new Box(pos)) && !mc.world.getBlockState(pos).isReplaceable()) {
                            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.UP));
                        }
                    }
                }
            }
        }
    }

    private void tickBlockClip() {
        mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
        Box box = mc.player.getBoundingBox().expand(0.001);
        long i = 0L;
        long j = 0L;

        for (BlockPos pos : BlockPos.iterate(
            MathHelper.floor(box.minX),
            MathHelper.floor(box.minY),
            MathHelper.floor(box.minZ),
            MathHelper.floor(box.maxX),
            MathHelper.floor(box.maxY),
            MathHelper.floor(box.maxZ)
        )) {
            i++;
            BlockState blockState = mc.world.getBlockState(pos);
            if (blockState.isSolidBlock(mc.world, pos)) {
                j++;
            }
        }

        boolean flagx = j == 0L;
        boolean flag1 = j > 0L && j < i;
        if (!this.flag76 && flag1) {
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
            this.flag76 = true;
        } else if (this.flag76 && flagx) {
            this.flag77 = true;
            this.setEnabled(false);
        }
    }

    private void tickPackets() {
        if (this.delay.getValue() > 0.0F) {
            this.intValue59++;
            if ((float)this.intValue59 < this.delay.getValue()) {
                return;
            }

            this.intValue59 = 0;
        }

        if (this.doubleValue13 <= this.doubleValue12) {
            this.flag75 = false;
            if (this.autoDisable.getValue()) {
                this.setEnabled(false);
            }
        } else {
            double y = Math.max(this.doubleValue12, this.doubleValue13 - (double)this.step.getValue().floatValue());
            mc.player.setPosition(this.zero8.x, y, this.zero8.z);
            mc.player.networkHandler.sendPacket(new PositionAndOnGround(this.zero8.x, y, this.zero8.z, false, mc.player.horizontalCollision));
            this.doubleValue13 = y;
        }
    }

    @Subscribe
    public void onMotion(MotionEvent motionEvent) {
        if (this.flag74 && mc.player != null) {
            mc.player.noClip = true;
            mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
        }
    }

    @Subscribe
    public void onSpectatorTick(TickEvent tickEvent) {
        if (this.flag74 && mc.player != null && System.currentTimeMillis() - this.lastTime15 >= 150L) {
            this.setEnabled(false);
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (mc.player != null) {
            if (this.flag74) {
                if (packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerMoveC2SPacket) {
                    packetEvent.cancel();
                }

                if (!packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    packetEvent.cancel();
                }
            } else if (this.mode.is("Packet") && packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
                this.list4.add(playerMoveC2SPacket);
                packetEvent.cancel();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.flag75 = false;
        this.intValue59 = 0;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Sand")) {
                mc.player.noClip = true;
                mc.player.fallDistance = 0.0;
                double y = mc.player.getVelocity().y;
                if (mc.options.jumpKey.isPressed()) {
                    y = 0.3;
                } else if (mc.options.sneakKey.isPressed()) {
                    y = -0.3;
                } else {
                    y = 0.0;
                }

                mc.player.setVelocity(mc.player.getVelocity().x, y, mc.player.getVelocity().z);
            } else if (this.mode.is("Force mine")) {
                this.tickCollision();
            } else if (this.mode.is("Packet")) {
                this.tickBlockClip();
            } else if (this.mode.is("TP") && this.flag75) {
                this.tickPackets();
            } else if (this.mode.is("Clip") && mc.player.isOnGround() && !mc.player.hasVehicle()) {
                Vec3d vec = mc.player.getBlockPos().toCenterPos();
                boolean flagx = vec.x - mc.player.getX() > 0.0;
                boolean flag1 = vec.z - mc.player.getZ() > 0.0;
                double d0 = vec.x + (double)(this.distance.getValue() * (float)(flagx ? -1 : 1));
                double d1 = vec.z + (double)(this.distance.getValue() * (float)(flag1 ? -1 : 1));
                mc.player.setPosition(d0, mc.player.getY(), d1);
                this.setEnabled(false);
            }
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.noClip = false;
            if (this.flag75) {
                this.flag75 = false;
                mc.player
                    .networkHandler
                    .sendPacket(new PositionAndOnGround(this.zero8.x, this.doubleValue13, this.zero8.z, false, mc.player.horizontalCollision));
            }

            if (this.flag74) {
                this.flag74 = false;
                if (mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid()) instanceof PlayerListEntryAccessor playerListEntryAccessor) {
                    playerListEntryAccessor.setGameModeRaw(this.gameModeRaw);
                }

                mc.player.setVelocity(Vec3d.ZERO);
                mc.player.setPosition(this.zero7.x, this.zero7.y, this.zero7.z);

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
                if (this.flag76 && !this.flag77) {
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

                for (Packet packet : this.list4) {
                    mc.player.networkHandler.sendPacket(packet);
                }

                this.list4.clear();
            }
        }

        this.flag76 = false;
        this.flag77 = false;
        this.intValue59 = 0;
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Packet")) {
                this.list4.clear();
                this.flag76 = false;
                this.flag77 = false;
            }

            if (this.mode.is("Pearl")) {
                this.throwPearlDown();
            }

            if (this.mode.is("Spectator")) {
                PlayerListEntry playerListEntry = mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid());
                if (playerListEntry == null) {
                    this.setEnabled(false);
                    return;
                }

                this.gameModeRaw = playerListEntry.getGameMode();
                if (this.gameModeRaw == GameMode.SPECTATOR) {
                    this.setEnabled(false);
                    return;
                }

                ((PlayerListEntryAccessor)playerListEntry).setGameModeRaw(GameMode.SPECTATOR);
                this.zero7 = mc.player.getEntityPos();
                this.lastTime15 = System.currentTimeMillis();
                this.flag74 = true;
            }

            if (this.mode.is("TP")) {
                this.zero8 = mc.player.getEntityPos();
                this.doubleValue13 = this.zero8.y;
                this.doubleValue12 = this.zero8.y - (double)this.depth.getValue().floatValue();
                this.flag75 = true;
                this.intValue59 = 0;
            }
        } else {
            this.setEnabled(false);
        }
    }
}
