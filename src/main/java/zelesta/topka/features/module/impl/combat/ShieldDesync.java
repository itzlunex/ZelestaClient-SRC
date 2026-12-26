package zelesta.topka.features.module.impl.combat;

import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.WeaponComponent;
import net.minecraft.component.type.BlocksAttacksComponent;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import zelesta.engine.Client;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.UseItemEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.player.TeamUtil;

@ModuleInfo(
    name = "Shield Desync",
    desc = "Lowers your shield before axe hits",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class ShieldDesync extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final int INT_VALUE_37 = 10;
    private static final int INT_VALUE_38 = 600;
    private static final int INT_VALUE_39 = 700;
    private static final int INT_VALUE_40 = 4;
    private static final int INT_VALUE_41 = 8;
    private static final int INT_VALUE_42 = 3;
    private static final int INT_VALUE_43 = 60;
    private static final int INT_VALUE_44 = 20;
    private static final int INT_VALUE_45 = 3;
    private static final double DOUBLE_VALUE_43 = 0.6;
    private static final double DOUBLE_VALUE_44 = 20.0;
    private static final double DOUBLE_VALUE_45 = 15.0;
    private static final double DOUBLE_VALUE_46 = 0.5;
    private static final double DOUBLE_VALUE_47 = 1.4;
    private static final double DOUBLE_VALUE_48 = 1.5;
    private static final double COS = Math.cos(Math.toRadians(60.0));
    private static final double DOUBLE_VALUE_49 = 4.0;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Between hits", "Stay down")
        .alias("Smart", "Between hits")
        .alias("Reactive", "Between hits")
        .alias("Cycle", "Between hits");
    private final BooleanSetting rememberAxeSwaps = new BooleanSetting(this, "Remember axe swaps", true);
    private final MultiModeSetting threats = new MultiModeSetting(
        this,
        "Threats",
        new BooleanSetting("Players", true),
        new BooleanSetting("Mobs", true),
        new BooleanSetting("Friends", false),
        new BooleanSetting("Teammates", false)
    );
    private final Queue<Integer> queue4 = new ConcurrentLinkedQueue<>();
    private final Queue<Integer> queue5 = new ConcurrentLinkedQueue<>();
    private final Map<Integer, ShieldDesync.Inner_kh> map10 = new HashMap<>();
    private int lastAxe2;
    private boolean flag36;
    private boolean flag37;
    private boolean flag38;
    private Hand offHand2 = Hand.OFF_HAND;

    public static ShieldDesync get() {
        return Modules.get(ShieldDesync.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (nativeModuleGate) {
            if (mc.player != null && mc.world != null && mc.interactionManager != null) {
                this.lastAxe2++;

                while (true) {
                    Object id = this.queue4.poll();
                    if (id == null) {
                        while (true) {
                            Object id2 = this.queue5.poll();
                            if (id2 == null) {
                                this.map10.values().removeIf(inner -> this.lastAxe2 - Math.max(inner.lastSwing, inner.lastAxe) > 700);
                                boolean flagx;
                                if (mc.player.isUsingItem() && isShield(mc.player.getActiveItem())) {
                                    flagx = true;
                                } else {
                                    flagx = false;
                                }

                                if (this.flag38 && this.isShieldReady()) {
                                    this.updateThreats();
                                }

                                boolean flag1;
                                if (!flagx && !this.flag36) {
                                    flag1 = false;
                                } else {
                                    flag1 = true;
                                }

                                this.flag38 = flag1;
                                if (mc.currentScreen != null || !mc.options.useKey.isPressed() || mc.player.isUsingItem() && !flagx) {
                                    this.flag36 = false;
                                } else if (flagx || this.flag36) {
                                    if (flagx) {
                                        this.offHand2 = mc.player.getActiveHand();
                                    }

                                    if (!this.canBlockImmediately(mc.player.getStackInHand(this.offHand2))) {
                                        if (this.flag36) {
                                            this.flag36 = false;
                                            ItemStack stackInHand = mc.player.getStackInHand(this.offHand2);
                                            if (isShield(stackInHand) && !mc.player.getItemCooldownManager().isCoolingDown(stackInHand)) {
                                                this.flag37 = true;

                                                MinecraftClient client;
                                                ClientPlayerInteractionManager interactionManager;
                                                try {
                                                    MinecraftClient client2 = mc;
                                                    interactionManager = client2.interactionManager;
                                                    client = mc;
                                                } catch (Throwable throwable) {
                                                    this.flag37 = false;
                                                    throw throwable;
                                                }

                                                interactionManager.interactItem(client.player, this.offHand2);
                                                this.flag37 = false;
                                            }

                                            return;
                                        }
                                    } else if (flagx) {
                                        mc.interactionManager.stopUsingItem(mc.player);
                                        this.flag36 = true;
                                        return;
                                    }

                                    return;
                                }

                                return;
                            }

                            this.attackTrackerFor((Integer)id2).lastAxe = this.lastAxe2;
                        }
                    }

                    this.attackTrackerFor((Integer)id).swing(this.lastAxe2);
                }
            }

            this.resetState();
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (nativeModuleGate && !packetEvent.isSend()) {
            Packet packet = packetEvent.getPacket();
            if (packet instanceof EntityAnimationS2CPacket) {
                if (((EntityAnimationS2CPacket)packet).getAnimationId() == 0) {
                    this.queue4.add(((EntityAnimationS2CPacket)packet).getEntityId());
                }
            } else {
                Packet packet2 = packetEvent.getPacket();
                if (packet2 instanceof EntityEquipmentUpdateS2CPacket) {
                    for (Object object : ((EntityEquipmentUpdateS2CPacket)packet2).getEquipmentList()) {
                        if (((Pair)object).getFirst() == EquipmentSlot.MAINHAND && disablesShield((ItemStack)((Pair)object).getSecond())) {
                            this.queue5.add(((EntityEquipmentUpdateS2CPacket)packet2).getEntityId());
                        }
                    }
                }
            }
        }
    }

    private boolean canBlockImmediately(ItemStack stackInHand) {
        Object object = stackInHand.get(DataComponentTypes.BLOCKS_ATTACKS);
        int blockDelayTicks;
        if (object != null) {
            blockDelayTicks = ((BlocksAttacksComponent)object).getBlockDelayTicks();
        } else {
            blockDelayTicks = 5;
        }

        int latencyTicks = latencyTicks();
        Iterator iterator = this.nearbyThreats().iterator();

        boolean flagx;
        while (true) {
            if (iterator.hasNext()) {
                Object target = iterator.next();
                if (!this.isShieldBreaker((LivingEntity)target) || !willHitUs((LivingEntity)target, latencyTicks) || this.isBetweenHits((LivingEntity)target, blockDelayTicks, latencyTicks)) {
                    continue;
                }

                flagx = true;
                break;
            }

            flagx = false;
            break;
        }

        return flagx;
    }

    private boolean isShieldReady() {
        ItemStack stackInHand = mc.player.getStackInHand(this.offHand2);
        boolean flagx;
        if (isShield(stackInHand) && mc.player.getItemCooldownManager().isCoolingDown(stackInHand)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean isBetweenHits(LivingEntity target, int blockDelayTicks, int latencyTicks) {
        Object object = this.map10.get(target.getId());
        boolean flag1;
        if (object != null && this.mode.is("Between hits")) {
            int i = attackInterval(target, (ShieldDesync.Inner_kh)object);
            boolean flagx;
            if (i - latencyTicks >= blockDelayTicks + 3 && this.lastAxe2 - ((ShieldDesync.Inner_kh)object).lastSwing < i - latencyTicks) {
                flagx = true;
            } else {
                flagx = false;
            }

            flag1 = flagx;
        } else {
            flag1 = false;
        }

        return flag1;
    }

    private static boolean isLineOfSightClear(LivingEntity target, Vec3d eyePos) {
        boolean flagx;
        if (!isUnobstructed(target, eyePos, mc.player.getEyePos()) && !isUnobstructed(target, eyePos, mc.player.getBoundingBox().getCenter())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private static int attackInterval(LivingEntity target, ShieldDesync.Inner_kh inner) {
        int interval = inner.interval;
        int k;
        if (target instanceof PlayerEntity) {
            double attributeValue = Math.max(0.1, ((PlayerEntity)target).getAttributeValue(EntityAttributes.ATTACK_SPEED));
            double d1;
            if (!(20.0 / attributeValue > 15.0)) {
                if (20.0 / attributeValue != 15.0) {
                    if (15.0 > 20.0 / attributeValue) {
                        if (!disablesShield(((PlayerEntity)target).getMainHandStack())) {
                            d1 = 20.0 / attributeValue;
                        } else {
                            d1 = 20.0;
                        }
                    } else {
                        d1 = 20.0 / attributeValue;
                    }
                } else {
                    d1 = 20.0 / attributeValue;
                }
            } else {
                d1 = 20.0 / attributeValue;
            }

            int j;
            if (inner.interval == 0) {
                j = (int)(d1 * 0.6);
            } else {
                j = Math.min((int)(d1 * 0.6), interval + -3);
            }

            k = j;
        } else {
            k = Math.min(17, interval + -3);
        }

        return k;
    }

    private static double boxDistance(Box box2, Box box) {
        double d0 = Math.max(0.0, Math.max(box2.minX - box.maxX, box.minX - box2.maxX));
        double d1 = Math.max(0.0, Math.max(box2.minY - box.maxY, box.minY - box2.maxY));
        double d2 = Math.max(0.0, Math.max(box2.minZ - box.maxZ, box.minZ - box2.maxZ));
        return Math.sqrt(d1 * d1 + d0 * d0 + d2 * d2);
    }

    private boolean isValidThreat(LivingEntity target) {
        if (target != mc.player && target.isAlive() && !target.isSpectator()) {
            if (target instanceof MobEntity) {
                return this.threats.getValue("Mobs");
            }

            if (target instanceof PlayerEntity
                && this.threats.getValue("Players")
                && (this.threats.getValue("Friends") || !Client.get().friendManager().isFriend(((PlayerEntity)target).getName().getString()))) {
                boolean flagx;
                if (!this.threats.getValue("Teammates") && TeamUtil.isTeammate(mc.player, (PlayerEntity)target)) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                return flagx;
            }
        }

        return false;
    }

    private static int latencyTicks() {
        PlayerListEntry playerListEntry = mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid());
        int latency;
        if (playerListEntry != null) {
            latency = Math.max(0, playerListEntry.getLatency());
        } else {
            latency = 0;
        }

        return Math.min(8, MathHelper.ceil((float)latency / 50.0F) + 1);
    }

    private void updateThreats() {
        Iterator iterator = this.nearbyThreats().iterator();
        Object object = null;

        while (iterator.hasNext()) {
            Object object2 = iterator.next();
            Object object3 = this.map10.get(((LivingEntity)object2).getId());
            Object object4;
            if (object3 != null) {
                if (this.lastAxe2 - ((ShieldDesync.Inner_kh)object3).lastSwing > 4) {
                    object4 = object;
                } else {
                    Object object5;
                    label34: {
                        if (object != null) {
                            double squaredDistance = ((LivingEntity)object2).squaredDistanceTo(mc.player);
                            double squaredDistance2 = ((LivingEntity)object).squaredDistanceTo(mc.player);
                            if (squaredDistance > squaredDistance2) {
                                object5 = object;
                                break label34;
                            }

                            if (squaredDistance == squaredDistance2) {
                                object5 = object;
                                break label34;
                            }

                            if (!(squaredDistance2 > squaredDistance)) {
                                object5 = object;
                                break label34;
                            }
                        }

                        object5 = object2;
                    }

                    object4 = object5;
                }
            } else {
                object4 = object;
            }

            object = object4;
        }

        if (object != null) {
            this.attackTrackerFor(((LivingEntity)object).getId()).lastAxe = this.lastAxe2;
        }
    }

    private Iterable<LivingEntity> nearbyThreats() {
        return mc.world.getEntitiesByClass(LivingEntity.class, mc.player.getBoundingBox().expand(10.0), this::isValidThreat);
    }

    private static boolean willHitUs(LivingEntity target, int latencyTicks) {
        Box box = mc.player.getBoundingBox();
        Vec3d vec = motionOf(target).subtract(motionOf(mc.player));
        Box box1 = AttackAura.serverBox(target);
        boolean flagx;
        if (target instanceof PlayerEntity) {
            flagx = false;
        } else {
            flagx = true;
        }

        double d0;
        if (!flagx) {
            d0 = ((PlayerEntity)target).getAttributeValue(EntityAttributes.ENTITY_INTERACTION_RANGE) + 0.5;
        } else {
            d0 = 1.4;
        }

        double maxValue;
        if (latencyTicks + 1 < 0) {
            maxValue = Double.MAX_VALUE;
        } else {
            double maxValue2 = Double.MAX_VALUE;
            int i = 0;

            while (true) {
                Box box2 = box1.offset(vec.multiply((double)i));
                Vec3d eyePos = new Vec3d(box2.getCenter().x, box2.minY + (double)target.getStandingEyeHeight(), box2.getCenter().z);
                double distance;
                if (!flagx) {
                    distance = closestPoint(eyePos, box).distanceTo(eyePos);
                } else {
                    distance = boxDistance(box2, box);
                }

                double maxValue3 = Math.min(maxValue2, distance);
                if (i + 1 > latencyTicks + 1) {
                    maxValue = maxValue3;
                    break;
                }

                int j = i + 1;
                maxValue2 = maxValue3;
                i = j;
            }
        }

        boolean flag2x;
        if (maxValue > d0) {
            flag2x = false;
        } else {
            Vec3d eyePos = target.getEyePos();
            Vec3d vec2 = closestPoint(eyePos, box).subtract(eyePos);
            if (!flagx) {
                double length = vec2.length();
                if (length > 1.5 || length == 1.5 || !(1.5 > length)) {
                    double dot = Vec3d.fromPolar(target.getPitch(), target.getHeadYaw()).dotProduct(vec2.normalize());
                    double cos = COS;
                    boolean flag1;
                    if ((dot > cos || dot == cos) && isLineOfSightClear(target, eyePos)) {
                        flag1 = true;
                    } else {
                        flag1 = false;
                    }

                    return flag1;
                }
            }

            flag2x = true;
        }

        return flag2x;
    }

    private static boolean disablesShield(ItemStack mainHandStack) {
        Object object = mainHandStack.get(DataComponentTypes.WEAPON);
        boolean flagx;
        if (object != null && ((WeaponComponent)object).disableBlockingForSeconds() > 0.0F) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private ShieldDesync.Inner_kh attackTrackerFor(int id) {
        return this.map10.computeIfAbsent(id, var0 -> new ShieldDesync.Inner_kh());
    }

    private void resetState() {
        this.queue4.clear();
        this.queue5.clear();
        this.map10.clear();
        this.flag36 = false;
        this.flag38 = false;
    }

    private boolean isShieldBreaker(LivingEntity target) {
        boolean flag1;
        if (!(target.getWeaponDisableBlockingForSeconds() > 0.0F) && !disablesShield(target.getMainHandStack())) {
            boolean flagx;
            label20: {
                Object object = this.map10.get(target.getId());
                if (this.rememberAxeSwaps.getValue() && target instanceof PlayerEntity && object != null) {
                    int lastAxe = this.lastAxe2;
                    int lastAxe2 = ((ShieldDesync.Inner_kh)object).lastAxe;
                    if (lastAxe - lastAxe2 <= 600) {
                        flagx = true;
                        break label20;
                    }
                }

                flagx = false;
            }

            flag1 = flagx;
        } else {
            flag1 = true;
        }

        return flag1;
    }

    private static boolean isUnobstructed(LivingEntity target, Vec3d eyePos, Vec3d eyePos2) {
        boolean flagx;
        if (mc.world.raycast(new RaycastContext(eyePos, eyePos2, ShapeType.COLLIDER, FluidHandling.NONE, target)).getType() != Type.MISS) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private static Vec3d motionOf(LivingEntity target) {
        Vec3d zero = new Vec3d(target.getX() - target.lastX, 0.0, target.getZ() - target.lastZ);
        Vec3d zero2;
        if (!(zero.lengthSquared() > 4.0)) {
            zero2 = zero;
        } else {
            zero2 = Vec3d.ZERO;
        }

        return zero2;
    }

    private static boolean isShield(ItemStack stackInHand) {
        return stackInHand.contains(DataComponentTypes.BLOCKS_ATTACKS);
    }

    private static Vec3d closestPoint(Vec3d eyePos, Box box) {
        return new Vec3d(
            MathHelper.clamp(eyePos.x, box.minX, box.maxX),
            MathHelper.clamp(eyePos.y, box.minY, box.maxY),
            MathHelper.clamp(eyePos.z, box.minZ, box.maxZ)
        );
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Subscribe
    public void onUsingItem(UseItemEvent useItemEvent) {
        if (useItemEvent.getType() == -1
            && this.flag36
            && !this.flag37
            && mc.player != null
            && useItemEvent.getHand() != null
            && isShield(mc.player.getStackInHand(useItemEvent.getHand()))) {
            useItemEvent.cancel();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    static {
        PreLaunch.confirmNativeTrust(ShieldDesync.class);
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_kh {
        public int lastSwing = -1073741824;
        public int lastAxe = -1073741824;
        public int interval;

        public void swing(int lastSwing) {
            int lastSwing2 = this.lastSwing;
            if (lastSwing - lastSwing2 >= 2) {
                int interval;
                if (lastSwing - lastSwing2 <= 60) {
                    interval = lastSwing - lastSwing2;
                } else {
                    interval = 0;
                }

                this.interval = interval;
                this.lastSwing = lastSwing;
            }
        }
    }
}
