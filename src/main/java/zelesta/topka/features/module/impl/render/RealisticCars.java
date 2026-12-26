package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.media.MediaTracker;
import zelesta.hud.module.impl.hud.CarDashModule;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.cars.CarController;
import zelesta.topka.features.module.impl.render.cars.CarRenderer;
import zelesta.topka.features.module.impl.render.cars.CarStunts;
import zelesta.topka.features.module.impl.render.cars.NamesHelper;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Realistic Cars",
    desc = "Drivable cars & bikes",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public final class RealisticCars extends Module {
    private static boolean flag134;
    private final BindSetting summonKey = new BindSetting(this, "Summon key", 82, false);
    private final BindSetting boardOrLeaveKey = new BindSetting(this, "Board or leave key", 86, false);
    private final BindSetting actionKey = new BindSetting(this, "Action key", 71, false);
    private final BindSetting hornKey = new BindSetting(this, "Horn key", 72, false);
    private final BindSetting shiftUpKey = new BindSetting(this, "Shift up key", 61, false);
    private final BindSetting shiftDownKey = new BindSetting(this, "Shift down key", 45, false);
    private final ModeSetting ride = new ModeSetting(this, "Ride", NamesHelper.names().toArray(new String[0]));
    private final NumberSetting carScale = new NumberSetting(this, "Car scale", 1.05F, 0.85F, 1.25F, 0.01F);
    private final BooleanSetting customPaint = new BooleanSetting(this, "Custom paint", false);
    private final ColorSetting paint = new ColorSetting(this, "Paint", -4802880).setVisible(this.customPaint::getValue);
    private final ColorSetting cabinLight = new ColorSetting(this, "Cabin light", -5465116);
    private final BooleanSetting lights = new BooleanSetting(this, "Lights", true);
    private final BooleanSetting exhaustAndEffects = new BooleanSetting(this, "Exhaust and effects", true);
    private final ModeSetting renderQuality = new ModeSetting(this, "Render quality", "Quality", "Performance");
    private final BooleanSetting progressiveThrottle = new BooleanSetting(this, "Progressive throttle", true);
    private final NumberSetting takeOffTime = new NumberSetting(this, "Take-off time", 2.0F, 0.6F, 4.0F, 0.1F).setVisible(this.progressiveThrottle::getValue);
    private final ModeSetting gearbox = new ModeSetting(this, "Gearbox", "Auto", "Manual");
    private final BooleanSetting firstPersonOnEntry = new BooleanSetting(this, "First person on entry", true);
    private final NumberSetting cameraDistance = new NumberSetting(this, "Camera distance", 6.0F, 4.0F, 8.0F, 0.25F);
    private final BooleanSetting boardingPrompt = new BooleanSetting(this, "Boarding prompt", true);
    private final BooleanSetting rideSounds = new BooleanSetting(this, "Ride sounds", true);
    private final NumberSetting rideVolume = new NumberSetting(this, "Ride volume", 0.4F, 0.0F, 1.0F, 0.05F).setVisible(this.rideSounds::getValue);
    private final BooleanSetting mediaTrack = new BooleanSetting(this, "Media Track", false);

    public static RealisticCars.Dash dash(float partialTick) {
        RealisticCars realisticCars = get();
        if (realisticCars != null && realisticCars.isEnabled() && CarController.mounted()) {
            String track = null;
            if (realisticCars.mediaTrack.getValue()) {
                MediaTracker.Track track2 = MediaTracker.selection(MediaTracker.Mode_u.ANY);
                if (track2.present()) {
                    track = track2.message();
                }
            }

            int dashboardGear = CarController.dashboardGear();
            String gear = dashboardGear < 0 ? "R" : (dashboardGear == 0 ? "N" : Integer.toString(dashboardGear));
            return new RealisticCars.Dash(CarController.speedKmh(partialTick), Math.clamp(CarController.rpm(partialTick), 0.0F, 1.0F), gear, track);
        } else {
            return null;
        }
    }

    public boolean lights() {
        return this.lights.getValue();
    }

    public float carScale() {
        return this.carScale.getValue();
    }

    public void nextStyle() {
        int i = (this.ride.values.indexOf(this.ride.getValue()) + 1) % this.ride.values.size();
        this.ride.set(this.ride.values.get(i));
    }

    public boolean autoCamera() {
        return this.firstPersonOnEntry.getValue();
    }

    public boolean particles() {
        return this.exhaustAndEffects.getValue();
    }

    public RealisticCars() {
        if (!flag134) {
            flag134 = true;
            WorldRenderEvents.BEFORE_TRANSLUCENT.register(CarRenderer::render);
        }
    }

    public static RealisticCars get() {
        return Modules.get(RealisticCars.class);
    }

    public String style() {
        return this.ride.getValue();
    }

    public boolean smoothThrottle() {
        return this.progressiveThrottle.getValue();
    }

    public float acceleration() {
        return this.takeOffTime.getValue();
    }

    public boolean manualGearbox() {
        return this.gearbox.getValue().equals("Manual");
    }

    public void manualGearbox(boolean var1) {
        this.gearbox.set(var1 ? "Manual" : "Auto");
    }

    public float cameraDistance() {
        return this.cameraDistance.getValue();
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        CarController.tick(MinecraftClient.getInstance());
    }

    public boolean hud() {
        return this.boardingPrompt.getValue();
    }

    public boolean sounds() {
        return this.rideSounds.getValue();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        CarController.clear();
        CarDashModule.sync(true);
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (CarController.controlsAvailable(client)) {
            int i = keyEvent.getKey();
            if (i != -1) {
                if (i != this.boardOrLeaveKey.getValue() || i == this.summonKey.getValue() && !CarController.mounted() && !CarController.canEnter()) {
                    if (i == this.summonKey.getValue()) {
                        CarController.keyAction();
                    } else if (i == this.actionKey.getValue()) {
                        CarController.action();
                    } else if (i == this.hornKey.getValue()) {
                        CarController.horn();
                    } else if (i == this.shiftUpKey.getValue()) {
                        CarController.shift(1);
                    } else if (i == this.shiftDownKey.getValue()) {
                        CarController.shift(-1);
                    }
                } else {
                    CarController.boardAction();
                }
            }
        }
    }

    public int cabinLightArgb() {
        return this.cabinLight.getValue() | 0xFF000000;
    }

    public boolean performance() {
        return this.renderQuality.getValue().equals("Performance");
    }

    public int paintArgb(NamesHelper.Spec spec) {
        return this.customPaint.getValue() ? this.paint.getValue() | 0xFF000000 : spec.paints().getFirst().color();
    }

    public int boardKey() {
        return this.boardOrLeaveKey.getValue();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        CarController.clear();
        CarStunts.stop();
        CarDashModule.sync(false);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        CarDashModule.sync(true);
    }

    public float volume() {
        return this.rideVolume.getValue();
    }

    @Environment(EnvType.CLIENT)
    public static record Dash(float kmh, float rpm, String gear, String track) {
    }
}
