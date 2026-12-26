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
    private static final int INT_VALUE = 10;
    private static final int INT_VALUE_2 = 600;
    private static final int INT_VALUE_3 = 700;
    private static final int INT_VALUE_4 = 4;
    private static final int INT_VALUE_5 = 8;
    private static final int INT_VALUE_6 = 3;
    private static final int INT_VALUE_7 = 60;
    private static final int INT_VALUE_8 = 20;
    private static final int INT_VALUE_9 = 3;
    private static final double DOUBLE_VALUE = 0.6;
    private static final double DOUBLE_VALUE_2 = 20.0;
    private static final double DOUBLE_VALUE_3 = 15.0;
    private static final double DOUBLE_VALUE_4 = 0.5;
    private static final double DOUBLE_VALUE_5 = 1.4;
    private static final double DOUBLE_VALUE_6 = 1.5;
    private static final double DOUBLE_VALUE_7 = Math.cos(Math.toRadians(60.0));
    private static final double DOUBLE_VALUE_8 = 4.0;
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
    private final Queue<Integer> queue = new ConcurrentLinkedQueue<>();
    private final Queue<Integer> queue2 = new ConcurrentLinkedQueue<>();
    private final Map<Integer, ShieldDesync.Inner_kh> map = new HashMap<>();
    private int intValue;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private Hand hand = Hand.OFF_HAND;

    public static ShieldDesync get() {
        return Modules.get(ShieldDesync.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (nativeModuleGate) {
            if (mc.player != null && mc.world != null && mc.interactionManager != null) {
                this.intValue++;

                while (true) {
                    Object object = this.queue.poll();
                    if (object == null) {
                        while (true) {
                            Object object1 = this.queue2.poll();
                            if (object1 == null) {
                                this.map.values().removeIf(var1x -> this.intValue - Math.max(var1x.lastSwing, var1x.lastAxe) > 700);
                                boolean flagx;
                                if (mc.player.isUsingItem() && priv_hdw(mc.player.getActiveItem())) {
                                    flagx = true;
                                } else {
                                    flagx = false;
                                }

                                if (this.flag3 && this.priv_gdv()) {
                                    this.priv_fdv();
                                }

                                boolean flag1;
                                if (!flagx && !this.flag) {
                                    flag1 = false;
                                } else {
                                    flag1 = true;
                                }

                                this.flag3 = flag1;
                                if (mc.currentScreen != null || !mc.options.useKey.isPressed() || mc.player.isUsingItem() && !flagx) {
                                    this.flag = false;
                                } else if (flagx || this.flag) {
                                    if (flagx) {
                                        this.hand = mc.player.getActiveHand();
                                    }

                                    if (!this.priv_ldv(mc.player.getStackInHand(this.hand))) {
                                        if (this.flag) {
                                            this.flag = false;
                                            ItemStack itemstack = mc.player.getStackInHand(this.hand);
                                            if (priv_hdw(itemstack) && !mc.player.getItemCooldownManager().isCoolingDown(itemstack)) {
                                                this.flag2 = true;

                                                MinecraftClient minecraftclient1;
                                                ClientPlayerInteractionManager clientplayerinteractionmanager;
                                                try {
                                                    MinecraftClient minecraftclient = mc;
                                                    clientplayerinteractionmanager = minecraftclient.interactionManager;
                                                    minecraftclient1 = mc;
                                                } catch (Throwable var10) {
                                                    this.flag2 = false;
                                                    throw var10;
                                                }

                                                clientplayerinteractionmanager.interactItem(minecraftclient1.player, this.hand);
                                                this.flag2 = false;
                                            }

                                            return;
                                        }
                                    } else if (flagx) {
                                        mc.interactionManager.stopUsingItem(mc.player);
                                        this.flag = true;
                                        return;
                                    }

                                    return;
                                }

                                return;
                            }

                            this.priv_odv((Integer)object1).lastAxe = this.intValue;
                        }
                    }

                    this.priv_odv((Integer)object).swing(this.intValue);
                }
            }

            this.priv_vdv();
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (nativeModuleGate && !var1.isSend()) {
            Packet packet = var1.getPacket();
            if (packet instanceof EntityAnimationS2CPacket) {
                if (((EntityAnimationS2CPacket)packet).getAnimationId() == 0) {
                    this.queue.add(((EntityAnimationS2CPacket)packet).getEntityId());
                }
            } else {
                Packet packet1 = var1.getPacket();
                if (packet1 instanceof EntityEquipmentUpdateS2CPacket) {
                    for (Object object : ((EntityEquipmentUpdateS2CPacket)packet1).getEquipmentList()) {
                        if (((Pair)object).getFirst() == EquipmentSlot.MAINHAND && priv_kdw((ItemStack)((Pair)object).getSecond())) {
                            this.queue2.add(((EntityEquipmentUpdateS2CPacket)packet1).getEntityId());
                        }
                    }
                }
            }
        }
    }

    private boolean priv_ldv(ItemStack var1) {
        Object object = var1.get(DataComponentTypes.BLOCKS_ATTACKS);
        int i;
        if (object != null) {
            i = ((BlocksAttacksComponent)object).getBlockDelayTicks();
        } else {
            i = 5;
        }

        int j = priv_aadv();
        Iterator iterator = this.priv_pdv().iterator();

        boolean flagx;
        while (true) {
            if (iterator.hasNext()) {
                Object object1 = iterator.next();
                if (!this.priv_mdv((LivingEntity)object1) || !priv_bbdv((LivingEntity)object1, j) || this.priv_ndv((LivingEntity)object1, i, j)) {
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

    private boolean priv_gdv() {
        ItemStack itemstack = mc.player.getStackInHand(this.hand);
        boolean flagx;
        if (priv_hdw(itemstack) && mc.player.getItemCooldownManager().isCoolingDown(itemstack)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean priv_ndv(LivingEntity var1, int var2, int var3) {
        Object object = this.map.get(var1.getId());
        boolean flag1;
        if (object != null && this.mode.is("Between hits")) {
            int i = priv_ydv(var1, (ShieldDesync.Inner_kh)object);
            boolean flagx;
            if (i - var3 >= var2 + 3 && this.intValue - ((ShieldDesync.Inner_kh)object).lastSwing < i - var3) {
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

    private static boolean priv_adw(LivingEntity var0, Vec3d var1) {
        boolean flagx;
        if (!priv_bdw(var0, var1, mc.player.getEyePos()) && !priv_bdw(var0, var1, mc.player.getBoundingBox().getCenter())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private static int priv_ydv(LivingEntity var0, ShieldDesync.Inner_kh var1) {
        int i = var1.interval;
        int k;
        if (var0 instanceof PlayerEntity) {
            double d0 = Math.max(0.1, ((PlayerEntity)var0).getAttributeValue(EntityAttributes.ATTACK_SPEED));
            double d1;
            if (!(20.0 / d0 > 15.0)) {
                if (20.0 / d0 != 15.0) {
                    if (15.0 > 20.0 / d0) {
                        if (!priv_kdw(((PlayerEntity)var0).getMainHandStack())) {
                            d1 = 20.0 / d0;
                        } else {
                            d1 = 20.0;
                        }
                    } else {
                        d1 = 20.0 / d0;
                    }
                } else {
                    d1 = 20.0 / d0;
                }
            } else {
                d1 = 20.0 / d0;
            }

            int j;
            if (var1.interval == 0) {
                j = (int)(d1 * 0.6);
            } else {
                j = Math.min((int)(d1 * 0.6), i + -3);
            }

            k = j;
        } else {
            k = Math.min(17, i + -3);
        }

        return k;
    }

    private static double priv_jdw(Box var0, Box var1) {
        double d0 = Math.max(0.0, Math.max(var0.minX - var1.maxX, var1.minX - var0.maxX));
        double d1 = Math.max(0.0, Math.max(var0.minY - var1.maxY, var1.minY - var0.maxY));
        double d2 = Math.max(0.0, Math.max(var0.minZ - var1.maxZ, var1.minZ - var0.maxZ));
        return Math.sqrt(d1 * d1 + d0 * d0 + d2 * d2);
    }

    private boolean priv_wdv(LivingEntity var1) {
        if (var1 != mc.player && var1.isAlive() && !var1.isSpectator()) {
            if (var1 instanceof MobEntity) {
                return this.threats.getValue("Mobs");
            }

            if (var1 instanceof PlayerEntity
                && this.threats.getValue("Players")
                && (this.threats.getValue("Friends") || !Client.get().friendManager().isFriend(((PlayerEntity)var1).getName().getString()))) {
                boolean flagx;
                if (!this.threats.getValue("Teammates") && TeamUtil.isTeammate(mc.player, (PlayerEntity)var1)) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                return flagx;
            }
        }

        return false;
    }

    private static int priv_aadv() {
        PlayerListEntry playerlistentry = mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid());
        int i;
        if (playerlistentry != null) {
            i = Math.max(0, playerlistentry.getLatency());
        } else {
            i = 0;
        }

        return Math.min(8, MathHelper.ceil((float)i / 50.0F) + 1);
    }

    private void priv_fdv() {
        Iterator iterator = this.priv_pdv().iterator();
        Object object = null;

        while (iterator.hasNext()) {
            Object object1 = iterator.next();
            Object object2 = this.map.get(((LivingEntity)object1).getId());
            Object object3;
            if (object2 != null) {
                if (this.intValue - ((ShieldDesync.Inner_kh)object2).lastSwing > 4) {
                    object3 = object;
                } else {
                    Object object4;
                    label34: {
                        if (object != null) {
                            double d0 = ((LivingEntity)object1).squaredDistanceTo(mc.player);
                            double d1 = ((LivingEntity)object).squaredDistanceTo(mc.player);
                            if (d0 > d1) {
                                object4 = object;
                                break label34;
                            }

                            if (d0 == d1) {
                                object4 = object;
                                break label34;
                            }

                            if (!(d1 > d0)) {
                                object4 = object;
                                break label34;
                            }
                        }

                        object4 = object1;
                    }

                    object3 = object4;
                }
            } else {
                object3 = object;
            }

            object = object3;
        }

        if (object != null) {
            this.priv_odv(((LivingEntity)object).getId()).lastAxe = this.intValue;
        }
    }

    private Iterable<LivingEntity> priv_pdv() {
        return mc.world.getEntitiesByClass(LivingEntity.class, mc.player.getBoundingBox().expand(10.0), this::priv_wdv);
    }

    private static boolean priv_bbdv(LivingEntity var0, int var1) {
        Box box = mc.player.getBoundingBox();
        Vec3d vec3d = priv_tdw(var0).subtract(priv_tdw(mc.player));
        Box box1 = AttackAura.serverBox(var0);
        boolean flagx;
        if (var0 instanceof PlayerEntity) {
            flagx = false;
        } else {
            flagx = true;
        }

        double d0;
        if (!flagx) {
            d0 = ((PlayerEntity)var0).getAttributeValue(EntityAttributes.ENTITY_INTERACTION_RANGE) + 0.5;
        } else {
            d0 = 1.4;
        }

        double d1;
        if (var1 + 1 < 0) {
            d1 = Double.MAX_VALUE;
        } else {
            double d2 = Double.MAX_VALUE;
            int i = 0;

            while (true) {
                Box box2 = box1.offset(vec3d.multiply((double)i));
                Vec3d vec3d1 = new Vec3d(box2.getCenter().x, box2.minY + (double)var0.getStandingEyeHeight(), box2.getCenter().z);
                double d3;
                if (!flagx) {
                    d3 = priv_cdw(vec3d1, box).distanceTo(vec3d1);
                } else {
                    d3 = priv_jdw(box2, box);
                }

                double d4 = Math.min(d2, d3);
                if (i + 1 > var1 + 1) {
                    d1 = d4;
                    break;
                }

                int j = i + 1;
                d2 = d4;
                i = j;
            }
        }

        boolean flag2x;
        if (d1 > d0) {
            flag2x = false;
        } else {
            Vec3d vec3d2 = var0.getEyePos();
            Vec3d vec3d3 = priv_cdw(vec3d2, box).subtract(vec3d2);
            if (!flagx) {
                double d5 = vec3d3.length();
                if (d5 > 1.5 || d5 == 1.5 || !(1.5 > d5)) {
                    double d6 = Vec3d.fromPolar(var0.getPitch(), var0.getHeadYaw()).dotProduct(vec3d3.normalize());
                    double d7 = DOUBLE_VALUE_7;
                    boolean flag1;
                    if ((d6 > d7 || d6 == d7) && priv_adw(var0, vec3d2)) {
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

    private static boolean priv_kdw(ItemStack var0) {
        Object object = var0.get(DataComponentTypes.WEAPON);
        boolean flagx;
        if (object != null && ((WeaponComponent)object).disableBlockingForSeconds() > 0.0F) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private ShieldDesync.Inner_kh priv_odv(int var1) {
        return this.map.computeIfAbsent(var1, var0 -> new ShieldDesync.Inner_kh());
    }

    private void priv_vdv() {
        this.queue.clear();
        this.queue2.clear();
        this.map.clear();
        this.flag = false;
        this.flag3 = false;
    }

    private boolean priv_mdv(LivingEntity var1) {
        boolean flag1;
        if (!(var1.getWeaponDisableBlockingForSeconds() > 0.0F) && !priv_kdw(var1.getMainHandStack())) {
            boolean flagx;
            label20: {
                Object object = this.map.get(var1.getId());
                if (this.rememberAxeSwaps.getValue() && var1 instanceof PlayerEntity && object != null) {
                    int i = this.intValue;
                    int j = ((ShieldDesync.Inner_kh)object).lastAxe;
                    if (i - j <= 600) {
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

    private static boolean priv_bdw(LivingEntity var0, Vec3d var1, Vec3d var2) {
        boolean flagx;
        if (mc.world.raycast(new RaycastContext(var1, var2, ShapeType.COLLIDER, FluidHandling.NONE, var0)).getType() != Type.MISS) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private static Vec3d priv_tdw(LivingEntity var0) {
        Vec3d vec3d = new Vec3d(var0.getX() - var0.lastX, 0.0, var0.getZ() - var0.lastZ);
        Vec3d vec3d1;
        if (!(vec3d.lengthSquared() > 4.0)) {
            vec3d1 = vec3d;
        } else {
            vec3d1 = Vec3d.ZERO;
        }

        return vec3d1;
    }

    private static boolean priv_hdw(ItemStack var0) {
        return var0.contains(DataComponentTypes.BLOCKS_ATTACKS);
    }

    private static Vec3d priv_cdw(Vec3d var0, Box var1) {
        return new Vec3d(
            MathHelper.clamp(var0.x, var1.minX, var1.maxX),
            MathHelper.clamp(var0.y, var1.minY, var1.maxY),
            MathHelper.clamp(var0.z, var1.minZ, var1.maxZ)
        );
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_vdv();
    }

    @Subscribe
    public void onUsingItem(UseItemEvent var1) {
        if (var1.getType() == -1
            && this.flag
            && !this.flag2
            && mc.player != null
            && var1.getHand() != null
            && priv_hdw(mc.player.getStackInHand(var1.getHand()))) {
            var1.cancel();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_vdv();
    }

    static {
        PreLaunch.confirmNativeTrust(ShieldDesync.class);
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_kh {
        public int lastSwing = -1073741824;
        public int lastAxe = -1073741824;
        public int interval;

        public void swing(int var1) {
            int i = this.lastSwing;
            if (var1 - i >= 2) {
                int j;
                if (var1 - i <= 60) {
                    j = var1 - i;
                } else {
                    j = 0;
                }

                this.interval = j;
                this.lastSwing = var1;
            }
        }
    }
}
