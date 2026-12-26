package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.component.type.FireworksComponent;
import net.minecraft.component.DataComponentTypes;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ButtonSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.player.MovementSimulation;

@ModuleInfo(
    name = "Super Firework",
    category = Category.MOVEMENT,
    desc = "Stronger firework boost"
)
@Environment(EnvType.CLIENT)
public class SuperFirework extends Module {
    private final BooleanSetting strongerBoost = new BooleanSetting(this, "Stronger boost", true);
    private final BooleanSetting preferLongRockets = new BooleanSetting(this, "Prefer long rockets", false);
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Simple", "Angled", "Grim").setVisible(this.strongerBoost::getValue);
    private final NumberSetting boost = new NumberSetting(this, "Boost", 2.0F, 1.1F, 5.0F, 0.1F)
        .setVisible(() -> this.strongerBoost.getValue() && (this.mode.is("Simple") || this.mode.is("Grim")));
    private final NumberSetting numberSetting = new NumberSetting(this, "Boost cap (b/s)", 0.0F, 0.0F, 100.0F, 1.0F).setVisible(this.strongerBoost::getValue);
    private final BooleanSetting autoRescale = new BooleanSetting(this, "Auto rescale", true)
        .setVisible(() -> this.strongerBoost.getValue() && this.mode.is("Grim"));
    private final NumberSetting rescaleAmount = new NumberSetting(this, "Rescale amount", 2.0F, 0.5F, 5.0F, 0.05F)
        .setVisible(() -> this.mode.is("Grim") && this.autoRescale.getValue());
    private final NumberSetting numberSetting2 = this.priv_bfw("XZ 0-5");
    private final NumberSetting numberSetting3 = this.priv_bfw("XZ 5-10");
    private final NumberSetting numberSetting4 = this.priv_bfw("XZ 10-15");
    private final NumberSetting numberSetting5 = this.priv_bfw("XZ 15-20");
    private final NumberSetting numberSetting6 = this.priv_bfw("XZ 20-25");
    private final NumberSetting numberSetting7 = this.priv_bfw("XZ 25-30");
    private final NumberSetting numberSetting8 = this.priv_bfw("XZ 30-35");
    private final NumberSetting numberSetting9 = this.priv_bfw("XZ 35-40");
    private final NumberSetting numberSetting10 = this.priv_bfw("XZ 40-45");
    private final NumberSetting numberSetting11 = this.priv_bfw("Y 0-5");
    private final NumberSetting numberSetting12 = this.priv_bfw("Y 5-10");
    private final NumberSetting numberSetting13 = this.priv_bfw("Y 10-15");
    private final NumberSetting numberSetting14 = this.priv_bfw("Y 15-20");
    private final NumberSetting numberSetting15 = this.priv_bfw("Y 20-25");
    private final NumberSetting numberSetting16 = this.priv_bfw("Y 25-30");
    private final NumberSetting numberSetting17 = this.priv_bfw("Y 30-35");
    private final NumberSetting numberSetting18 = this.priv_bfw("Y 35-40");
    private final NumberSetting numberSetting19 = this.priv_bfw("Y 40-45");
    private final ButtonSetting bravoHvHPreset = new ButtonSetting(this, "BravoHvH preset", () -> {
        this.numberSetting2.set(1.64F);
        this.numberSetting3.set(1.65F);
        this.numberSetting4.set(1.66F);
        this.numberSetting5.set(1.67F);
        this.numberSetting6.set(1.68F);
        this.numberSetting7.set(1.69F);
        this.numberSetting8.set(1.93F);
        this.numberSetting9.set(1.96F);
        this.numberSetting10.set(1.96F);
        this.numberSetting11.set(1.55F);
        this.numberSetting12.set(1.56F);
        this.numberSetting13.set(1.57F);
        this.numberSetting14.set(1.61F);
        this.numberSetting15.set(1.62F);
        this.numberSetting16.set(1.63F);
        this.numberSetting17.set(1.93F);
        this.numberSetting18.set(1.96F);
        this.numberSetting19.set(1.96F);
    }).setVisible(this::priv_tfw);
    private final ButtonSetting reallyWorldPreset = new ButtonSetting(
            this,
            "ReallyWorld preset",
            () -> {
                for (NumberSetting numbersetting : new NumberSetting[]{
                    this.numberSetting2,
                    this.numberSetting3,
                    this.numberSetting4,
                    this.numberSetting5,
                    this.numberSetting6,
                    this.numberSetting7,
                    this.numberSetting8,
                    this.numberSetting9,
                    this.numberSetting10,
                    this.numberSetting11,
                    this.numberSetting12,
                    this.numberSetting13,
                    this.numberSetting14,
                    this.numberSetting15,
                    this.numberSetting16,
                    this.numberSetting17,
                    this.numberSetting18,
                    this.numberSetting19
                }) {
                    numbersetting.set(1.5F);
                }
            }
        )
        .setVisible(this::priv_tfw);
    private boolean flag;
    private Vec3d vec3d;
    private float floatValue;
    private float floatValue2;
    private boolean flag2;
    private boolean flag3;

