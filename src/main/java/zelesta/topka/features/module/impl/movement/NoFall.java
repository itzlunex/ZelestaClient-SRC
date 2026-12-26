package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.entity.passive.HappyGhastEntity;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ShulkerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import zelesta.hud.notify.Notifications;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.InputEvent;
import zelesta.topka.other.manager.event_impl.MotionEvent;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.StopwatchTimer;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "No Fall",
    category = Category.MOVEMENT,
    desc = "Prevents fall damage"
)
@Environment(EnvType.CLIENT)
public class NoFall extends Module {
    private static final double DOUBLE_VALUE_74 = 0.05;
    private static final double DOUBLE_VALUE_75 = 0.25;
    private static final double DOUBLE_VALUE_76 = 5.5;
    private static final int INT_VALUE_54 = 12;
    private static final int INT_VALUE_55 = 2;
    private static final int INT_VALUE_56 = 4;
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Packet", "Items", "Umgrimaxxing", "FunTime", "Grim Old", "Grim", "HolyWorld");
    private final NumberSetting triggerDistance = new NumberSetting(this, "Trigger distance", 2.5F, 1.0F, 10.0F, 0.1F)
        .setVisible(() -> !this.mode.is("Umgrimaxxing") && !this.mode.is("Grim"));
    private final BooleanSetting waterBucket = new BooleanSetting(this, "Water bucket", true).setVisible(() -> this.mode.is("Items"));
    private final BooleanSetting enderPearl = new BooleanSetting(this, "Ender pearl", true).setVisible(() -> this.mode.is("Items"));
    private final BooleanSetting cobweb = new BooleanSetting(this, "Cobweb", true).setVisible(() -> this.mode.is("Items"));
    private final BooleanSetting powderSnowBucket = new BooleanSetting(this, "Powder snow bucket", true).setVisible(() -> this.mode.is("Items"));
    private final BooleanSetting retrieveBucket = new BooleanSetting(this, "Retrieve bucket", true)
        .setVisible(() -> this.mode.is("Items") && this.waterBucket.getValue());
    private final StopwatchTimer stopwatchTimer8 = new StopwatchTimer();
    private boolean flag64;
    private boolean flag65;
    private int intValue53;
    private boolean flag66;
    private boolean flag67;
    private double fallDistance;
    private double doubleValue11;
    private int intValue54 = -1;
    private boolean flag68;
    private boolean flag69;
    private int intValue55;
    private int intValue56;
    private boolean flag70;
    private boolean isOnGround;

    public static NoFall get() {
        return Modules.get(NoFall.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.mode.is("Umgrimaxxing") && (this.flag66 || this.flag67)) {
            moveInputEvent.cancel();
            if (this.flag67) {
                this.setEnabled(false);
            }
        }
    }

    @Subscribe
    public void onMotion(MotionEvent motionEvent) {
        if (mc.player != null) {
            if (this.mode.is("Grim")) {
                if (this.intValue54 >= 0) {
                    motionEvent.cancel();
                } else if (this.isSafelyGrounded()) {
                    this.sendGroundSpoof();
                }
            } else if (this.mode.is("Umgrimaxxing")) {
                if (mc.player.getAbilities().flying || mc.player.isGliding()) {
                    this.intValue53 = 0;
                } else if (!mc.player.isOnGround()) {
                    this.intValue53++;
                } else if (mc.player.verticalCollision && this.intValue53 > 0) {
                    Vec3d velocity = mc.player.getVelocity();
                    if (velocity.x == 0.0 && velocity.z == 0.0) {
                        this.flag66 = true;
                        return;
                    }

                    mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                    this.intValue53 = 0;
                }
            }
        }
    }

