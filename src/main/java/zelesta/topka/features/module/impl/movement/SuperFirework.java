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
    private final NumberSetting angleSetting = this.createAngleSetting("XZ 0-5");
    private final NumberSetting angleSetting2 = this.createAngleSetting("XZ 5-10");
    private final NumberSetting angleSetting3 = this.createAngleSetting("XZ 10-15");
    private final NumberSetting angleSetting4 = this.createAngleSetting("XZ 15-20");
    private final NumberSetting angleSetting5 = this.createAngleSetting("XZ 20-25");
    private final NumberSetting angleSetting6 = this.createAngleSetting("XZ 25-30");
    private final NumberSetting angleSetting7 = this.createAngleSetting("XZ 30-35");
    private final NumberSetting angleSetting8 = this.createAngleSetting("XZ 35-40");
    private final NumberSetting angleSetting9 = this.createAngleSetting("XZ 40-45");
    private final NumberSetting angleSetting10 = this.createAngleSetting("Y 0-5");
    private final NumberSetting angleSetting11 = this.createAngleSetting("Y 5-10");
    private final NumberSetting angleSetting12 = this.createAngleSetting("Y 10-15");
    private final NumberSetting angleSetting13 = this.createAngleSetting("Y 15-20");
    private final NumberSetting angleSetting14 = this.createAngleSetting("Y 20-25");
    private final NumberSetting angleSetting15 = this.createAngleSetting("Y 25-30");
    private final NumberSetting angleSetting16 = this.createAngleSetting("Y 30-35");
    private final NumberSetting angleSetting17 = this.createAngleSetting("Y 35-40");
    private final NumberSetting angleSetting18 = this.createAngleSetting("Y 40-45");
    private final ButtonSetting bravoHvHPreset = new ButtonSetting(this, "BravoHvH preset", () -> {
        this.angleSetting.set(1.64F);
        this.angleSetting2.set(1.65F);
        this.angleSetting3.set(1.66F);
        this.angleSetting4.set(1.67F);
        this.angleSetting5.set(1.68F);
        this.angleSetting6.set(1.69F);
        this.angleSetting7.set(1.93F);
        this.angleSetting8.set(1.96F);
        this.angleSetting9.set(1.96F);
        this.angleSetting10.set(1.55F);
        this.angleSetting11.set(1.56F);
        this.angleSetting12.set(1.57F);
        this.angleSetting13.set(1.61F);
        this.angleSetting14.set(1.62F);
        this.angleSetting15.set(1.63F);
        this.angleSetting16.set(1.93F);
        this.angleSetting17.set(1.96F);
        this.angleSetting18.set(1.96F);
    }).setVisible(this::isAngledBoost);
    private final ButtonSetting reallyWorldPreset = new ButtonSetting(
            this,
            "ReallyWorld preset",
            () -> {
                for (NumberSetting numberSetting : new NumberSetting[]{
                    this.angleSetting,
                    this.angleSetting2,
                    this.angleSetting3,
                    this.angleSetting4,
                    this.angleSetting5,
                    this.angleSetting6,
                    this.angleSetting7,
                    this.angleSetting8,
                    this.angleSetting9,
                    this.angleSetting10,
                    this.angleSetting11,
                    this.angleSetting12,
                    this.angleSetting13,
                    this.angleSetting14,
                    this.angleSetting15,
                    this.angleSetting16,
                    this.angleSetting17,
                    this.angleSetting18
                }) {
                    numberSetting.set(1.5F);
                }
            }
        )
        .setVisible(this::isAngledBoost);
    private boolean isGliding;
    private Vec3d velocity;
    private float pitch5;
    private float yaw8;
    private boolean isTouchingWater;
    private boolean isInLava;

    public static SuperFirework get() {
        return Modules.get(SuperFirework.class);
    }

    private void resetState() {
        this.isGliding = false;
        this.velocity = null;
    }

    private Vec3d smoothVelocity(Vec3d velocity, Vec3d velocity2) {
        double d0 = (double)this.numberSetting.getValue().floatValue() / 20.0;
        if (d0 == 0.0) {
            return velocity2;
        } else {
            double d1 = Math.max(d0 * d0, velocity.lengthSquared());
            double d2 = velocity2.lengthSquared();
            return d2 > d1 ? velocity2.multiply(Math.sqrt(d1 / d2)) : velocity2;
        }
    }

    private float speedForAngle(float var1, NumberSetting angleSetting, NumberSetting... numberSettings) {
        if (var1 <= 5.0F) {
            return angleSetting.getValue();
        } else {
            int i = (int)Math.ceil((double)(var1 / 5.0F)) - 2;
            i = Math.max(0, Math.min(i, numberSettings.length - 1));
            return numberSettings[i].getValue();
        }
    }

    private NumberSetting createAngleSetting(String name) {
        return new NumberSetting(this, name, 1.6F, 1.5F, 3.0F, 0.01F).setVisible(this::isAngledBoost);
    }

    private boolean isAngledBoost() {
        return this.strongerBoost.getValue() && this.mode.is("Angled");
    }

    private static int flightDuration(ItemStack stack) {
        if (!stack.isOf(Items.FIREWORK_ROCKET)) {
            return -1;
        } else {
            FireworksComponent fireworksComponent = (FireworksComponent)stack.get(DataComponentTypes.FIREWORKS);
            return fireworksComponent != null && fireworksComponent.explosions().isEmpty() ? fireworksComponent.flightDuration() : -1;
        }
    }

    private Vec3d boostVelocity(Vec3d velocity) {
        Vec3d velocity2 = this.velocity;
        if (mc.player != null && mc.world != null && velocity2 != null) {
            if (velocity.lengthSquared() < 1.0E-6) {
                return velocity;
            } else {
                Vec3d vec = Vec3d.fromPolar(mc.player.getPitch(), mc.player.getYaw());
                Vec3d vec2 = !this.isTouchingWater && !this.isInLava
                    ? MovementSimulation.calculateGlidingVelocity(mc.player, velocity2, vec)
                    : MovementSimulation.simulateTravelInFluidVelocity(mc.player, velocity2, this.isTouchingWater, this.isInLava);
                Vec3d vec3 = vec.normalize();
                Vec3d vec4 = Vec3d.fromPolar(this.pitch5, this.yaw8).normalize();
                double d0 = 0.05;
                double d1 = Math.min(-d0, vec3.x) + Math.min(-d0, vec4.x);
                double d2 = Math.min(-d0, vec3.y) + Math.min(-d0, vec4.y);
                double d3 = Math.min(-d0, vec3.z) + Math.min(-d0, vec4.z);
                double d4 = Math.max(d0, vec3.x) + Math.max(d0, vec4.x);
                double d5 = Math.max(d0, vec3.y) + Math.max(d0, vec4.y);
                double d6 = Math.max(d0, vec3.z) + Math.max(d0, vec4.z);
                double d7 = Math.min((double)this.rescaleAmount.getValue().floatValue(), velocity.length());
                d1 = Math.max(-d7, d1 * d7);
                d4 = Math.min(d7, d4 * d7);
                d2 = Math.max(-d7, d2 * d7);
                d5 = Math.min(d7, d5 * d7);
                d3 = Math.max(-d7, d3 * d7);
                d6 = Math.min(d7, d6 * d7);
                double d8 = Math.min(0.0, d1 - velocity2.x);
                double d9 = Math.max(0.0, d4 - velocity2.x);
                double d10 = Math.min(0.0, d2 - velocity2.y);
                double d11 = Math.max(0.0, d5 - velocity2.y);
                double d12 = Math.min(0.0, d3 - velocity2.z);
                double d13 = Math.max(0.0, d6 - velocity2.z);
                double d14 = vec2.x + d8;
                double d15 = vec2.x + d9;
                double d16 = vec2.y + d10;
                double d17 = vec2.y + d11;
                double d18 = vec2.z + d12;
                double d19 = vec2.z + d13;
                double x = velocity.x;
                double y = velocity.y;
                double z = velocity.z;
                double d23 = 0.0;
                double d24 = 0.0;
                double d25 = 0.0;
                if (x > 0.0) {
                    d23 = x / d15;
                } else if (x < 0.0) {
                    d23 = x / d14;
                }

                if (y > 0.0) {
                    d24 = y / d17;
                } else if (y < 0.0) {
                    d24 = y / d16;
                }

                if (z > 0.0) {
                    d25 = z / d19;
                } else if (z < 0.0) {
                    d25 = z / d18;
                }

                double d26 = Math.max(d23, Math.max(d24, d25));
                if (d26 < 1.0E-6) {
                    return velocity;
                } else {
                    Vec3d glidingVelocity = MovementSimulation.calculateGlidingVelocity(mc.player, velocity, vec);
                    double d27 = velocity.length() / glidingVelocity.length();
                    return d26 >= d27 ? velocity : velocity.multiply(1.0 / d26);
                }
            }
        } else {
            return velocity;
        }
    }

    private float foldYaw(float yaw) {
        float f = yaw % 180.0F;
        if (f > 90.0F) {
            f -= 180.0F;
        } else if (f < -90.0F) {
            f += 180.0F;
        }

        return f;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            this.velocity = mc.player.getVelocity();
            this.pitch5 = mc.player.getPitch();
            this.yaw8 = mc.player.getYaw();
            this.isTouchingWater = mc.player.isTouchingWater();
            this.isInLava = mc.player.isInLava();
            boolean isGliding = mc.player.isGliding();
            if (this.strongerBoost.getValue() && !this.mode.is("Grim") && isGliding && !this.isGliding && this.velocity.lengthSquared() > 0.25) {
                Vec3d velocity;
                if (this.mode.is("Angled")) {
                    float f = this.foldYaw(mc.player.getPitch());
                    float f1 = Math.abs(f);
                    if (f1 > 45.0F) {
                        f1 = 90.0F - f1;
                    }

                    float f2 = this.foldYaw(mc.player.getYaw());
                    float f3 = Math.abs(f2);
                    if (f3 > 45.0F) {
                        f3 = 90.0F - f3;
                    }

                    float f4 = this.speedForAngle(
                        f3,
                        this.angleSetting,
                        this.angleSetting2,
                        this.angleSetting3,
                        this.angleSetting4,
                        this.angleSetting5,
                        this.angleSetting6,
                        this.angleSetting7,
                        this.angleSetting8,
                        this.angleSetting9
                    );
                    float f5 = this.speedForAngle(
                        f1,
                        this.angleSetting10,
                        this.angleSetting11,
                        this.angleSetting12,
                        this.angleSetting13,
                        this.angleSetting14,
                        this.angleSetting15,
                        this.angleSetting16,
                        this.angleSetting17,
                        this.angleSetting18
                    );
                    velocity = this.velocity.multiply((double)f4, (double)f5, (double)f4);
                } else {
                    velocity = this.velocity.multiply((double)this.boost.getValue().floatValue());
                }

                mc.player.setVelocity(this.smoothVelocity(this.velocity, velocity));
            }

            this.isGliding = isGliding;
        }
    }

    public Vec3d limitFireworkBoost(Vec3d velocity) {
        if (this.strongerBoost.getValue() && this.mode.is("Grim")) {
            Vec3d velocity2 = velocity.multiply((double)this.boost.getValue().floatValue());
            if (this.autoRescale.getValue()) {
                velocity2 = this.boostVelocity(velocity2);
            }

            return this.smoothVelocity(velocity, velocity2);
        } else {
            return velocity;
        }
    }

    public void selectLongerRocket() {
        if (this.isEnabled() && this.preferLongRockets.getValue() && mc.player != null && mc.player.isGliding()) {
            PlayerInventory inventory = mc.player.getInventory();
            int selectedSlot = inventory.getSelectedSlot();
            int j = flightDuration(inventory.getStack(selectedSlot));
            if (j >= 0) {
                int selectedSlot2 = selectedSlot;

                for (int selectedSlot3 = 0; selectedSlot3 < PlayerInventory.getHotbarSize(); selectedSlot3++) {
                    int i1 = flightDuration(inventory.getStack(selectedSlot3));
                    if (i1 > j) {
                        j = i1;
                        selectedSlot2 = selectedSlot3;
                    }
                }

                if (selectedSlot2 != selectedSlot) {
                    inventory.setSelectedSlot(selectedSlot2);
                }
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
    }

    @Override
    public void onDisable() {
        this.resetState();
        super.onDisable();
    }
}
