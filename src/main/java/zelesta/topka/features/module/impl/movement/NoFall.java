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
    private static final double DOUBLE_VALUE = 0.05;
    private static final double DOUBLE_VALUE_2 = 0.25;
    private static final double DOUBLE_VALUE_3 = 5.5;
    private static final int INT_VALUE = 12;
    private static final int INT_VALUE_2 = 2;
    private static final int INT_VALUE_3 = 4;
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Packet", "Items", "Umgrimaxxing", "FunTime", "Grim Old", "Grim", "HolyWorld");
    private final NumberSetting triggerDistance = new NumberSetting(this, "Trigger distance", 2.5F, 1.0F, 10.0F, 0.1F)
        .setVisible(() -> !this.mode.is("Umgrimaxxing") && !this.mode.is("Grim"));
    private final BooleanSetting waterBucket = new BooleanSetting(this, "Water bucket", true).setVisible(() -> this.mode.is("Items"));
    private final BooleanSetting enderPearl = new BooleanSetting(this, "Ender pearl", true).setVisible(() -> this.mode.is("Items"));
    private final BooleanSetting cobweb = new BooleanSetting(this, "Cobweb", true).setVisible(() -> this.mode.is("Items"));
    private final BooleanSetting powderSnowBucket = new BooleanSetting(this, "Powder snow bucket", true).setVisible(() -> this.mode.is("Items"));
    private final BooleanSetting retrieveBucket = new BooleanSetting(this, "Retrieve bucket", true)
        .setVisible(() -> this.mode.is("Items") && this.waterBucket.getValue());
    private final StopwatchTimer stopwatchTimer = new StopwatchTimer();
    private boolean flag;
    private boolean flag2;
    private int intValue;
    private boolean flag3;
    private boolean flag4;
    private double doubleValue;
    private double doubleValue2;
    private int intValue2 = -1;
    private boolean flag5;
    private boolean flag6;
    private int intValue3;
    private int intValue4;
    private boolean flag7;
    private boolean flag8;

    public static NoFall get() {
        return Modules.get(NoFall.class);
    }

    @Subscribe
    public void onMoveInput(MoveInputEvent var1) {
        if (this.mode.is("Umgrimaxxing") && (this.flag3 || this.flag4)) {
            var1.cancel();
            if (this.flag4) {
                this.setEnabled(false);
            }
        }
    }

    @Subscribe
    public void onMotion(MotionEvent var1) {
        if (mc.player != null) {
            if (this.mode.is("Grim")) {
                if (this.intValue2 >= 0) {
                    var1.cancel();
                } else if (this.priv_vfm()) {
                    this.priv_gfm();
                }
            } else if (this.mode.is("Umgrimaxxing")) {
                if (mc.player.getAbilities().flying || mc.player.isGliding()) {
                    this.intValue = 0;
                } else if (!mc.player.isOnGround()) {
                    this.intValue++;
                } else if (mc.player.verticalCollision && this.intValue > 0) {
                    Vec3d vec3d = mc.player.getVelocity();
                    if (vec3d.x == 0.0 && vec3d.z == 0.0) {
                        this.flag3 = true;
                        return;
                    }

                    mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                    this.intValue = 0;
                }
            }
        }
    }

    @Subscribe
    public void onInput(InputEvent var1) {
        if (this.flag8) {
            var1.setJumping(true);
            this.flag8 = false;
        }

        if (this.mode.is("Umgrimaxxing") && this.flag3) {
            var1.setJumping(true);
            this.flag4 = true;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (var1.isSend()) {
            if (this.mode.is("Grim")) {
                if (var1.getPacket() instanceof PlayerMoveC2SPacket) {
                    this.flag7 = true;
                } else if (var1.getPacket() instanceof ClientTickEndC2SPacket) {
                    if (!this.flag7 && this.intValue4 > 0) {
                        this.intValue4--;
                        var1.cancel();
                    }

                    this.flag7 = false;
                }
            }
        } else if (mc.player != null) {
            if (var1.getPacket() instanceof PlayerPositionLookS2CPacket) {
                this.flag2 = true;
                if (this.mode.is("Grim") && this.intValue2 >= 0) {
                    this.flag5 = true;
                }
            } else if (this.mode.is("Grim")
                && this.flag5
                && var1.getPacket() instanceof EntityVelocityUpdateS2CPacket entityvelocityupdates2cpacket
                && entityvelocityupdates2cpacket.getEntityId() == mc.player.getId()) {
                this.flag6 = true;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.intValue = 0;
        this.flag3 = false;
        this.flag4 = false;
        this.priv_ffm();
        this.intValue4 = 0;
        this.flag8 = false;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.player.isAlive()) {
            if (this.intValue2 >= 0) {
                if (!this.flag5 || !this.flag6 && ++this.intValue3 <= 2) {
                    if (++this.intValue2 > 12) {
                        this.priv_ffm();
                    }
                } else {
                    this.flag8 = mc.player.isOnGround();
                    this.priv_ffm();
                }
            }

            this.doubleValue = mc.player.fallDistance;
            this.doubleValue2 = mc.player.getY();
            if (!mc.player.getAbilities().flying && !mc.player.isGliding()) {
                boolean flagx = mc.player.fallDistance > (double)this.triggerDistance.getValue().floatValue() && !mc.player.isOnGround();
                if (this.mode.is("Items")) {
                    if (this.flag) {
                        this.priv_nfm();
                    } else if (flagx && !this.flag2) {
                        this.priv_wfm();
                    } else {
                        this.flag2 = false;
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
                        Vec3d vec3d = mc.player.getVelocity();
                        mc.player.setVelocity(vec3d.x, 0.005, vec3d.z);
                    }

                    if (this.mode.is("Grim Old") && mc.player.fallDistance > (double)this.triggerDistance.getValue().floatValue()) {
                        mc.player
                            .networkHandler
                            .sendPacket(
                                new PositionAndOnGround(
                                    mc.player.getX(), mc.player.getY(), mc.player.getZ(), true, mc.player.horizontalCollision
                                )
                            );
                        Vec3d vec3d1 = mc.player.getVelocity();
                        mc.player.setVelocity(vec3d1.x, vec3d1.y - 0.91231425, vec3d1.z);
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
            this.priv_ffm();
        }
    }

    private boolean priv_vfm() {
        return mc.player.isOnGround()
            && !mc.player.hasVehicle()
            && !mc.player.isGliding()
            && !mc.player.isTouchingWater()
            && !mc.player.isInLava()
            && !mc.player.getAbilities().flying
            && !mc.player.isInvulnerable()
            && this.doubleValue > mc.player.getAttributeValue(EntityAttributes.SAFE_FALL_DISTANCE)
            && this.doubleValue2 - mc.player.getY() > 0.05;
    }

    private boolean priv_ofm() {
        Box box = mc.player.getBoundingBox().expand(5.5);

        for (Entity entity : mc.world.getOtherEntities(mc.player, box)) {
            if (entity instanceof AbstractBoatEntity || entity instanceof ShulkerEntity || entity instanceof HappyGhastEntity) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_pfm(BlockPos var1) {
        return mc.world.getBlockState(var1).isReplaceable() && mc.world.getBlockState(var1.down()).isReplaceable();
    }

    private boolean priv_lfm(Item var1, BlockPos var2) {
        int i = InventoryUtil.getItemInHotBar(var1);
        if (i == -1) {
            return false;
        } else {
            int j = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(i);
            mc.interactionManager.syncSelectedSlot();
            Vec3d vec3d = Vec3d.ofCenter(var2);
            BlockHitResult blockhitresult = new BlockHitResult(vec3d, Direction.UP, var2, false);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockhitresult);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.getInventory().setSelectedSlot(j);
            mc.interactionManager.syncSelectedSlot();
            mc.player.fallDistance = 0.0;
            return true;
        }
    }

    private void priv_wfm() {
        BlockPos blockpos = mc.player.getBlockPos().down();
        if (this.waterBucket.getValue() && this.priv_pfm(blockpos) && this.priv_lfm(Items.WATER_BUCKET, blockpos)) {
            if (this.retrieveBucket.getValue() && InventoryUtil.getItemInHotBar(Items.BUCKET) != -1) {
                this.flag = true;
            }
        } else if (this.enderPearl.getValue()
            && this.stopwatchTimer.finished(5000.0)
            && !mc.player.getItemCooldownManager().isCoolingDown(Items.ENDER_PEARL.getDefaultStack())) {
            this.priv_mfm(Items.ENDER_PEARL);
            this.stopwatchTimer.reset();
        } else if ((!this.cobweb.getValue() || !this.priv_pfm(blockpos) || !this.priv_lfm(Items.COBWEB, blockpos))
            && this.powderSnowBucket.getValue()
            && this.priv_pfm(blockpos)) {
            this.priv_lfm(Items.POWDER_SNOW_BUCKET, blockpos);
        }
    }

    private void priv_ffm() {
        this.intValue2 = -1;
        this.flag5 = false;
        this.flag6 = false;
        this.intValue3 = 0;
    }

    private void priv_nfm() {
        this.flag = false;
        int i = InventoryUtil.getItemInHotBar(Items.BUCKET);
        if (i != -1) {
            this.priv_mfm(Items.BUCKET);
            Notifications.send("No Fall: bucket retrieved", Notifications.Mode_nr.INFO, 2000L);
        }
    }

    private void priv_gfm() {
        if (this.priv_ofm()) {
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
            this.intValue4 = Math.min(4, this.intValue4 + 1);
        }

        this.intValue2 = 0;
        this.flag5 = false;
        this.flag6 = false;
        this.intValue3 = 0;
    }

    private void priv_mfm(Item var1) {
        int i = InventoryUtil.getItemInHotBar(var1);
        if (i != -1) {
            int j = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(i);
            mc.interactionManager.syncSelectedSlot();
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.getInventory().setSelectedSlot(j);
            mc.interactionManager.syncSelectedSlot();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue = 0;
        this.flag3 = false;
        this.flag4 = false;
        this.priv_ffm();
        this.intValue4 = 0;
        this.flag8 = false;
    }
}
