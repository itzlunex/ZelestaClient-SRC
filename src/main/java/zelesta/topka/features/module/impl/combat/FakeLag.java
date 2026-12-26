package zelesta.topka.features.module.impl.combat;

import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.BabyMod;
import zelesta.topka.features.module.impl.render.Ghosted;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BoxPipeline;
import zelesta.topka.other.utils.render.GlowScene;

@ModuleInfo(
    name = "FakeLag",
    desc = "Delays outgoing packets",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class FakeLag extends Module {
    private static final long LONG_VALUE = 2000L;
    private static final long LONG_VALUE_2 = 500L;
    private static final long LONG_VALUE_3 = 60L;
    private static final double DOUBLE_VALUE = 10.0;
    private static final double DOUBLE_VALUE_2 = 6.0;
    private static final int INT_VALUE = 12;
    private static final long LONG_VALUE_4 = 60L;
    private static final float FLOAT_VALUE = 0.45F;
    private static final float FLOAT_VALUE_2 = 1.8F;
    public final NumberSetting minDelay = new NumberSetting(this, "Min delay", 200.0F, 0.0F, 1000.0F, 10.0F);
    public final NumberSetting maxDelay = new NumberSetting(this, "Max delay", 400.0F, 0.0F, 1000.0F, 10.0F);
    public final NumberSetting damageHold = new NumberSetting(this, "Damage hold", 120.0F, 0.0F, 1000.0F, 10.0F);
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Smart", "Classic");
    public final ModeSetting activeWhen = new ModeSetting(this, "Active when", "Near player", "Always", "Dynamic").setVisible(() -> this.mode.is("Smart"));
    public final ModeSetting renderMode = new ModeSetting(this, "Render", "Ghost", "Box");
    public final BooleanSetting glow = new BooleanSetting(this, "Glow", true);
    public final ColorSetting color = new ColorSetting(this, "Color", -4806145);
    private final Queue<Packet<?>> queue = new ConcurrentLinkedQueue<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);
    private volatile long longValue;
    private volatile long longValue2;
    private long longValue3;
    private long longValue4;
    private long longValue5;
    private boolean flag;
    private long longValue6;
    private int intValue;
    private Vec3d vec3d = Vec3d.ZERO;
    private float[] floatValues;
    private long longValue7;
    private float floatValue;
    private Vec3d vec3d2;

    private boolean priv_edo() {
        boolean flagx;
        if (this.queue.isEmpty()) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    public static FakeLag get() {
        return Modules.get(FakeLag.class);
    }

    private boolean priv_xdo() {
        long i = System.currentTimeMillis();
        long j = this.longValue2;
        boolean flagx;
        if (i != j && i <= j) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }

    private long priv_ido(Packet<?> var1) {
        long i = this.damageHold.getValue().longValue();
        long j;
        if (var1 instanceof PlayerPositionLookS2CPacket || var1 instanceof GameJoinS2CPacket || var1 instanceof PlayerRespawnS2CPacket) {
            j = 2000L;
        } else if (!(var1 instanceof ExplosionS2CPacket) && !(var1 instanceof HealthUpdateS2CPacket)) {
            if (mc.player != null) {
                if (var1 instanceof EntityDamageS2CPacket && ((EntityDamageS2CPacket)var1).entityId() == mc.player.getId()) {
                    return i;
                }

                if (var1 instanceof EntityVelocityUpdateS2CPacket
                    && ((EntityVelocityUpdateS2CPacket)var1).getEntityId() == mc.player.getId()
                    && !((EntityVelocityUpdateS2CPacket)var1).getVelocity().equals(Vec3d.ZERO)) {
                    return i;
                }
            }

            j = 0L;
        } else {
            j = i;
        }

        return j;
    }

    private boolean priv_vdo() {
        long i = this.longValue5;
        if (i != 0L && i > 0L) {
            long j = System.currentTimeMillis();
            long k = this.longValue3;
            if ((j == k || j > k) && !this.priv_odo()) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_odo() {
        if (!mc.player.isUsingItem() && !mc.player.isDead()) {
            long i = System.currentTimeMillis();
            long j = this.longValue;
            if ((i == j || i > j)
                && (!mc.player.isGliding() && !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA) || this.priv_xdo())
                && this.priv_gdo()) {
                return false;
            }
        }

        return true;
    }

    private boolean priv_fdo() {
        PlayerEntity playerentity = this.priv_ldo(6.0);
        boolean flag1;
        if (playerentity != null) {
            Vec3d vec3dx = playerentity.getEntityPos();
            Box box = mc.player.getDimensions(mc.player.getPose()).getBoxAt(this.vec3d);
            double d0 = vec3dx.distanceTo(this.vec3d);
            double d1 = vec3dx.distanceTo(mc.player.getEntityPos());
            boolean flagx;
            if ((d0 > d1 || d0 == d1) && !playerentity.getBoundingBox().intersects(box)) {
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

    private boolean priv_wdo() {
        boolean flagx;
        if (this.priv_ldo(10.0) == null) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private void priv_ndo() {
        if (mc.player != null) {
            boolean flagx;
            if (this.queue.isEmpty()) {
                flagx = false;
            } else {
                flagx = true;
            }

            this.priv_ydo();
            this.longValue5 = this.priv_aado();
            if (flagx) {
                this.longValue3 = System.currentTimeMillis() + (long)((ThreadLocalRandom.current().nextDouble() + 0.5) * 60.0);
            }
        } else {
            this.queue.clear();
        }
    }

    private PlayerEntity priv_ldo(double var1) {
        Iterator iterator = mc.world.getPlayers().iterator();
        double d0 = var1 * var1;
        Object object = null;

        while (iterator.hasNext()) {
            Object object1 = iterator.next();
            double d1;
            Object object2;
            if (object1 == mc.player) {
                d1 = d0;
                object2 = object;
            } else if (!((PlayerEntity)object1).isAlive()) {
                d1 = d0;
                object2 = object;
            } else if (Client.get().friendManager().isFriend(((PlayerEntity)object1).getName().getString())) {
                d1 = d0;
                object2 = object;
            } else {
                double d2 = ((PlayerEntity)object1).getX();
                double d3 = mc.player.getX();
                double d4 = ((PlayerEntity)object1).getZ();
                double d5 = mc.player.getZ();
                double d6;
                Object object3;
                if (!((d2 - d3) * (d2 - d3) + (d4 - d5) * (d4 - d5) > d0)) {
                    if ((d2 - d3) * (d2 - d3) + (d4 - d5) * (d4 - d5) != d0 && !(d0 > (d2 - d3) * (d2 - d3) + (d4 - d5) * (d4 - d5))) {
                        d6 = d0;
                        object3 = object;
                    } else {
                        d6 = (d2 - d3) * (d2 - d3) + (d4 - d5) * (d4 - d5);
                        object3 = object1;
                    }
                } else {
                    d6 = d0;
                    object3 = object;
                }

                d1 = d6;
                object2 = object3;
            }

            d0 = d1;
            object = object2;
        }

        return (PlayerEntity)object;
    }

    private boolean priv_mdo(Packet<?> var1) {
        boolean flagx;
        if (!(var1 instanceof PlayerInteractBlockC2SPacket)
            && !(var1 instanceof PlayerInteractItemC2SPacket)
            && !(var1 instanceof PlayerActionC2SPacket)
            && !(var1 instanceof ClickSlotC2SPacket)
            && !(var1 instanceof ClientStatusC2SPacket)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    private long priv_aado() {
        float f = this.minDelay.getValue();
        return (long)((double)(Math.max(f, this.maxDelay.getValue()) - f) * ThreadLocalRandom.current().nextDouble() + (double)f);
    }

    private boolean priv_gdo() {
        String s = this.activeWhen.getValue();
        int i = s.hashCode();
        int j;
        if (i != -505546721) {
            if (i == 1964277295 && s.equals("Always")) {
                j = 0;
            } else {
                j = -1;
            }
        } else {
            j = !s.equals("Dynamic") ? -1 : 1;
        }

        boolean flag1;
        if (j != 0) {
            boolean flagx;
            if (j != 1) {
                flagx = this.priv_wdo();
            } else {
                flagx = this.priv_fdo();
            }

            flag1 = flagx;
        } else {
            flag1 = true;
        }

        return flag1;
    }

    private void priv_ydo() {
        this.flag = true;

        while (true) {
            Object object = this.queue.poll();
            if (object == null) {
                this.flag = false;
                this.floatValues = null;
                this.intValue = 0;
                return;
            }

            mc.player.networkHandler.sendPacket((Packet)object);
            this.priv_pdo((Packet<?>)object);
        }
    }

    private void priv_pdo(Packet<?> var1) {
        if (var1 instanceof PlayerMoveC2SPacket && ((PlayerMoveC2SPacket)var1).changesPosition()) {
            this.vec3d = new Vec3d(
                ((PlayerMoveC2SPacket)var1).getX(this.vec3d.x),
                ((PlayerMoveC2SPacket)var1).getY(this.vec3d.y),
                ((PlayerMoveC2SPacket)var1).getZ(this.vec3d.z)
            );
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player == null || mc.world == null) {
            this.queue.clear();
        } else if (!this.queue.isEmpty()) {
            if (!this.mode.is("Classic")) {
                if (!this.priv_odo()) {
                    if (this.priv_xdo()) {
                        return;
                    }

                    long i = System.currentTimeMillis();
                    long j = this.longValue4;
                    long k = this.longValue5;
                    if (i - j != k && i - j <= k) {
                        return;
                    }
                }

                this.priv_ndo();
            } else {
                if (!mc.player.isDead()) {
                    long l = System.currentTimeMillis();
                    long i1 = this.longValue4;
                    long j1 = this.longValue5;
                    if (l - i1 != j1 && l - i1 <= j1) {
                        return;
                    }
                }

                this.priv_ndo();
            }
        }
    }

    private void priv_zdo(Packet<?> var1) {
        if (!(var1 instanceof PlayerPositionLookS2CPacket) && !(var1 instanceof PlayerRespawnS2CPacket)) {
            if (var1 instanceof ExplosionS2CPacket
                || mc.player != null && var1 instanceof EntityVelocityUpdateS2CPacket && ((EntityVelocityUpdateS2CPacket)var1).getEntityId() == mc.player.getId()) {
                mc.execute(this::priv_ndo);
            }
        } else {
            this.longValue = System.currentTimeMillis() + 500L;
            mc.execute(() -> {
                this.queue.removeIf(var0 -> !(var0 instanceof KeepAliveC2SPacket) && !(var0 instanceof CommonPongC2SPacket));
                this.priv_ndo();
            });
        }
    }

    private void priv_sdo(Packet<?> var1) {
        if (!this.mode.is("Classic")) {
            long i = this.priv_ido(var1);
            if (i != 0L && i > 0L) {
                this.longValue = i + System.currentTimeMillis();
                mc.execute(this::priv_ndo);
            }
        } else {
            this.priv_zdo(var1);
        }
    }

    private void priv_qdo(PacketEvent var1, Packet<?> var2) {
        if (!(var2 instanceof TeleportConfirmC2SPacket) && !priv_rdo(var2)) {
            long i = System.currentTimeMillis();
            long j = this.longValue;
            if ((i == j || i > j) && !mc.player.isDead()) {
                var1.cancel();
                if (this.queue.isEmpty()) {
                    this.longValue4 = System.currentTimeMillis();
                    this.floatValues = Ghosted.poseOrNeutral(mc.player);
                }

                this.queue.add(var2);
                return;
            }
        } else {
            this.priv_ndo();
        }

        this.priv_pdo(var2);
    }

    private static boolean priv_rdo(Packet<?> var0) {
        boolean flagx;
        if (!(var0 instanceof PlayerInteractEntityC2SPacket)
            && !(var0 instanceof UpdateSelectedSlotC2SPacket)
            && !(var0 instanceof HandSwingC2SPacket)
            && !(var0 instanceof PlayerInteractBlockC2SPacket)
            && !(var0 instanceof PlayerInteractItemC2SPacket)
            && !(var0 instanceof ClickSlotC2SPacket)) {
            flagx = false;
        } else {
            flagx = true;
        }

        return flagx;
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!this.flag) {
            Packet packet = var1.getPacket();
            if (var1.isSend()) {
                if (mc.player != null && mc.world != null) {
                    if (mc.isOnThread()) {
                        if (!this.mode.is("Classic")) {
                            if (!this.priv_udo(packet)) {
                                this.priv_pdo(packet);
                            } else {
                                var1.cancel();
                                if (this.queue.isEmpty()) {
                                    this.longValue4 = System.currentTimeMillis();
                                    this.floatValues = Ghosted.poseOrNeutral(mc.player);
                                }

                                if (packet instanceof PlayerMoveC2SPacket) {
                                    this.intValue++;
                                }

                                this.queue.add(packet);
                            }
                        } else {
                            this.priv_qdo(var1, packet);
                        }
                    } else if (!this.queue.isEmpty()) {
                        var1.cancel();
                        this.queue.add(packet);
                    }
                }
            } else {
                this.priv_sdo(packet);
            }
        }
    }

    public void requestPeekHold(long var1) {
        this.longValue2 = System.currentTimeMillis() + var1;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.queue.clear();
        this.floatValue = 0.0F;
        this.vec3d2 = null;
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null) {
            long i = System.nanoTime();
            float f = this.longValue7 > 0L ? (float)(i - this.longValue7) / 1.0E9F : 0.016F;
            this.longValue7 = i;
            f = Math.clamp(f, 0.001F, 0.05F);
            boolean flagx = this.priv_edo() && this.vec3d != null && this.vec3d != Vec3d.ZERO;
            float f1 = flagx ? 1.0F : 0.0F;
            float f2 = flagx ? 20.0F : 14.0F;
            this.floatValue = this.floatValue + (f1 - this.floatValue) * Math.min(1.0F, f * f2);
            if (!(this.floatValue <= 0.002F)) {
                float f3 = Math.clamp(this.floatValue, 0.0F, 1.0F);
                float f4 = f3 * f3 * (3.0F - 2.0F * f3);
                if (this.vec3d2 != null && this.vec3d2 != Vec3d.ZERO) {
                    if (this.vec3d != null && this.vec3d != Vec3d.ZERO) {
                        double d0 = 1.0 - Math.exp(-32.0 * (double)f);
                        this.vec3d2 = this.vec3d2.lerp(this.vec3d, d0);
                    }
                } else {
                    this.vec3d2 = this.vec3d != null && this.vec3d != Vec3d.ZERO ? this.vec3d : mc.player.getEntityPos();
                }

                boolean flag2 = this.renderMode.is("Ghost");
                boolean flag1 = this.renderMode.is("Box");
                int j = this.color.getValue();
                if (flag2) {
                    Vec3d vec3dx = mc.gameRenderer.getCamera().getCameraPos();
                    MatrixStack matrixstack = var1.getMatrixStack();
                    Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                    GlowScene glowscene = null;
                    if (this.glow.getValue()) {
                        glowscene = GlowScene.getInstance();
                        glowscene.captureBefore();
                    }

                    int k = (int)(180.0F * f4);
                    if (k > 0) {
                        float[] afloat = this.floatValues != null ? this.floatValues : Ghosted.poseOrNeutral(mc.player);
                        Ghosted.drawPose(matrixstack, immediate, vec3dx, this.vec3d2, afloat, BabyMod.scaleFor(true), j, k, true, true);
                        immediate.draw();
                        if (glowscene != null) {
                            glowscene.finishSolid(j, 0.45F, 1.8F * f4, 1.2F, 1.0F);
                        }
                    }
                }

                if (flag1) {
                    float f5 = 0.94F + 0.06F * f4;
                    float f6 = mc.player.getWidth() * 0.5F * f5;
                    float f7 = mc.player.getHeight() * f5;
                    Box box = new Box(
                        this.vec3d2.x - (double)f6,
                        this.vec3d2.y,
                        this.vec3d2.z - (double)f6,
                        this.vec3d2.x + (double)f6,
                        this.vec3d2.y + (double)f7,
                        this.vec3d2.z + (double)f6
                    );
                    int l = (int)(60.0F * f4);
                    int i1 = (int)(210.0F * f4);
                    if (l > 0 || i1 > 0) {
                        BoxPipeline.draw(var1, this.bufferAllocator, box, j, true, true, this.glow.getValue(), 0.45F, 1.8F * f4, l, i1);
                    }
                }
            }
        }
    }

    private boolean priv_udo(Packet<?> var1) {
        if (!this.priv_xdo()) {
            long i = System.currentTimeMillis();
            if (var1 instanceof PlayerInteractEntityC2SPacket) {
                this.priv_ydo();
                this.longValue6 = i + 60L;
                return false;
            }

            long j = this.longValue6;
            if (i != j && i <= j) {
                return false;
            }
        }

        if (!(var1 instanceof TeleportConfirmC2SPacket) && !this.priv_mdo(var1) && !this.priv_odo()) {
            int k = this.intValue;
            if (k < 12) {
                boolean flagx;
                if (this.queue.isEmpty() && !this.priv_vdo()) {
                    flagx = false;
                } else {
                    flagx = true;
                }

                return flagx;
            }
        }

        this.priv_ndo();
        return false;
    }

    @Override
    public void onDisable() {
        this.priv_ndo();
        this.floatValue = 0.0F;
        this.vec3d2 = null;
        super.onDisable();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.queue.clear();
        this.intValue = 0;
        this.longValue5 = this.priv_aado();
        this.floatValue = 0.0F;
        this.longValue7 = 0L;
        if (mc.player != null) {
            this.vec3d = mc.player.getEntityPos();
            this.vec3d2 = this.vec3d;
        }
    }
}