    public static SuperFirework get() {
        return Modules.get(SuperFirework.class);
    }

    private void priv_jfw() {
        this.flag = false;
        this.vec3d = null;
    }

    private Vec3d priv_hfw(Vec3d var1, Vec3d var2) {
        double d0 = (double)this.numberSetting.getValue().floatValue() / 20.0;
        if (d0 == 0.0) {
            return var2;
        } else {
            double d1 = Math.max(d0 * d0, var1.lengthSquared());
            double d2 = var2.lengthSquared();
            return d2 > d1 ? var2.multiply(Math.sqrt(d1 / d2)) : var2;
        }
    }

    private float priv_dfw(float var1, NumberSetting var2, NumberSetting... var3) {
        if (var1 <= 5.0F) {
            return var2.getValue();
        } else {
            int i = (int)Math.ceil((double)(var1 / 5.0F)) - 2;
            i = Math.max(0, Math.min(i, var3.length - 1));
            return var3[i].getValue();
        }
    }

    private NumberSetting priv_bfw(String var1) {
        return new NumberSetting(this, var1, 1.6F, 1.5F, 3.0F, 0.01F).setVisible(this::priv_tfw);
    }

    private boolean priv_tfw() {
        return this.strongerBoost.getValue() && this.mode.is("Angled");
    }

    private static int priv_cfw(ItemStack var0) {
        if (!var0.isOf(Items.FIREWORK_ROCKET)) {
            return -1;
        } else {
            FireworksComponent fireworkscomponent = (FireworksComponent)var0.get(DataComponentTypes.FIREWORKS);
            return fireworkscomponent != null && fireworkscomponent.explosions().isEmpty() ? fireworkscomponent.flightDuration() : -1;
        }
    }

    private Vec3d priv_kfw(Vec3d var1) {
        Vec3d vec3dx = this.vec3d;
        if (mc.player != null && mc.world != null && vec3dx != null) {
            if (var1.lengthSquared() < 1.0E-6) {
                return var1;
            } else {
                Vec3d vec3d1 = Vec3d.fromPolar(mc.player.getPitch(), mc.player.getYaw());
                Vec3d vec3d2 = !this.flag2 && !this.flag3
                    ? MovementSimulation.calculateGlidingVelocity(mc.player, vec3dx, vec3d1)
                    : MovementSimulation.simulateTravelInFluidVelocity(mc.player, vec3dx, this.flag2, this.flag3);
                Vec3d vec3d3 = vec3d1.normalize();
                Vec3d vec3d4 = Vec3d.fromPolar(this.floatValue, this.floatValue2).normalize();
                double d0 = 0.05;
                double d1 = Math.min(-d0, vec3d3.x) + Math.min(-d0, vec3d4.x);
                double d2 = Math.min(-d0, vec3d3.y) + Math.min(-d0, vec3d4.y);
                double d3 = Math.min(-d0, vec3d3.z) + Math.min(-d0, vec3d4.z);
                double d4 = Math.max(d0, vec3d3.x) + Math.max(d0, vec3d4.x);
                double d5 = Math.max(d0, vec3d3.y) + Math.max(d0, vec3d4.y);
                double d6 = Math.max(d0, vec3d3.z) + Math.max(d0, vec3d4.z);
                double d7 = Math.min((double)this.rescaleAmount.getValue().floatValue(), var1.length());
                d1 = Math.max(-d7, d1 * d7);
                d4 = Math.min(d7, d4 * d7);
                d2 = Math.max(-d7, d2 * d7);
                d5 = Math.min(d7, d5 * d7);
                d3 = Math.max(-d7, d3 * d7);
                d6 = Math.min(d7, d6 * d7);
                double d8 = Math.min(0.0, d1 - vec3dx.x);
                double d9 = Math.max(0.0, d4 - vec3dx.x);
                double d10 = Math.min(0.0, d2 - vec3dx.y);
                double d11 = Math.max(0.0, d5 - vec3dx.y);
                double d12 = Math.min(0.0, d3 - vec3dx.z);
                double d13 = Math.max(0.0, d6 - vec3dx.z);
                double d14 = vec3d2.x + d8;
                double d15 = vec3d2.x + d9;
                double d16 = vec3d2.y + d10;
                double d17 = vec3d2.y + d11;
                double d18 = vec3d2.z + d12;
                double d19 = vec3d2.z + d13;
                double d20 = var1.x;
                double d21 = var1.y;
                double d22 = var1.z;
                double d23 = 0.0;
                double d24 = 0.0;
                double d25 = 0.0;
                if (d20 > 0.0) {
                    d23 = d20 / d15;
                } else if (d20 < 0.0) {
                    d23 = d20 / d14;
                }

                if (d21 > 0.0) {
                    d24 = d21 / d17;
                } else if (d21 < 0.0) {
                    d24 = d21 / d16;
                }

                if (d22 > 0.0) {
                    d25 = d22 / d19;
                } else if (d22 < 0.0) {
                    d25 = d22 / d18;
                }

                double d26 = Math.max(d23, Math.max(d24, d25));
                if (d26 < 1.0E-6) {
                    return var1;
                } else {
                    Vec3d vec3d5 = MovementSimulation.calculateGlidingVelocity(mc.player, var1, vec3d1);
                    double d27 = var1.length() / vec3d5.length();
                    return d26 >= d27 ? var1 : var1.multiply(1.0 / d26);
                }
            }
        } else {
            return var1;
        }
    }

