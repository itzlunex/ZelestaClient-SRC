package zelesta.topka.features.module.impl.render.cars;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.util.InputUtil;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Vector3f;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.features.module.impl.render.RealisticCars;
import zelesta.topka.other.utils.other.Keyboard;

@Environment(EnvType.CLIENT)
public final class CarController {
    private static final CarRiders CAR_RIDERS = new CarRiders();
    private static final BikeStunts BIKE_STUNTS = new BikeStunts();
    private static final CarDrive CAR_DRIVE = new CarDrive();
    private static final CarJump CAR_JUMP = new CarJump();
    private static ClientWorld world;
    private static Vec3d zero = Vec3d.ZERO;
    private static Vec3d zero2 = Vec3d.ZERO;
    private static Vec3d entityPos;
    private static Vec3d zero3;
    private static String text;
    private static NamesHelper.Spec spec;
    private static Perspective perspective;
    private static int intValue;
    private static float floatValue;
    private static float demand;
    private static float indicatorClock;
    private static boolean wantsHop;
    private static boolean flag;
    private static boolean flag2;
    private static final List<Vector3f> LIST = new ArrayList<>();
    private static float[] devCamera;
    private static String style = "";
    private static String actionLabel = "";
    private static int intValue2;

    public static float steering(float partialTick) {
        return mounted() ? CAR_DRIVE.steering(partialTick) : CAR_RIDERS.steering();
    }

    public static float steering() {
        return steering(1.0F);
    }

    private static float cameraClearance(NamesHelper.Spec spec, Vector3f vector3f) {
        Vector3f vector3f2 = spec.eye();
        Vector3f vector3f3 = spec.seat();
        float f = vector3f.x >= 0.0F ? 1.0F : -1.0F;
        LIST.clear();
        LIST.add(vector3f);
        if (spec.kind() != NamesHelper.CarKind.CAR) {
            LIST.add(new Vector3f(f * 0.55F, vector3f2.y + 0.16F, vector3f3.z - 0.02F));
            LIST.add(new Vector3f(f * 0.14F, vector3f2.y + 0.14F, vector3f3.z + 0.05F));
            LIST.add(new Vector3f(vector3f2));
            return 0.85F;
        } else {
            float halfWidth = spec.halfWidth();
            float f2 = vector3f2.z + 0.08F;
            LIST.add(new Vector3f(f * (halfWidth + 0.14F), vector3f2.y + 0.07F, f2));
            LIST.add(new Vector3f(f * (halfWidth - 0.16F), vector3f2.y - 0.05F, f2 - 0.02F));
            if (f > 0.0F) {
                LIST.add(new Vector3f(vector3f2));
                return 1.2F;
            } else {
                LIST.add(new Vector3f(-vector3f2.x, vector3f2.y, vector3f2.z));
                LIST.add(new Vector3f(-vector3f2.x * 0.4F, vector3f2.y - 0.04F, vector3f2.z - 0.01F));
                LIST.add(new Vector3f(vector3f2));
                return 2.0F;
            }
        }
    }

    private static float catmullRom(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
        return 0.5F
            * (2.0F * var1 + (var2 - var0) * var4 + (2.0F * var0 - 5.0F * var1 + 4.0F * var2 - var3) * var5 + (3.0F * var1 - var0 - 3.0F * var2 + var3) * var6);
    }

