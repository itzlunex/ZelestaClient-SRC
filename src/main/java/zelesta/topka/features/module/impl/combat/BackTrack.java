package zelesta.topka.features.module.impl.combat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityPosition;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.TrackedPosition;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EnterReconfigurationS2CPacket;
import net.minecraft.client.util.BufferAllocator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.engine.PreLaunch;
import zelesta.mixins.PlayerInteractEntityC2SPacketAccessor;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BoxPipeline;

@ModuleInfo(
    name = "BackTrack",
    desc = "Delays target positions",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class BackTrack extends Module {
    private static volatile boolean nativeModuleGate = true;
    private static final Logger LOGGER = LoggerFactory.getLogger("client/BackTrack");
    private static final float FLOAT_VALUE = 400.0F;
    private static final long LONG_VALUE = 2000L;
    private static final long LONG_VALUE_2 = 200L;
    private static final long LONG_VALUE_3 = 1500L;
    private static final double DOUBLE_VALUE = 0.1;
    private static final double DOUBLE_VALUE_2 = 1.0E-4;
    private static final long LONG_VALUE_4 = 50L;
    private static final float FLOAT_VALUE_2 = 30000.0F;
    public final NumberSetting minRange = new NumberSetting(this, "Min range", 0.0F, 0.0F, 10.0F, 0.1F);
    public final NumberSetting maxRange = new NumberSetting(this, "Max range", 6.0F, 0.0F, 10.0F, 0.1F);
    public final NumberSetting delay = new NumberSetting(this, "Delay", 30000.0F, 0.0F, 30000.0F, 10.0F);
    public final BooleanSetting onlyWhenAhead = new BooleanSetting(this, "Only when ahead", false);
    public final ColorSetting boxColor = new ColorSetting(this, "Box color", -4806145);
    private final ArrayDeque<BackTrack.Data_mb> arrayDeque = new ArrayDeque<>();
    private final TrackedPosition trackedPosition = new TrackedPosition();
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);
    private volatile int intValue = -1;
    private volatile BackTrack.Data_ji dataJi;
    private volatile long longValue;
    private volatile long longValue2;
    private volatile long longValue3;
    private volatile boolean flag;
    private long longValue4;
    private float floatValue;
    private Vec3d vec3d;

    public static BackTrack get() {
        return Modules.get(BackTrack.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (nativeModuleGate) {
            if (mc.player != null && mc.world != null) {
                AttackAura attackaura = AttackAura.get();
                if (attackaura != null && attackaura.isEnabled() && AttackAura.target != null) {
                    this.priv_pde(AttackAura.target);
                }

                this.priv_ude();
            } else {
                this.priv_fde();
            }
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (nativeModuleGate) {
            ClientPlayerEntity clientplayerentity = mc.player;
            if (clientplayerentity != null && mc.world != null) {
                Packet packet = var1.getPacket();
                if (var1.isSend()) {
                    if (packet instanceof PlayerInteractEntityC2SPacket) {
                        this.priv_pde(mc.world.getEntityById(((PlayerInteractEntityC2SPacketAccessor)packet).getEntityId()));
                    }
                } else if (packet instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)packet).getEntityId() == clientplayerentity.getId()) {
                    var1.cancel();
                } else if (!this.priv_zde(packet, clientplayerentity)) {
                    long i = this.priv_sde(packet);
                    if (i != 0L && i > 0L) {
                        this.longValue2 = System.currentTimeMillis() + i;
                        this.flag = false;
                        boolean queued = false;
                        synchronized (this.arrayDeque) {
                            if (!this.arrayDeque.isEmpty()) {
                                this.arrayDeque.addLast(new BackTrack.Data_mb(packet, System.currentTimeMillis()));
                                var1.cancel();
                                queued = true;
                            }
                        }

                        if (queued) {
                            mc.execute(() -> this.priv_gde(0L));
                        }

                        return;
                    }

                    synchronized (this.arrayDeque) {
                        if (this.arrayDeque.isEmpty() && !this.priv_xde(packet)) {
                            return;
                        }

                        Vec3d vec3dx = this.priv_ide(packet, this.intValue);
                        if (vec3dx != null) {
                            this.trackedPosition.setPos(vec3dx);
                        }

                        this.arrayDeque.addLast(new BackTrack.Data_mb(packet, System.currentTimeMillis()));
                    }

                    var1.cancel();
                    return;
                }
            } else {
                this.priv_fde();
            }
        }
    }

    private long priv_sde(Packet<?> var1) {
        long i;
        if (!(var1 instanceof PlayerPositionLookS2CPacket)
            && !(var1 instanceof DisconnectS2CPacket)
            && !(var1 instanceof GameJoinS2CPacket)
            && !(var1 instanceof PlayerRespawnS2CPacket)
            && !(var1 instanceof EnterReconfigurationS2CPacket)) {
            if (var1 instanceof EntitiesDestroyS2CPacket && ((EntitiesDestroyS2CPacket)var1).getEntityIds().contains(this.intValue)) {
                i = 200L;
            } else {
                i = 0L;
            }
        } else {
            i = 2000L;
        }

        return i;
    }

    private boolean priv_wde(Entity var1) {
        boolean flagx;
        if (var1 instanceof PlayerEntity && var1 != mc.player && var1.isAlive()) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private void priv_ude() {
        this.priv_vde();
        ArrayList<Packet<?>> toReplay = null;
        boolean flushAll = false;
        synchronized (this.arrayDeque) {
            if (this.arrayDeque.isEmpty()) {
                return;
            }

            long now = System.currentTimeMillis();
            boolean infiniteDelay = this.priv_lde();
            if (this.priv_ode(now) && (infiniteDelay || now - this.arrayDeque.peekFirst().timestamp() < 1500L)) {
                if (!infiniteDelay) {
                    for (; !this.arrayDeque.isEmpty(); toReplay.add(this.arrayDeque.pollFirst().packet())) {
                        long age = now - this.arrayDeque.peekFirst().timestamp();
                        if (age <= this.longValue3) {
                            break;
                        }

                        if (toReplay == null) {
                            toReplay = new ArrayList<>();
                        }
                    }
                }
            } else {
                this.flag = false;
                flushAll = true;
            }
        }

        if (flushAll) {
            this.priv_gde(50L);
        } else if (toReplay != null) {
            for (Packet<?> packet : toReplay) {
                this.priv_nde(packet);
            }
        }
    }

    private Vec3d priv_ede(Packet<?> var1, BackTrack.Data_ji var2) {
        Vec3d vec3dx = this.trackedPosition.getPos();
        this.trackedPosition.setPos(var2.trackedPosition());
        Vec3d vec3d1 = this.priv_ide(var1, var2.id());
        this.trackedPosition.setPos(vec3dx);
        return vec3d1;
    }

    private Vec3d priv_ide(Packet<?> var1, int var2) {
        if (var2 != -1) {
            if (var1 instanceof BundleS2CPacket) {
                Vec3d vec3dx = this.trackedPosition.getPos();
                Iterator iterator = ((BundleS2CPacket)var1).getPackets().iterator();
                Vec3d vec3d1 = null;

                while (iterator.hasNext()) {
                    Vec3d vec3d2 = this.priv_ide((Packet<?>)iterator.next(), var2);
                    Vec3d vec3d3;
                    if (vec3d2 != null) {
                        this.trackedPosition.setPos(vec3d2);
                        vec3d3 = vec3d2;
                    } else {
                        vec3d3 = vec3d1;
                    }

                    vec3d1 = vec3d3;
                }

                this.trackedPosition.setPos(vec3dx);
                return vec3d1;
            }

            if (var1 instanceof EntityPositionS2CPacket && ((EntityPositionS2CPacket)var1).entityId() == var2) {
                EntityPosition entityposition1 = ((EntityPositionS2CPacket)var1).change();
                return entityposition1.position();
            }

            if (var1 instanceof EntityPositionSyncS2CPacket && ((EntityPositionSyncS2CPacket)var1).id() == var2) {
                EntityPosition entityposition = ((EntityPositionSyncS2CPacket)var1).values();
                return entityposition.position();
            }

            if (var1 instanceof EntityS2CPacket && ((EntityS2CPacket)var1).id == var2 && ((EntityS2CPacket)var1).isPositionChanged()) {
                return this.trackedPosition
                    .withDelta((long)((EntityS2CPacket)var1).getDeltaX(), (long)((EntityS2CPacket)var1).getDeltaY(), (long)((EntityS2CPacket)var1).getDeltaZ());
            }
        }

        return null;
    }

    private void priv_nde(Packet<?> var1) {
        if (var1 != null && mc.getNetworkHandler() != null) {
            try {
                ((Packet)var1).apply(mc.getNetworkHandler());
            } catch (Throwable var3) {
            }
        }
    }

    private static double priv_yde(Vec3d var0, Box var1) {
        return new Vec3d(
                MathHelper.clamp(var0.x, var1.minX, var1.maxX),
                MathHelper.clamp(var0.y, var1.minY, var1.maxY),
                MathHelper.clamp(var0.z, var1.minZ, var1.maxZ)
            )
            .squaredDistanceTo(var0);
    }

    private void priv_vde() {
        Entity entity;
        if (mc.world == null) {
            entity = null;
        } else {
            entity = mc.world.getEntityById(this.intValue);
        }

        BackTrack.Data_ji backtrack$data_ji;
        if (!this.priv_wde(entity)) {
            backtrack$data_ji = null;
        } else {
            backtrack$data_ji = new BackTrack.Data_ji(
                entity.getId(), entity.getBoundingBox(), entity.getEntityPos(), entity.getTrackedPosition().getPos(), mc.player.getEyePos()
            );
        }

        this.dataJi = backtrack$data_ji;
    }

    private boolean priv_lde() {
        float f = this.delay.getValue();
        boolean flagx;
        if (!(f > 30000.0F) && f != 30000.0F) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private void priv_fde() {
        synchronized (this.arrayDeque) {
            this.arrayDeque.clear();
            this.intValue = -1;
            this.flag = false;
            this.dataJi = null;
            this.vec3d = null;
        }
    }

    private void priv_gde(long var1) {
        ArrayList<Packet<?>> drained;
        synchronized (this.arrayDeque) {
            if (this.arrayDeque.isEmpty()) {
                drained = null;
            } else {
                drained = new ArrayList<>(this.arrayDeque.size());

                while (!this.arrayDeque.isEmpty()) {
                    drained.add(this.arrayDeque.pollFirst().packet());
                }
            }

            this.longValue = (long)((ThreadLocalRandom.current().nextDouble() * 0.5 + 0.75) * (double)var1) + System.currentTimeMillis();
        }

        if (drained != null) {
            for (Packet<?> packet : drained) {
                this.priv_nde(packet);
            }
        }
    }

    private boolean priv_zde(Packet<?> var1, ClientPlayerEntity var2) {
        boolean flagx;
        if (!(var1 instanceof PlaySoundS2CPacket)
            && !(var1 instanceof PlaySoundFromEntityS2CPacket)
            && !(var1 instanceof ParticleS2CPacket)
            && !(var1 instanceof EntityAnimationS2CPacket)
            && !(var1 instanceof GameMessageS2CPacket)
            && !(var1 instanceof ChatMessageS2CPacket)
            && !(var1 instanceof HealthUpdateS2CPacket)
            && (!(var1 instanceof EntityTrackerUpdateS2CPacket) || ((EntityTrackerUpdateS2CPacket)var1).id() == var2.getId())
            && (!(var1 instanceof KeepAliveS2CPacket) || !this.priv_lde())
            && (!(var1 instanceof EntityDamageS2CPacket) || ((EntityDamageS2CPacket)var1).entityId() == var2.getId())) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private boolean priv_ode(long var1) {
        BackTrack.Data_ji backtrack$data_ji = this.dataJi;
        if (backtrack$data_ji != null) {
            long i = this.longValue2;
            if ((var1 == i || var1 > i) && !mc.player.isDead()) {
                double d0 = priv_yde(
                    backtrack$data_ji.eye(),
                    backtrack$data_ji.box().offset(this.trackedPosition.getPos().subtract(backtrack$data_ji.entityPosition()))
                );
                if (this.priv_mde(d0)) {
                    boolean flagx;
                    if (this.onlyWhenAhead.getValue() && !(d0 > priv_yde(backtrack$data_ji.eye(), backtrack$data_ji.box()) + 1.0E-4)) {
                        flagx = false;
                    } else {
                        flagx = true;
                    }

                    return flagx;
                }
            }
        }

        return false;
    }

    private boolean priv_rde() {
        synchronized (this.arrayDeque) {
            return !this.arrayDeque.isEmpty();
        }
    }

    private boolean priv_mde(double var1) {
        float f = this.minRange.getValue();
        float f1 = this.maxRange.getValue();
        boolean flagx;
        if ((var1 > (double)f * (double)f || var1 == (double)f * (double)f)
            && !(var1 > (double)f1 * (double)f1)
            && (var1 == (double)f1 * (double)f1 || (double)f1 * (double)f1 > var1)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private boolean priv_xde(Packet<?> var1) {
        BackTrack.Data_ji backtrack$data_ji = this.dataJi;
        long i = System.currentTimeMillis();
        if (this.flag && backtrack$data_ji != null) {
            long j = this.longValue;
            if (i == j || i > j) {
                long k = this.longValue2;
                if (i == k || i > k) {
                    float f = this.delay.getValue();
                    if (f > 0.0F || f != 0.0F && !(0.0F > f)) {
                        if (this.onlyWhenAhead.getValue()) {
                            Vec3d vec3dx = this.priv_ede(var1, backtrack$data_ji);
                            if (vec3dx == null) {
                                return false;
                            }

                            double d0 = priv_yde(
                                backtrack$data_ji.eye(), backtrack$data_ji.box().offset(vec3dx.subtract(backtrack$data_ji.entityPosition()))
                            );
                            if (!this.priv_mde(d0)) {
                                return false;
                            }

                            double d1 = priv_yde(backtrack$data_ji.eye(), backtrack$data_ji.box());
                            if (!(d0 > d1 + 1.0E-4) && (d0 == d1 + 1.0E-4 || d1 + 1.0E-4 > d0)) {
                                return false;
                            }
                        }

                        this.trackedPosition.setPos(backtrack$data_ji.trackedPosition());
                        float f1 = this.delay.getValue();
                        double d2 = ThreadLocalRandom.current().nextDouble();
                        this.longValue3 = (long)(((d2 * 2.0 - 1.0) * 0.1 + 1.0) * (double)f1);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void priv_pde(Entity var1) {
        if (this.priv_wde(var1) && var1.getId() != this.intValue) {
            if (this.priv_rde()) {
                mc.execute(() -> this.priv_gde(0L));
            }

            this.intValue = var1.getId();
            this.flag = false;
            this.priv_vde();
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_fde();
        this.floatValue = 0.0F;
    }

    public boolean isHoldingTarget() {
        return this.priv_rde();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.priv_ude();
            long i = System.nanoTime();
            float f = this.longValue4 > 0L ? (float)(i - this.longValue4) / 1.0E9F : 0.016F;
            this.longValue4 = i;
            f = Math.clamp(f, 0.001F, 0.05F);
            BackTrack.Data_ji backtrack$data_ji = this.dataJi;
            boolean flagx = this.priv_rde() && backtrack$data_ji != null;
            float f1 = flagx ? 1.0F : 0.0F;
            float f2 = flagx ? 20.0F : 14.0F;
            this.floatValue = this.floatValue + (f1 - this.floatValue) * Math.min(1.0F, f * f2);
            if (!(this.floatValue <= 0.002F) && backtrack$data_ji != null) {
                float f3 = MathHelper.clamp(this.floatValue, 0.0F, 1.0F);
                float f4 = f3 * f3 * (3.0F - 2.0F * f3);
                Vec3d vec3dx = this.trackedPosition.getPos();
                if (this.vec3d == null) {
                    this.vec3d = vec3dx;
                } else {
                    this.vec3d = this.vec3d.lerp(vec3dx, 1.0 - Math.exp(-32.0 * (double)f));
                }

                Box box = backtrack$data_ji.box().offset(this.vec3d.subtract(backtrack$data_ji.entityPosition()));
                if (!(box.squaredMagnitude(mc.player.getEntityPos()) > 400.0)) {
                    float f5 = 0.94F + 0.06F * f4;
                    if (f5 < 0.999F) {
                        Vec3d vec3d1 = box.getCenter();
                        box = new Box(
                            vec3d1.x + (box.minX - vec3d1.x) * (double)f5,
                            vec3d1.y + (box.minY - vec3d1.y) * (double)f5,
                            vec3d1.z + (box.minZ - vec3d1.z) * (double)f5,
                            vec3d1.x + (box.maxX - vec3d1.x) * (double)f5,
                            vec3d1.y + (box.maxY - vec3d1.y) * (double)f5,
                            vec3d1.z + (box.maxZ - vec3d1.z) * (double)f5
                        );
                    }

                    int k = (int)(55.0F * f4);
                    int j = (int)(225.0F * f4);
                    if (k > 0 || j > 0) {
                        BoxPipeline.draw(var1, this.bufferAllocator, box, this.boxColor.getValue(), true, true, true, 0.45F, 1.6F * f4, k, j);
                    }
                }
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.priv_pde(var1.getTarget());
            if (var1.getTarget().getId() == this.intValue) {
                this.flag = true;
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_gde(0L);
        this.priv_fde();
        this.floatValue = 0.0F;
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_fde();
        this.floatValue = 0.0F;
        this.longValue4 = 0L;
    }

    static {
        PreLaunch.confirmNativeTrust(BackTrack.class);
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ji(int id, Box box, Vec3d entityPosition, Vec3d trackedPosition, Vec3d eye) {
    }

    @Environment(EnvType.CLIENT)
    private static record Data_mb(Packet<?> packet, long timestamp) {
    }
}