    private float priv_qfw(float var1) {
        float f = var1 % 180.0F;
        if (f > 90.0F) {
            f -= 180.0F;
        } else if (f < -90.0F) {
            f += 180.0F;
        }

        return f;
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            this.vec3d = mc.player.getVelocity();
            this.floatValue = mc.player.getPitch();
            this.floatValue2 = mc.player.getYaw();
            this.flag2 = mc.player.isTouchingWater();
            this.flag3 = mc.player.isInLava();
            boolean flagx = mc.player.isGliding();
            if (this.strongerBoost.getValue() && !this.mode.is("Grim") && flagx && !this.flag && this.vec3d.lengthSquared() > 0.25) {
                Vec3d vec3dx;
                if (this.mode.is("Angled")) {
                    float f = this.priv_qfw(mc.player.getPitch());
                    float f1 = Math.abs(f);
                    if (f1 > 45.0F) {
                        f1 = 90.0F - f1;
                    }

                    float f2 = this.priv_qfw(mc.player.getYaw());
                    float f3 = Math.abs(f2);
                    if (f3 > 45.0F) {
                        f3 = 90.0F - f3;
                    }

                    float f4 = this.priv_dfw(
                        f3,
                        this.numberSetting2,
                        this.numberSetting3,
                        this.numberSetting4,
                        this.numberSetting5,
                        this.numberSetting6,
                        this.numberSetting7,
                        this.numberSetting8,
                        this.numberSetting9,
                        this.numberSetting10
                    );
                    float f5 = this.priv_dfw(
                        f1,
                        this.numberSetting11,
                        this.numberSetting12,
                        this.numberSetting13,
                        this.numberSetting14,
                        this.numberSetting15,
                        this.numberSetting16,
                        this.numberSetting17,
                        this.numberSetting18,
                        this.numberSetting19
                    );
                    vec3dx = this.vec3d.multiply((double)f4, (double)f5, (double)f4);
                } else {
                    vec3dx = this.vec3d.multiply((double)this.boost.getValue().floatValue());
                }

                mc.player.setVelocity(this.priv_hfw(this.vec3d, vec3dx));
            }

            this.flag = flagx;
        }
    }

    public Vec3d limitFireworkBoost(Vec3d var1) {
        if (this.strongerBoost.getValue() && this.mode.is("Grim")) {
            Vec3d vec3dx = var1.multiply((double)this.boost.getValue().floatValue());
            if (this.autoRescale.getValue()) {
                vec3dx = this.priv_kfw(vec3dx);
            }

            return this.priv_hfw(var1, vec3dx);
        } else {
            return var1;
        }
    }

    public void selectLongerRocket() {
        if (this.isEnabled() && this.preferLongRockets.getValue() && mc.player != null && mc.player.isGliding()) {
            PlayerInventory playerinventory = mc.player.getInventory();
            int i = playerinventory.getSelectedSlot();
            int j = priv_cfw(playerinventory.getStack(i));
            if (j >= 0) {
                int k = i;

                for (int l = 0; l < PlayerInventory.getHotbarSize(); l++) {
                    int i1 = priv_cfw(playerinventory.getStack(l));
                    if (i1 > j) {
                        j = i1;
                        k = l;
                    }
                }

                if (k != i) {
                    playerinventory.setSelectedSlot(k);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_jfw();
    }

    @Override
    public void onDisable() {
        this.priv_jfw();
        super.onDisable();
    }
}