    private static Vec3d findExitPosition(MinecraftClient client, NamesHelper.Spec spec, float yaw, double[] var3, double var4) {
        double yaw2 = Math.toRadians((double)yaw);

        for (double d1 : var3) {
            double d2 = yaw2 + Math.toRadians(d1);
            double d3 = client.player.getX() - Math.sin(d2) * var4;
            double d4 = client.player.getZ() + Math.cos(d2) * var4;
            BlockPos pos = BlockPos.ofFloored(d3, client.player.getY(), d4);
            if (client.world.isChunkLoaded(pos)) {
                Vec3d vec = new Vec3d(d3, client.player.getY() + 1.5, d4);
                BlockHitResult hit = client.world
                    .raycast(new RaycastContext(vec, vec.add(0.0, -4.5, 0.0), ShapeType.COLLIDER, FluidHandling.ANY, client.player));
                if (hit.getType() == Type.BLOCK
                    && hit.getSide() == Direction.UP
                    && client.world.getFluidState(hit.getBlockPos()).isEmpty()) {
                    Vec3d pos2 = hit.getPos();
                    double d5 = (double)(spec.halfWidth() * scale(spec));
                    double d6 = (double)(spec.halfLength() * scale(spec));
                    double d7 = (double)(spec.height() * scale(spec));
                    double d8 = yaw2 + Math.toRadians(160.0);
                    double d9 = Math.abs(Math.cos(d8)) * d5 + Math.abs(Math.sin(d8)) * d6;
                    double d10 = Math.abs(Math.sin(d8)) * d5 + Math.abs(Math.cos(d8)) * d6;
                    Box box = new Box(
                        pos2.x - d9,
                        pos2.y + 0.05,
                        pos2.z - d10,
                        pos2.x + d9,
                        pos2.y + d7,
                        pos2.z + d10
                    );
                    if (client.world.isSpaceEmpty(client.player, box)) {
                        boolean flagx = true;

                        for (int i = 0; i < 4; i++) {
                            double d11 = (i % 2 == 0 ? -0.72 : 0.72) * d5;
                            double d12 = (i < 2 ? -0.72 : 0.72) * d6;
                            Vec3d vec2 = pos2.add(d11 * Math.cos(d8) - d12 * Math.sin(d8), 0.25, d11 * Math.sin(d8) + d12 * Math.cos(d8));
                            BlockHitResult hit2 = client.world
                                .raycast(
                                    new RaycastContext(vec2, vec2.add(0.0, -0.7, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, client.player)
                                );
                            if (hit2.getType() != Type.BLOCK) {
                                flagx = false;
                                break;
                            }
                        }

                        if (flagx) {
                            return pos2;
                        }
                    }
                }
            }
        }

        return null;
    }

    private static boolean canMoveForward(MinecraftClient client, NamesHelper.Spec spec, float demand) {
        double d0 = Math.toRadians((double)yaw(1.0F));
        double d1 = -Math.sin(d0) * (double)demand;
        double d2 = Math.cos(d0) * (double)demand;
        Vec3d entityPos = client.player.getEntityPos();
        Box box = client.player.getBoundingBox();

        for (double d3 : new double[]{0.45, 0.85}) {
            Box box1 = box.offset(d1 * d3, 0.07, d2 * d3);
            if (!client.world.isSpaceEmpty(client.player, box1)) {
                Box box2 = box.offset(d1 * d3, 1.15, d2 * d3);
                return client.world.isSpaceEmpty(client.player, box2) && client.world.isSpaceEmpty(client.player, box.offset(0.0, 1.25, 0.0));
            }
        }

        return false;
    }

    private static Vec2f inputTowardsTarget(MinecraftClient client) {
        Vec3d vec = zero.subtract(client.player.getEntityPos());
        double d0 = vec.horizontalLength();
        if (d0 < 0.12) {
            return Vec2f.ZERO;
        } else {
            float f = (float)Math.min(1.0, d0 / 0.45);
            double d1 = Math.toRadians(
                (double)CarRiders.wrap((float)Math.toDegrees(Math.atan2(-vec.x, vec.z)) - client.player.getYaw())
            );
            return new Vec2f((float)(-Math.sin(d1)) * f, (float)Math.cos(d1) * f);
        }
    }

    private static void spawnDriftParticles(MinecraftClient client, double var1, NamesHelper.Spec spec) {
        if (RealisticCars.get().particles() && spec.hasEngine()) {
            if (!spec.bike() && Math.abs(CAR_DRIVE.steering(1.0F)) > 0.75F && CAR_RIDERS.speed() > 4.6F && intValue % 2 == 0) {
                for (int i = 2; i < 4; i++) {
                    NamesHelper.Wheel wheel = spec.wheels()[i];
                    if (wheel != null) {
                        Vec3d vec = toWorldPosition(wheel.center().x, 0.05F, wheel.center().z);
                        client.world.addParticleClient(ParticleTypes.CLOUD, vec.x, vec.y, vec.z, 0.0, 0.01, 0.0);
                    }
                }
            }

            int j = !(BIKE_STUNTS.throttle(1.0F) > 0.45F) && !(BIKE_STUNTS.stunt(1.0F) > 0.2F) ? 7 : 2;
            if (intValue % j == 0) {
                double d1 = Math.toRadians((double)yaw(1.0F));

                for (Vector3f vector3f : spec.exhausts()) {
                    Vec3d vec = toWorldPosition(vector3f.x, vector3f.y, vector3f.z);
                    double d0 = 0.028 + (double)BIKE_STUNTS.throttle(1.0F) * 0.055 + (double)BIKE_STUNTS.stunt(1.0F) * 0.025;
                    client.world
                        .addParticleClient(
                            ParticleTypes.SMOKE, vec.x, vec.y, vec.z, Math.sin(d1) * d0, 0.012, -Math.cos(d1) * d0
                        );
                }
            }
        }
    }

    private static Vector3f toLocalPosition(Vec3d eyePos) {
        Vec3d vec = eyePos.subtract(renderPosition(1.0F));
        double d0 = Math.toRadians((double)CAR_RIDERS.yaw(1.0F));
        double cos = Math.cos(d0);
        double sin = Math.sin(d0);
        return new Vector3f(
            (float)(vec.x * cos + vec.z * sin), (float)vec.y, (float)(-vec.x * sin + vec.z * cos)
        );
    }

    private static void playSound(SoundEvent blockIronDoorClose, float var1, float var2) {
        RealisticCars realisticCars = RealisticCars.get();
        if (realisticCars.sounds() && realisticCars.volume() > 0.0F) {
            MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(blockIronDoorClose, var1, var2 * realisticCars.volume()));
        }
    }