    @Subscribe
    public void onInput(InputEvent inputEvent) {
        if (this.isOnGround) {
            inputEvent.setJumping(true);
            this.isOnGround = false;
        }

        if (this.mode.is("Umgrimaxxing") && this.flag66) {
            inputEvent.setJumping(true);
            this.flag67 = true;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (packetEvent.isSend()) {
            if (this.mode.is("Grim")) {
                if (packetEvent.getPacket() instanceof PlayerMoveC2SPacket) {
                    this.flag70 = true;
                } else if (packetEvent.getPacket() instanceof ClientTickEndC2SPacket) {
                    if (!this.flag70 && this.intValue56 > 0) {
                        this.intValue56--;
                        packetEvent.cancel();
                    }

                    this.flag70 = false;
                }
            }
        } else if (mc.player != null) {
            if (packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket) {
                this.flag65 = true;
                if (this.mode.is("Grim") && this.intValue54 >= 0) {
                    this.flag68 = true;
                }
            } else if (this.mode.is("Grim")
                && this.flag68
                && packetEvent.getPacket() instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket
                && entityVelocityUpdateS2CPacket.getEntityId() == mc.player.getId()) {
                this.flag69 = true;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.intValue53 = 0;
        this.flag66 = false;
        this.flag67 = false;
        this.resetState();
        this.intValue56 = 0;
        this.isOnGround = false;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            if (this.intValue54 >= 0) {
                if (!this.flag68 || !this.flag69 && ++this.intValue55 <= 2) {
                    if (++this.intValue54 > 12) {
                        this.resetState();
                    }
                } else {
                    this.isOnGround = mc.player.isOnGround();
                    this.resetState();
                }
            }

            this.fallDistance = mc.player.fallDistance;
            this.doubleValue11 = mc.player.getY();
            if (!mc.player.getAbilities().flying && !mc.player.isGliding()) {
                boolean flagx = mc.player.fallDistance > (double)this.triggerDistance.getValue().floatValue() && !mc.player.isOnGround();
                if (this.mode.is("Items")) {
                    if (this.flag64) {
                        this.retrieveBucket();
                    } else if (flagx && !this.flag65) {
                        this.placeClutchItem();
                    } else {
                        this.flag65 = false;
                    }
                } else {
                    if (flagx && this.mode.is("Packet")) {
                        mc.player
                            .networkHandler
                            .sendPacket(
                                new Full(
                                    mc.player.getEntityPos().x,
                                    mc.player.getEntityPos().y,
                                    mc.player.getEntityPos().z,
                                    mc.player.getYaw(),
                                    mc.player.getPitch(),
                                    true,
                                    mc.player.horizontalCollision
                                )
                            );
                        mc.player.fallDistance = 0.0;
                    }

                    if (this.mode.is("FunTime") && mc.player.fallDistance > 2.0) {
                        Vec3d velocity = mc.player.getVelocity();
                        mc.player.setVelocity(velocity.x, 0.005, velocity.z);
                    }

                    if (this.mode.is("Grim Old") && mc.player.fallDistance > (double)this.triggerDistance.getValue().floatValue()) {
                        mc.player
                            .networkHandler
                            .sendPacket(
                                new PositionAndOnGround(
                                    mc.player.getX(), mc.player.getY(), mc.player.getZ(), true, mc.player.horizontalCollision
                                )
                            );
                        Vec3d velocity = mc.player.getVelocity();
                        mc.player.setVelocity(velocity.x, velocity.y - 0.91231425, velocity.z);
                    }

                    if (this.mode.is("HolyWorld") && mc.player.fallDistance > (double)this.triggerDistance.getValue().floatValue()) {
                        mc.player
                            .networkHandler
                            .sendPacket(
                                new PositionAndOnGround(
                                    mc.player.getX(),
                                    mc.player.getY() + 1.0E-7,
                                    mc.player.getZ(),
                                    false,
                                    mc.player.horizontalCollision
                                )
                            );
                        mc.player.fallDistance = 0.0;
                    }
                }
            }
        } else {
            this.resetState();
        }
    }

    private boolean isSafelyGrounded() {
        return mc.player.isOnGround()
            && !mc.player.hasVehicle()
            && !mc.player.isGliding()
            && !mc.player.isTouchingWater()
            && !mc.player.isInLava()
            && !mc.player.getAbilities().flying
            && !mc.player.isInvulnerable()
            && this.fallDistance > mc.player.getAttributeValue(EntityAttributes.SAFE_FALL_DISTANCE)
            && this.doubleValue11 - mc.player.getY() > 0.05;
    }

    private boolean isEntityNearby() {
        Box box = mc.player.getBoundingBox().expand(5.5);

        for (Entity otherEntity : mc.world.getOtherEntities(mc.player, box)) {
            if (otherEntity instanceof AbstractBoatEntity || otherEntity instanceof ShulkerEntity || otherEntity instanceof HappyGhastEntity) {
                return true;
            }
        }

        return false;
    }

    private boolean isClearBelow(BlockPos pos) {
        return mc.world.getBlockState(pos).isReplaceable() && mc.world.getBlockState(pos.down()).isReplaceable();
    }

    private boolean useItemAt(Item item, BlockPos pos) {
        int itemInHotBar = InventoryUtil.getItemInHotBar(item);
        if (itemInHotBar == -1) {
            return false;
        } else {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(itemInHotBar);
            mc.interactionManager.syncSelectedSlot();
            Vec3d vec = Vec3d.ofCenter(pos);
            BlockHitResult hit = new BlockHitResult(vec, Direction.UP, pos, false);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.getInventory().setSelectedSlot(selectedSlot);
            mc.interactionManager.syncSelectedSlot();
            mc.player.fallDistance = 0.0;
            return true;
        }
    }

    private void placeClutchItem() {
        BlockPos pos = mc.player.getBlockPos().down();
        if (this.waterBucket.getValue() && this.isClearBelow(pos) && this.useItemAt(Items.WATER_BUCKET, pos)) {
            if (this.retrieveBucket.getValue() && InventoryUtil.getItemInHotBar(Items.BUCKET) != -1) {
                this.flag64 = true;
            }
        } else if (this.enderPearl.getValue()
            && this.stopwatchTimer8.finished(5000.0)
            && !mc.player.getItemCooldownManager().isCoolingDown(Items.ENDER_PEARL.getDefaultStack())) {
            this.useItemDown(Items.ENDER_PEARL);
            this.stopwatchTimer8.reset();
        } else if ((!this.cobweb.getValue() || !this.isClearBelow(pos) || !this.useItemAt(Items.COBWEB, pos))
            && this.powderSnowBucket.getValue()
            && this.isClearBelow(pos)) {
            this.useItemAt(Items.POWDER_SNOW_BUCKET, pos);
        }
    }

    private void resetState() {
        this.intValue54 = -1;
        this.flag68 = false;
        this.flag69 = false;
        this.intValue55 = 0;
    }

    private void retrieveBucket() {
        this.flag64 = false;
        int itemInHotBar = InventoryUtil.getItemInHotBar(Items.BUCKET);
        if (itemInHotBar != -1) {
            this.useItemDown(Items.BUCKET);
            Notifications.send("No Fall: bucket retrieved", Notifications.Mode_nr.INFO, 2000L);
        }
    }

    private void sendGroundSpoof() {
        if (this.isEntityNearby()) {
            mc.player
                .networkHandler
                .sendPacket(
                    new Full(
                        mc.player.getX(),
                        mc.player.getY() + 0.25,
                        mc.player.getZ(),
                        mc.player.getYaw(),
                        mc.player.getPitch(),
                        true,
                        mc.player.horizontalCollision
                    )
                );
        } else {
            mc.player.networkHandler.sendPacket(new OnGroundOnly(true, mc.player.horizontalCollision));
            mc.player.networkHandler.sendPacket(ClientTickEndC2SPacket.INSTANCE);
            mc.player
                .networkHandler
                .sendPacket(
                    new PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), true, mc.player.horizontalCollision)
                );
            this.intValue56 = Math.min(4, this.intValue56 + 1);
        }

        this.intValue54 = 0;
        this.flag68 = false;
        this.flag69 = false;
        this.intValue55 = 0;
    }

    private void useItemDown(Item enderPearl) {
        int itemInHotBar = InventoryUtil.getItemInHotBar(enderPearl);
        if (itemInHotBar != -1) {
            int selectedSlot = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(itemInHotBar);
            mc.interactionManager.syncSelectedSlot();
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.getInventory().setSelectedSlot(selectedSlot);
            mc.interactionManager.syncSelectedSlot();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue53 = 0;
        this.flag66 = false;
        this.flag67 = false;
        this.resetState();
        this.intValue56 = 0;
        this.isOnGround = false;
    }
}
