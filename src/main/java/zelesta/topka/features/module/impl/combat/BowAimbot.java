package zelesta.topka.features.module.impl.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.Item;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.math.GcdUtil;

@ModuleInfo(
    name = "Bow Aimbot",
    desc = "Aims bows & tridents",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class BowAimbot extends Module {
    public BooleanSetting onlyWhenUsing = new BooleanSetting(this, "Only while charging", true);
    public BooleanSetting playersSet = new BooleanSetting(this, "Attack players", true);
    public BooleanSetting mobsSet = new BooleanSetting(this, "Attack mobs", false);
    public BooleanSetting friendsSet = new BooleanSetting(this, "Attack friends", false);
    public NumberSetting range = new NumberSetting(this, "Range", 30.0F, 5.0F, 80.0F, 1.0F);
    public NumberSetting smoothH = new NumberSetting(this, "Horizontal smoothness", 0.15F, 0.01F, 1.0F, 0.01F);
    public NumberSetting smoothV = new NumberSetting(this, "Vertical smoothness", 0.15F, 0.01F, 1.0F, 0.01F);
    public NumberSetting predictMult = new NumberSetting(this, "Prediction strength", 1.0F, 0.0F, 2.0F, 0.05F);
    public BooleanSetting wallCheck = new BooleanSetting(this, "Wall check", true);
    private final Map<UUID, Vec3d[]> map = new HashMap<>();
    private LivingEntity livingEntity;

    private boolean priv_kdu(LivingEntity var1) {
        if (var1 instanceof ClientPlayerEntity) {
            return false;
        } else if (!var1.isAlive() || var1.isInvulnerable()) {
            return false;
        } else if (var1 instanceof ArmorStandEntity) {
            return false;
        } else if (var1.squaredDistanceTo(mc.player) > (double)(this.range.getValue() * this.range.getValue())) {
            return false;
        } else if (this.wallCheck.getValue() && !mc.player.canSee(var1)) {
            return false;
        } else {
            if (var1 instanceof PlayerEntity playerentity) {
                if (!this.playersSet.getValue()) {
                    return false;
                }

                if (playerentity.isCreative() || playerentity.isSpectator()) {
                    return false;
                }

                if (!this.friendsSet.getValue() && Client.get().friendManager().isFriend(playerentity.getName().getString())) {
                    return false;
                }
            } else {
                if (!(var1 instanceof Monster) && !(var1 instanceof SlimeEntity) && !(var1 instanceof AnimalEntity)) {
                    return false;
                }

                if (!this.mobsSet.getValue()) {
                    return false;
                }
            }

            return true;
        }
    }

    private boolean priv_jdu() {
        if (mc.player == null) {
            return false;
        } else {
            Item item = mc.player.getMainHandStack().getItem();
            if (item instanceof SnowballItem || item instanceof EggItem) {
                return true;
            } else if (!mc.player.isUsingItem()) {
                return false;
            } else {
                Item item1 = mc.player.getActiveItem().getItem();
                return item1 instanceof BowItem || item1 instanceof CrossbowItem || item1 instanceof TridentItem;
            }
        }
    }

    private float priv_cdu() {
        if (mc.player == null) {
            return 0.0F;
        } else {
            Item item = mc.player.isUsingItem() ? mc.player.getActiveItem().getItem() : mc.player.getMainHandStack().getItem();
            int i = mc.player.getItemUseTime();
            if (item instanceof BowItem) {
                float f = (float)i / 20.0F;
                f = (f * f + f * 2.0F) / 3.0F;
                f = Math.min(f, 1.0F);
                return Math.max(f, 0.2F) * 3.0F;
            } else if (item instanceof CrossbowItem) {
                return 3.15F;
            } else if (item instanceof TridentItem) {
                return 2.5F;
            } else {
                return !(item instanceof SnowballItem) && !(item instanceof EggItem) ? 0.0F : 1.5F;
            }
        }
    }

    private void priv_hdu() {
        LivingEntity livingentity = null;
        double d0 = Double.MAX_VALUE;
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = mc.player.getRotationVec(1.0F).normalize();

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingentity1 = (LivingEntity)entity;
                if (this.priv_kdu(livingentity1)) {
                    Vec3d vec3d2 = livingentity1.getEntityPos().add(0.0, (double)livingentity1.getHeight() * 0.2, 0.0);
                    double d1 = Math.acos(MathHelper.clamp(vec3d1.dotProduct(vec3d2.subtract(vec3d).normalize()), -1.0, 1.0));
                    if (d1 < d0) {
                        d0 = d1;
                        livingentity = livingentity1;
                    }
                }
            }
        }

        this.livingEntity = livingentity;
    }

    private int priv_bbdt(double var1, double var3, float var5, double var6, double var8) {
        double d0 = Math.cos(var6);
        double d1 = Math.sin(var6);
        double d2 = var1 * d0 * (double)var5;
        double d3 = d1 * (double)var5;
        double d4 = var3 * d0 * (double)var5;
        double d5 = 0.0;
        double d6 = 0.0;

        for (int i = 1; i <= 120; i++) {
            d5 += d2;
            d6 += d4;
            d3 -= 0.05;
            d2 *= 0.99;
            d3 *= 0.99;
            d4 *= 0.99;
            if (Math.sqrt(d5 * d5 + d6 * d6) >= var8) {
                return i;
            }
        }

        return 40;
    }

    private Vec3d priv_tdu(LivingEntity var1) {
        Vec3d[] avec3d = this.map.get(var1.getUuid());
        return avec3d == null ? var1.getVelocity() : avec3d[0].subtract(avec3d[2]).multiply(0.5);
    }

    private double priv_aadt(double var1, double var3, double var5, float var7, double var8, double var10) {
        double d0 = Math.cos(var8);
        double d1 = Math.sin(var8);
        double d2 = var3 * d0 * (double)var7;
        double d3 = d1 * (double)var7;
        double d4 = var5 * d0 * (double)var7;
        double d5 = 0.0;
        double d6 = var1;
        double d7 = 0.0;
        double d8 = 0.0;

        for (int i = 0; i < 120; i++) {
            double d9 = d5 + d2;
            double d10 = d6 + d3;
            double d11 = d7 + d4;
            d3 -= 0.05;
            d2 *= 0.99;
            d3 *= 0.99;
            d4 *= 0.99;
            double d12 = Math.sqrt(d9 * d9 + d11 * d11);
            if (d12 >= var10) {
                double d13 = d8 < d12 ? (var10 - d8) / (d12 - d8) : 1.0;
                return d6 + (d10 - d6) * d13;
            }

            d5 = d9;
            d6 = d10;
            d7 = d11;
            d8 = d12;
            if (d3 < -3.0 && d12 < d12 + 0.01) {
                break;
            }
        }

        return Double.MIN_VALUE;
    }

    private Vec3d priv_adu(Vec3d var1, Vec3d var2, float var3) {
        BowAimbot.Inner_qc bowaimbot$inner_qc = this.priv_ydt(var1, var2, var3);
        if (bowaimbot$inner_qc == null) {
            return var2;
        } else {
            int i = bowaimbot$inner_qc.ticks;
            double d0 = i > 0 ? (1.0 - Math.pow(0.99, (double)i)) / 0.01 : 0.0;
            Vec3d vec3d = mc.player.getVelocity();
            double d1 = vec3d.x * d0;
            double d2 = mc.player.isOnGround() ? 0.0 : vec3d.y * d0;
            double d3 = vec3d.z * d0;
            return var2.subtract(d1, d2, d3);
        }
    }

    private float priv_bdu(Vec3d var1, Vec3d var2) {
        return (float)Math.toDegrees(Math.atan2(-(var2.x - var1.x), var2.z - var1.z));
    }

    private Vec3d priv_ndt(Vec3d var1, Vec3d var2, Vec3d var3, float var4) {
        Vec3d vec3d = var2;
        float f = this.predictMult.getValue();

        for (int i = 0; i < 10; i++) {
            BowAimbot.Inner_qc bowaimbot$inner_qc = this.priv_ydt(var1, vec3d, var4);
            if (bowaimbot$inner_qc == null) {
                break;
            }

            Vec3d vec3d1 = var2.add(var3.multiply((double)((float)bowaimbot$inner_qc.ticks * f)));
            if (vec3d1.squaredDistanceTo(vec3d) < 0.001) {
                break;
            }

            vec3d = vec3d1;
        }

        return vec3d;
    }

    private BowAimbot.Inner_qc priv_ydt(Vec3d var1, Vec3d var2, float var3) {
        double d0 = var2.x - var1.x;
        double d1 = var2.y - var1.y;
        double d2 = var2.z - var1.z;
        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        double d4 = d3 > 0.001 ? d0 / d3 : 0.0;
        double d5 = d3 > 0.001 ? d2 / d3 : 1.0;
        if (d3 < 0.3) {
            float f1 = d1 > 0.0 ? -89.0F : 89.0F;
            return new BowAimbot.Inner_qc(f1, 5);
        } else {
            double d6 = -1.5607963267948965;
            double d7 = 1.5607963267948965;
            if (this.priv_aadt(var1.y, d4, d5, var3, Math.toRadians(75.0), d3) == Double.MIN_VALUE) {
                return null;
            } else {
                for (int i = 0; i < 40; i++) {
                    double d8 = (d6 + d7) * 0.5;
                    double d10 = this.priv_aadt(var1.y, d4, d5, var3, d8, d3);
                    if (d10 == Double.MIN_VALUE) {
                        d6 = d8;
                    } else if (d10 < var2.y) {
                        d6 = d8;
                    } else {
                        d7 = d8;
                    }
                }

                double d11 = (d6 + d7) * 0.5;
                double d9 = this.priv_aadt(var1.y, d4, d5, var3, d11, d3);
                if (d9 != Double.MIN_VALUE && !(Math.abs(d9 - var2.y) > 2.0)) {
                    float f = MathHelper.clamp((float)(-Math.toDegrees(d11)), -90.0F, 90.0F);
                    int j = this.priv_bbdt(d4, d5, var3, d11, d3);
                    return new BowAimbot.Inner_qc(f, j);
                } else {
                    return null;
                }
            }
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (mc.player.age % 200 == 0) {
                this.map.keySet().removeIf(var0 -> mc.world.getEntity(var0) == null);
            }

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity && !(entity instanceof ClientPlayerEntity)) {
                    UUID uuid = entity.getUuid();
                    Vec3d vec3d = entity.getEntityPos();
                    Vec3d[] avec3d = this.map.computeIfAbsent(uuid, var1x -> new Vec3d[]{vec3d, vec3d, vec3d});
                    avec3d[2] = avec3d[1];
                    avec3d[1] = avec3d[0];
                    avec3d[0] = vec3d;
                }
            }

            if (this.onlyWhenUsing.getValue() && !this.priv_jdu()) {
                this.livingEntity = null;
            } else if (this.livingEntity == null || !this.priv_kdu(this.livingEntity)) {
                this.priv_hdu();
            }
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (mc.player != null && mc.world != null && this.livingEntity != null && (!this.onlyWhenUsing.getValue() || this.priv_jdu())) {
            if (!this.priv_kdu(this.livingEntity)) {
                this.livingEntity = null;
            } else {
                float f = this.priv_cdu();
                if (!(f <= 0.0F)) {
                    Vec3d vec3d = mc.player.getEyePos();
                    Vec3d vec3d1 = this.livingEntity.getEntityPos();
                    Vec3d vec3d2 = vec3d1.add(0.0, (double)this.livingEntity.getHeight() * 0.2, 0.0);
                    Vec3d vec3d3 = this.priv_tdu(this.livingEntity);
                    Vec3d vec3d4 = this.priv_ndt(vec3d, vec3d2, vec3d3, f);
                    vec3d4 = this.priv_adu(vec3d, vec3d4, f);
                    float f1 = this.priv_bdu(vec3d, vec3d4);
                    BowAimbot.Inner_qc bowaimbot$inner_qc = this.priv_ydt(vec3d, vec3d4, f);
                    if (bowaimbot$inner_qc != null) {
                        float f2 = mc.player.getYaw();
                        float f3 = mc.player.getPitch();
                        float f4 = MathHelper.wrapDegrees(f1 - f2);
                        float f5 = bowaimbot$inner_qc.pitch - f3;
                        Rotation rotation = new Rotation(
                            GcdUtil.applyGCD(f2 + f4 * this.smoothH.getValue(), f2), GcdUtil.applyGCD(f3 + f5 * this.smoothV.getValue(), f3)
                        );
                        RotationComponent.update(rotation, 500.0F, 500.0F, 0, 20);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        this.livingEntity = null;
        this.map.clear();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_qc {
        public final float pitch;
        public final int ticks;

        public Inner_qc(float var1, int var2) {
            this.pitch = var1;
            this.ticks = var2;
        }
    }
}