    private static void notifyUser(String text) {
        showActionLabel(text);
        ModuleToast.show(ModuleToast.Kind.INFO, "Realistic Cars", text);
    }

    public static void interact() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (available(client)) {
            if (!CAR_RIDERS.visible()) {
                summon();
            } else if (CAR_RIDERS.riding()) {
                dismount();
            } else if (client.player.getAbilities().flying) {
                notifyUser("Land before entering your ride");
            } else {
                NamesHelper.Spec spec = spec();
                float f = cameraClearance(spec, toLocalPosition(client.player.getEyePos()).div(scale(spec)));
                if (!spec.car() && !client.isIntegratedServerRunning()) {
                    f = 0.35F;
                }

                if (!CAR_RIDERS.enter(canEnter(), f)) {
                    notifyUser("Come closer to your ride");
                } else {
                    BIKE_STUNTS.enter(spec);
                    CAR_DRIVE.heading(CAR_RIDERS.yaw(1.0F));
                    if (client.isIntegratedServerRunning()) {
                        client.player.setSprinting(false);
                    }

                    floatValue = CAR_DRIVE.yaw(1.0F) - CarRiders.wrap(CAR_DRIVE.yaw(1.0F) - client.player.getYaw());
                    demand = 0.0F;
                    flag2 = false;
                    flag = false;
                    if (RealisticCars.get().autoCamera()) {
                        perspective = client.options.getPerspective();
                        client.options.setPerspective(Perspective.FIRST_PERSON);
                    }

                    zero3 = null;
                    entityPos = client.player.getEntityPos();
                    intValue2 = 0;
                }
            }
        }
    }

    public static void keyAction() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (available(client)
            && client.currentScreen == null
            && client.getOverlay() == null
            && client.isWindowFocused()
            && client.mouse.isCursorLocked()) {
            boolean flagx = InputUtil.isKeyPressed(client.getWindow(), 342) || InputUtil.isKeyPressed(client.getWindow(), 346);
            if (flagx) {
                cycle();
            } else {
                summon();
            }
        }
    }

    private static void restorePerspective() {
        if (perspective != null) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.options.getPerspective() == Perspective.FIRST_PERSON) {
                client.options.setPerspective(perspective);
            }

            perspective = null;
        }
    }

    public static void dismount() {
        if (CAR_RIDERS.riding()) {
            MinecraftClient client = MinecraftClient.getInstance();
            NamesHelper.Spec spec = spec();
            CAR_RIDERS.leave();
            BIKE_STUNTS.leave();
            demand = 0.0F;
            CarStunts.stop();
            zero3 = findExitPosition(
                client,
                spec,
                CAR_RIDERS.yaw(1.0F) - 160.0F,
                new double[]{160.0, 0.0, -20.0, 20.0, 90.0, -90.0},
                (double)(spec.halfLength() * scale(spec)) + 1.1
            );
            restorePerspective();
            intValue2 = 0;
        }
    }

    public static float[] devCamera() {
        return devCamera;
    }

    public static void devCamera(float[] devCamera2) {
        devCamera = devCamera2;
    }

    private static void showActionLabel(String actionLabel2) {
        actionLabel = actionLabel2;
        intValue2 = 90;
    }

    private static Vec3d toWorldPosition(float x, float y, float z) {
        return CarRenderer.worldPoint(x, y, z, 1.0F);
    }

    public static float demand() {
        return demand;
    }

    public static boolean wantsHop() {
        return wantsHop;
    }

    public static String notice() {
        return intValue2 > 0 ? actionLabel : "";
    }

    private static void spawnExhaustParticles(MinecraftClient client) {
        NamesHelper.Spec spec = spec();
        if (RealisticCars.get().particles() && !(BIKE_STUNTS.rpm(1.0F) < 0.5F)) {
            for (Vector3f vector3f : spec.exhausts()) {
                Vec3d vec = toWorldPosition(vector3f.x, vector3f.y, vector3f.z - 0.05F);
                client.world.addParticleClient(ParticleTypes.SMALL_FLAME, vec.x, vec.y, vec.z, 0.0, 0.003, 0.0);
            }
        }
    }

    public static float crank(float partialTick) {
        return CAR_DRIVE.crank(partialTick);
    }

    public static float speedKmh(float lastTickProgress) {
        return driving() ? CAR_DRIVE.speedKmh(lastTickProgress) : 0.0F;
    }

    public static boolean driving() {
        return mounted() && available(MinecraftClient.getInstance());
    }

    public static void summon() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (available(client)) {
            NamesHelper.Spec spec = spec();
            Vec3d zero4 = findExitPosition(
                client,
                spec,
                client.player.getYaw(),
                new double[]{0.0, 45.0, -45.0, 90.0, -90.0, 180.0},
                Math.max(3.2, (double)(spec.halfLength() * scale(spec)) * 0.5 + 1.9)
            );
            if (zero4 == null) {
                notifyUser("Find a flat, open space to summon your ride");
            } else {
                restorePerspective();
                CarStunts.stop();
                BIKE_STUNTS.reset();
                CAR_JUMP.reset();
                demand = 0.0F;
                zero2 = zero4;
                zero = zero4;
                CarPrompt.reset();
                zero3 = null;
                float yaw = client.player.getYaw() + 160.0F;
                CAR_RIDERS.summon(yaw);
                CAR_DRIVE.reset(yaw);
                entityPos = client.player.getEntityPos();
                playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.85F, 0.7F);
                if (RealisticCars.get().particles()) {
                    for (int i = 0; i < 28; i++) {
                        double d0 = (double)i * Math.PI * 2.0 / 28.0;
                        client.world
                            .addParticleClient(
                                ParticleTypes.END_ROD,
                                zero4.x + Math.cos(d0) * 1.4,
                                zero4.y + 0.12,
                                zero4.z + Math.sin(d0) * 1.4,
                                0.0,
                                0.022,
                                0.0
                            );
                    }
                }

                intValue2 = 0;
            }
        }
    }

    private CarController() {
    }

    public static boolean mounted() {
        return visible() && CAR_RIDERS.riding();
    }

    public static void clear() {
        CAR_RIDERS.clear();
        BIKE_STUNTS.reset();
        CAR_JUMP.reset();
        CAR_DRIVE.reset(0.0F);
        demand = 0.0F;
        floatValue = 0.0F;
        CarStunts.stop();
        restorePerspective();
        entityPos = null;
        zero3 = null;
        intValue2 = 0;
        CarPrompt.reset();
    }

    public static float scale(NamesHelper.Spec spec) {
        if (!spec.car()) {
            return 1.0F;
        } else {
            ClientPlayerEntity player = MinecraftClient.getInstance().player;
            float scale = player == null ? 1.0F : Math.clamp(player.getScale(), 0.5F, 2.0F);
            return scale * RealisticCars.get().carScale();
        }
    }

    public static void action() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (mounted() && controlsAvailable(client)) {
            NamesHelper.Spec spec = spec();
            if (spec.kind() == NamesHelper.CarKind.BICYCLE) {
                CarStunts.horn();
            } else if (BIKE_STUNTS.action()) {
                CarStunts.stunt(spec);
                showActionLabel(actionLabel());
            }
        }
    }

    public static float time(float lastTickProgress) {
        return CAR_RIDERS.time(lastTickProgress);
    }

    public static void shift(int var0) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (mounted() && controlsAvailable(client) && BIKE_STUNTS.shift(var0)) {
            boolean flagx = !RealisticCars.get().manualGearbox();
            RealisticCars.get().manualGearbox(true);
            CarStunts.shift();
            spawnExhaustParticles(client);
            if (flagx) {
                notifyUser("Manual · Gear " + BIKE_STUNTS.gear());
            } else {
                showActionLabel("Manual · Gear " + BIKE_STUNTS.gear());
            }
        }
    }

    public static boolean available(MinecraftClient client) {
        return RealisticCars.get().isEnabled()
            && client.world != null
            && client.player != null
            && client.player.isAlive()
            && !client.player.isSpectator()
            && !client.player.hasVehicle()
            && !client.player.isSleeping()
            && !client.player.isGliding()
            && !client.player.isSwimming()
            && !client.player.isSubmergedInWater();
    }

    public static NamesHelper.Spec spec() {
        String style = RealisticCars.get().style();
        if (spec == null || !style.equals(text)) {
            text = style;
            spec = NamesHelper.get(style);
        }

        return spec;
    }

    public static void frame(float var0) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (entering() && client.player != null && client.options.getPerspective().isFirstPerson()) {
            float pitch = client.player.getPitch();
            client.player.setPitch(pitch + (8.0F - pitch) * (1.0F - (float)Math.exp((double)(-var0 * 5.0F))));
        }
    }

    public static boolean visible() {
        return RealisticCars.get().isEnabled() && CAR_RIDERS.visible();
    }

    public static String style() {
        return spec().name();
    }

    public static void tick(MinecraftClient client) {
        if (world != client.world) {
            clear();
            world = client.world;
        }

        if (!RealisticCars.get().isEnabled() || client.world == null || client.player == null || !client.player.isAlive()) {
            clear();
        } else if (!available(client)) {
            if (CAR_RIDERS.riding()) {
                dismount();
            }

            entityPos = client.player.getEntityPos();
            CarStunts.stop();
        } else if (client.isPaused()) {
            CarStunts.stop();
        } else {
            intValue++;
            if (intValue2 > 0) {
                intValue2--;
            }

            String style2 = RealisticCars.get().style();
            if (!style2.equals(text)) {
                boolean visible = CAR_RIDERS.visible();
                spec();
                if (visible) {
                    clear();
                    summon();
                }
            }

            NamesHelper.Spec spec = spec();
            if (!style2.equals(style) && CarPipelines.acquire(spec.id()) != null) {
                style = style2;
            }

            CarRenderer.warmUp();
            if (!CAR_RIDERS.visible()) {
                entityPos = client.player.getEntityPos();
                CarStunts.stop();
            } else {
                Vec3d entityPos2 = client.player.getEntityPos();
                Vec3d vec = entityPos == null ? Vec3d.ZERO : entityPos2.subtract(entityPos);
                double d0 = vec.horizontalLength();
                if (entityPos != null && entityPos2.squaredDistanceTo(entityPos) > 64.0) {
                    if (CAR_RIDERS.riding()) {
                        zero = entityPos2;
                        zero2 = entityPos2;
                        CAR_JUMP.reset();
                        CAR_DRIVE.reset(client.player.getYaw());
                    }

                    entityPos = entityPos2;
                } else {
                    entityPos = entityPos2;
                    boolean flag1 = controlsAvailable(client);
                    if (CAR_RIDERS.riding() && flag1 && client.options.sneakKey.isPressed()) {
                        dismount();
                    }

                    boolean entering = entering();
                    if (entering
                        && !flag2
                        && spec.kind() == NamesHelper.CarKind.CAR
                        && CAR_RIDERS.boarding(1.0F) > (spec.x5() ? 0.9F : 0.62F)) {
                        flag2 = true;
                        playSound(SoundEvents.BLOCK_IRON_DOOR_CLOSE, 0.72F, 0.55F);
                    }

                    if (CAR_RIDERS.riding() && !entering && !flag) {
                        flag = true;
                        CarStunts.start(spec);
                    }

                    if (CAR_RIDERS.riding() && client.player.getAbilities().flying) {
                        dismount();
                    }

                    zero2 = zero;
                    boolean flag3 = client.player.isOnGround() || !CAR_JUMP.airborne();
                    if (CAR_RIDERS.riding()) {
                        if (!spec.car() && !client.isIntegratedServerRunning()) {
                            CAR_DRIVE.heading(client.player.getYaw());
                        }

                        float f = flag1 && !entering && (spec.car() || client.isIntegratedServerRunning())
                            ? (float)((client.options.leftKey.isPressed() ? 1 : 0) - (client.options.rightKey.isPressed() ? 1 : 0))
                            : 0.0F;
                        CAR_DRIVE.tick(0.05F, entering ? 0.0 : vec.x, entering ? 0.0 : vec.z, f, flag3, flag1 && !entering, spec);
                        CAR_RIDERS.tickDriving(0.05F, entering ? 0.0F : (float)(d0 * 20.0), CAR_DRIVE.yaw(1.0F), CAR_DRIVE.steering(1.0F), false);
                    } else {
                        CAR_RIDERS.tick(0.05F, 0.0F, CAR_RIDERS.yaw(1.0F), false);
                    }

                    float demand2 = CAR_RIDERS.riding() && flag1 && !entering
                        ? (float)((client.options.forwardKey.isPressed() ? 1 : 0) - (client.options.backKey.isPressed() ? 1 : 0))
                        : 0.0F;
                    demand = demand2;
                    int gear = BIKE_STUNTS.gear();
                    BIKE_STUNTS.tick(
                        0.05F,
                        CAR_RIDERS.riding() && !entering,
                        spec,
                        demand2,
                        CAR_RIDERS.riding() && !entering ? CAR_DRIVE.speed() : 0.0F,
                        CAR_DRIVE.signedDistance() * 20.0F,
                        -CAR_DRIVE.steering(1.0F),
                        RealisticCars.get().acceleration(),
                        RealisticCars.get().manualGearbox(),
                        CAR_JUMP.landing(1.0F)
                    );
                    if (BIKE_STUNTS.gear() != gear && flag1) {
                        CarStunts.shift();
                        spawnExhaustParticles(client);
                    }

                    indicatorClock += 0.05F;
                    wantsHop = client.isIntegratedServerRunning()
                        && CAR_RIDERS.riding()
                        && !entering
                        && flag1
                        && client.player.isOnGround()
                        && demand2 != 0.0F
                        && canMoveForward(client, spec, demand2);
                    if (!CAR_RIDERS.riding()) {
                        if (zero3 != null) {
                            zero = zero.lerp(zero3, 0.22);
                            if (zero.squaredDistanceTo(zero3) < 4.0E-4) {
                                zero = zero3;
                                zero3 = null;
                            }
                        }

                        Vec3d vec2 = zero.subtract(zero2);
                        CAR_DRIVE.tick(0.05F, vec2.x, vec2.z, 0.0F, false, false, spec);
                        if (entityPos2.squaredDistanceTo(zero) > 16384.0) {
                            clear();
                        }
                    } else {
                        float f1 = CAR_RIDERS.boarding(1.0F);
                        if (f1 >= 0.999F) {
                            zero = entityPos2;
                        } else if (f1 > 0.8F || entityPos2.squaredDistanceTo(zero) < 0.09) {
                            zero = zero.lerp(entityPos2, 0.36);
                        }

                        if (flag1 && !entering) {
                            spawnDriftParticles(client, d0, spec);
                        }
                    }

                    if (CAR_RIDERS.visible()) {
                        CAR_JUMP.tick(
                            client,
                            spec,
                            zero,
                            yaw(1.0F),
                            CAR_RIDERS.riding() ? entityPos2.y : (CAR_JUMP.ready() ? (double)CAR_JUMP.y(1.0F) : zero.y),
                            CAR_RIDERS.riding()
                        );
                        CarStunts.tick(
                            client,
                            CAR_RIDERS.riding() && flag1 && !entering,
                            spec,
                            BIKE_STUNTS.rpm(1.0F),
                            BIKE_STUNTS.throttle(1.0F),
                            BIKE_STUNTS.startup(1.0F),
                            BIKE_STUNTS.gear(),
                            CAR_RIDERS.speed(),
                            BIKE_STUNTS.stunt(1.0F),
                            CAR_DRIVE.steering(1.0F)
                        );
                    }
                }
            }
        }
    }

    public static boolean entering() {
        return CAR_RIDERS.riding() && CAR_RIDERS.boarding(1.0F) < 1.0F;
    }

    public static float startup(float partialTick) {
        return BIKE_STUNTS.startup(partialTick);
    }

    public static Vec2f drivingInput(Vec2f returnValue) {
        if (!driving()) {
            return returnValue;
        } else {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!client.isIntegratedServerRunning() && !spec().car()) {
                return returnValue;
            } else if (!controlsAvailable(client)) {
                return Vec2f.ZERO;
            } else if (entering()) {
                return inputTowardsTarget(client);
            } else {
                CarDrive.Input input = CAR_DRIVE.input(returnValue.y, client.player.getYaw());
                return new Vec2f(input.sideways(), input.forward());
            }
        }
    }

    public static void boardAction() {
        if (controlsAvailable(MinecraftClient.getInstance()) && CAR_RIDERS.visible()) {
            interact();
        }
    }

    public static boolean controlsAvailable(MinecraftClient client) {
        return available(client)
            && client.currentScreen == null
            && client.getOverlay() == null
            && !client.isPaused()
            && client.isWindowFocused()
            && client.mouse.isCursorLocked();
    }

    public static float actionCooldown() {
        return BIKE_STUNTS.cooldown();
    }

    public static String actionLabel() {
        return switch (spec().kind()) {
            case MOTORBIKE -> "Wheelie";
            case BICYCLE -> "Bell";
            default -> "Rev engine";
        };
    }

    public static void cycle() {
        clear();
        RealisticCars.get().nextStyle();
        spec();
        summon();
    }

    public static void pose(CarBodyPose carBodyPose, float partialTick) {
        NamesHelper.Spec spec = spec();
        carBodyPose.yaw = yaw(partialTick);
        carBodyPose.groundPitch = CAR_JUMP.pitch(partialTick);
        carBodyPose.groundRoll = CAR_JUMP.roll(partialTick);
        carBodyPose.bodyPitch = Math.clamp(BIKE_STUNTS.pitch(partialTick), -0.06F, 0.06F);
        carBodyPose.bodyRoll = BIKE_STUNTS.bank(partialTick);
        float f = (float)Math.sin((double)startup(partialTick) * Math.PI) * (float)Math.sin((double)(time(partialTick) * 32.0F)) * 0.006F;
        float f1 = spec.hasEngine() && mounted()
            ? (float)Math.sin((double)(time(partialTick) * 44.0F)) * 0.0014F * (1.0F - Math.min(1.0F, speed() / 3.0F))
            : 0.0F;
        carBodyPose.heave = BIKE_STUNTS.heave(partialTick)
            + f
            + f1
            + (spec.bike() ? 0.0F : (float)Math.sin((double)(time(partialTick) * 11.0F)) * 0.004F * Math.min(1.0F, speed() / 5.6F));
        float f2 = spec.kind() == NamesHelper.CarKind.MOTORBIKE ? 0.15F : (spec.kind() == NamesHelper.CarKind.BICYCLE ? -0.075F : 0.0F);
        carBodyPose.lean = -BIKE_STUNTS.lean(partialTick) + f2 * (1.0F - boarding(partialTick));
        carBodyPose.wheelie = spec.kind() == NamesHelper.CarKind.MOTORBIKE ? BIKE_STUNTS.stunt(partialTick) * 0.62F : 0.0F;
        carBodyPose.steer = CAR_DRIVE.steering(partialTick);
        float clamped = Math.clamp(boarding(partialTick), 0.0F, 1.0F);
        carBodyPose.door = (float)Math.sin(Math.PI * (double)clamped) * (float)(!LIST.isEmpty() && !(LIST.getFirst().x >= 0.0F) ? -1 : 1);
        carBodyPose.wheelAngle = CAR_DRIVE.angleRadians(spec, partialTick);
        carBodyPose.crank = CAR_DRIVE.crank(partialTick);
        carBodyPose.swing = 0.0F;

        for (int i = 0; i < 4; i++) {
            carBodyPose.spin[i] = CAR_DRIVE.spin(i, partialTick);
            carBodyPose.travel[i] = CAR_JUMP.travel(i, partialTick);
        }

        carBodyPose.needleSpeed = speedKmh(partialTick);
        carBodyPose.needleRpm = rpm(partialTick);
    }

    public static float speed() {
        return CAR_RIDERS.speed();
    }

    public static float cameraYawOffset(float lastTickProgress) {
        if (driving() && (spec().car() || MinecraftClient.getInstance().isIntegratedServerRunning())) {
            float f = CAR_DRIVE.yaw(lastTickProgress) - floatValue;
            if (!entering()) {
                return f;
            } else {
                float clamped = Math.clamp((boarding(lastTickProgress) - 0.08F) / 0.8F, 0.0F, 1.0F);
                return f * clamped * clamped * (3.0F - 2.0F * clamped);
            }
        } else {
            return 0.0F;
        }
    }

    public static String boardKeyName() {
        return Keyboard.keyName(RealisticCars.get().boardKey());
    }

    public static float indicatorClock() {
        return indicatorClock;
    }

    public static int dashboardGear() {
        if (driving() && !(startup(1.0F) < 0.1F)) {
            if (CAR_DRIVE.signedDistance() >= -0.002F && (demand >= 0.0F || CAR_DRIVE.speedKmh(1.0F) >= 0.4F)) {
                return demand == 0.0F && CAR_DRIVE.speedKmh(1.0F) < 0.2F ? 0 : gear();
            } else {
                return -1;
            }
        } else {
            return 0;
        }
    }

    public static Vec3d renderPosition(float partialTick) {
        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d vec = mounted() && CAR_RIDERS.boarding(1.0F) >= 0.999F && client.player != null
            ? client.player.getLerpedPos(partialTick)
            : zero2.lerp(zero, (double)Math.clamp(partialTick, 0.0F, 1.0F));
        return CAR_JUMP.ready() ? new Vec3d(vec.x, (double)CAR_JUMP.y(partialTick), vec.z) : vec;
    }

    public static float stunt(float partialTick) {
        return BIKE_STUNTS.stunt(partialTick);
    }

    public static int gear() {
        return BIKE_STUNTS.gear();
    }

    public static float brake(float partialTick) {
        return BIKE_STUNTS.brake(partialTick);
    }

    public static float throttle(float partialTick) {
        return BIKE_STUNTS.throttle(partialTick);
    }

    public static float pedal(float var0) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!mounted() || !controlsAvailable(client)) {
            return 0.0F;
        } else if (RealisticCars.get().smoothThrottle() && client.player.isOnGround() && !client.player.getAbilities().flying) {
            boolean manualGearbox = RealisticCars.get().manualGearbox();
            if (spec().car()) {
                return BIKE_STUNTS.pedal(var0, manualGearbox);
            } else {
                return client.isIntegratedServerRunning() ? var0 * BIKE_STUNTS.inputScale(manualGearbox) : var0;
            }
        } else {
            return var0;
        }
    }

    public static float rpm(float partialTick) {
        return BIKE_STUNTS.rpm(partialTick);
    }

    public static Vector3f entryEye(float lastTickProgress, Vector3f vector3f) {
        if (LIST.size() < 2) {
            return vector3f.set(spec().eye());
        } else {
            float clamped = Math.clamp(CAR_RIDERS.boarding(lastTickProgress), 0.0F, 1.0F);
            int i = LIST.size() - 1;
            float f1 = clamped * clamped * (3.0F - 2.0F * clamped) * (float)i;
            int j = Math.min(i - 1, (int)f1);
            float f2 = f1 - (float)j;
            float f3 = f2 * f2;
            float f4 = f3 * f2;
            Vector3f vector3f2 = LIST.get(Math.max(0, j - 1));
            Vector3f vector3f3 = LIST.get(j);
            Vector3f vector3f4 = LIST.get(j + 1);
            Vector3f vector3f5 = LIST.get(Math.min(i, j + 2));
            return vector3f.set(
                catmullRom(vector3f2.x, vector3f3.x, vector3f4.x, vector3f5.x, f2, f3, f4),
                catmullRom(vector3f2.y, vector3f3.y, vector3f4.y, vector3f5.y, f2, f3, f4),
                catmullRom(vector3f2.z, vector3f3.z, vector3f4.z, vector3f5.z, f2, f3, f4)
            );
        }
    }

    public static float lean(float partialTick) {
        return BIKE_STUNTS.lean(partialTick);
    }

    public static void horn() {
        if (mounted() && controlsAvailable(MinecraftClient.getInstance())) {
            CarStunts.horn();
        }
    }

    public static float boarding(float lastTickProgress) {
        float f = CAR_RIDERS.boarding(lastTickProgress);
        return !(f <= 0.0F) && !(f >= 1.0F) && spec().car() ? f * f * (3.0F - 2.0F * f) : f;
    }

    public static boolean bike() {
        return spec().bike();
    }

    public static boolean canEnter() {
        MinecraftClient client = MinecraftClient.getInstance();
        NamesHelper.Spec spec = spec();
        double d0 = Math.max(3.4, (double)(spec.halfLength() * scale(spec)) + 0.9);
        if (CAR_RIDERS.visible() && !CAR_RIDERS.riding() && available(client) && !(client.player.squaredDistanceTo(zero) > d0 * d0)) {
            Vec3d vec = zero.add(0.0, 0.7, 0.0);
            BlockHitResult hit = client.world
                .raycast(
                    new RaycastContext(client.player.getEyePos(), vec, ShapeType.COLLIDER, FluidHandling.NONE, client.player)
                );
            return hit.getType() == Type.MISS || hit.getPos().squaredDistanceTo(vec) < 0.25;
        } else {
            return false;
        }
    }

    public static float yaw(float partialTick) {
        return CAR_RIDERS.yaw(partialTick);
    }
}
