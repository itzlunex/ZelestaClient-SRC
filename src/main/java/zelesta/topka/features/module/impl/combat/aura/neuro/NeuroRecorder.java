package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import zelesta.engine.Client;
import zelesta.hud.module.impl.hud.NotificationsHudModule;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.features.module.impl.combat.AutoGApple;
import zelesta.topka.features.module.impl.combat.AutoSoup;
import zelesta.topka.features.module.impl.combat.AutoTotem;
import zelesta.topka.features.module.impl.combat.NoServerDesync;
import zelesta.topka.features.module.impl.combat.NoServerPack;
import zelesta.topka.features.module.impl.combat.NoSlotChange;
import zelesta.topka.features.module.impl.player.ClickHelper;
import zelesta.topka.features.module.impl.player.GhostHand;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.Component;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.other.ChatUtil;

@Environment(EnvType.CLIENT)
public class NeuroRecorder extends Component {
    private static final double DOUBLE_VALUE = 8.0;
    private static final double DOUBLE_VALUE_2 = 10.0;
    private static final double DOUBLE_VALUE_3 = 6.0;
    private static final double DOUBLE_VALUE_4 = 14.0;
    private static final float FLOAT_VALUE_3 = 60.0F;
    private static final float FLOAT_VALUE_4 = 100.0F;
    private static final double DOUBLE_VALUE_5 = 4.5;
    private static final float FLOAT_VALUE_5 = 25.0F;
    private static final int INT_VALUE = 100;
    private static final int INT_VALUE_2 = 10;
    private static final String NEURO_RECORDING = "Neuro recording";
    private static final int INT_VALUE_3 = 600;
    public static final int MIN_PART_FRAMES = 40;
    public static final int MIN_SESSION_FRAMES = 600;
    private static final Set<Class<? extends Module>> SET = Set.of(
        AutoTotem.class, AutoGApple.class, AutoSoup.class, NoServerPack.class, NoSlotChange.class, NoServerDesync.class
    );
    private static final Set<Class<? extends Module>> SET_2 = Set.of(GhostHand.class, ClickHelper.class);
    private static final List<NeuroFrame> LIST = new ArrayList<>();
    private static final List<Module> LIST_2 = new ArrayList<>();
    private static boolean recording;
    private static boolean flag;
    private static int intValue;
    private static boolean flag2;
    private static int age = -1073741824;
    private static int attackCount;
    private static int fightCount;
    private static LivingEntity player;
    private static NeuroDummy player2;

    public NeuroRecorder() {
        ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(networkHandler, client) -> this.finishPractice());
    }

    public static int start() {
        return start(null);
    }

    public static int start(NeuroDummy player3) {
        LIST.clear();
        intValue = 0;
        flag = false;
        attackCount = 0;
        fightCount = 0;
        player = null;
        flag2 = false;
        age = -1073741824;
        recording = true;
        player2 = player3;
        AttackAura.target = null;

        for (Module module : Client.get().moduleManager().values()) {
            boolean flagx = module.getCategory() == Category.COMBAT && !SET.contains(module.getClass());
            if ((flagx || SET_2.contains(module.getClass())) && !module.isSuppressed()) {
                module.setSuppressed(true);
                LIST_2.add(module);
            }
        }

        return LIST_2.size();
    }

    public static int stop() throws IOException {
        recording = false;
        player2 = null;
        player = null;
        flag2 = false;

        for (Module module : LIST_2) {
            module.setSuppressed(false);
        }

        LIST_2.clear();
        if (!NeuroManager.isTraining()) {
            NotificationsHudModule.setProgress(null);
        }

        try {
            boolean flagx = intValue + LIST.size() >= 600;
            if (flagx && LIST.size() >= 40) {
                flushSegment();
            }
        } finally {
            LIST.clear();
        }

        return intValue;
    }

    public static int pendingFrames() {
        return LIST.size();
    }

    public static boolean isPracticing() {
        return player2 != null;
    }

    public static boolean isRecording() {
        return recording;
    }

    public static int attackCount() {
        return attackCount;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (recording && mc.player != null && mc.world != null) {
            if (player2 != null && player2 != NeuroDummy.get()) {
                this.finishPractice();
            } else {
                LivingEntity partner = mc.currentScreen == null && mc.player.isAlive() && !RotationComponent.isRotating() ? findPartner() : null;
                if (partner == null) {
                    player = null;
                    if (mc.player.age - age > 5) {
                        flag2 = false;
                    }

                    if (mc.player.age % 10 == 0 && !NeuroManager.isTraining()) {
                        updateProgress();
                    }
                } else {
                    boolean flagx = flag2;
                    flag2 = false;
                    if (partner != player) {
                        player = partner;
                        fightCount++;
                    }

                    LIST.add(NeuroCalibration.frame(partner, flagx));
                    if (flagx) {
                        attackCount++;
                    }

                    if (LIST.size() >= 600 && !flag) {
                        tickSafely();
                    }

                    if (mc.player.age % 10 == 0 && !NeuroManager.isTraining()) {
                        updateProgress();
                    }
                }
            }
        }
    }

    public static int fightCount() {
        return fightCount;
    }

    public static int frameCount() {
        return intValue + LIST.size();
    }

    private static void flushSegment() throws IOException {
        NeuroManager.saveRecord(LIST);
        intValue = intValue + LIST.size();
        LIST.clear();
    }

    private static float angleTo(LivingEntity player) {
        Rotation rotation = Rotation.between(mc.player.getEyePos(), player.getBoundingBox().getCenter());
        return (float)Math.hypot(
            (double)MathHelper.wrapDegrees(rotation.yaw - mc.player.getYaw()), (double)(rotation.pitch - mc.player.getPitch())
        );
    }

    private static void updateProgress() {
        int i = frameCount() / 20;
        String s = String.format(Locale.ROOT, "%d:%02d", i / 60, i % 60);
        String detail = frameCount() < 600 ? s + " / min 0:30" : s;
        NotificationsHudModule.setProgress(
            new NotificationsHudModule.Progress("Neuro recording", detail, -1.0F, String.format(Locale.ROOT, "%d hits | %d fights", attackCount, fightCount))
        );
    }

    private static LivingEntity findPartner() {
        if (player2 != null) {
            double distance = (double)mc.player.distanceTo(player2);
            if (player == player2) {
                return distance <= 14.0 ? player2 : null;
            } else {
                return distance <= 6.0 && angleTo(player2) <= 60.0F && mc.player.canSee(player2) ? player2 : null;
            }
        } else {
            boolean flagx = mc.player.age - age <= 100 || mc.player.hurtTime > 0;
            if (player == null
                || !player.isAlive()
                || player.isRemoved()
                || !((double)mc.player.distanceTo(player) <= 10.0)
                || !flagx && (!((double)mc.player.distanceTo(player) <= 8.0) || !(angleTo(player) <= 100.0F))) {
                PlayerEntity player = null;
                float f = 60.0F;

                for (PlayerEntity player2 : mc.world.getPlayers()) {
                    if (player2 != mc.player
                        && !(player2 instanceof NeuroDummy)
                        && player2.isAlive()
                        && !((double)mc.player.distanceTo(player2) > 8.0)) {
                        float f1 = angleTo(player2);
                        boolean flag1 = flagx || (double)mc.player.distanceTo(player2) <= 4.5 && f1 <= 25.0F;
                        if (flag1 && f1 < f) {
                            f = f1;
                            player = player2;
                        }
                    }
                }

                return player;
            } else {
                return player;
            }
        }
    }

    public static void onDummyHit(NeuroDummy partner) {
        if (player2 == partner && mc.player != null) {
            age = mc.player.age;
            flag2 = true;
            player = partner;
        }
    }

    private void finishPractice() {
        NeuroDummy.remove();
        if (player2 != null) {
            try {
                stop();
            } catch (IOException ioException) {
                ChatUtil.addChatMessage("§cNeuro: could not save dummy practice: " + ioException.getMessage());
            }
        }

        age = -1073741824;
        flag2 = false;
        player = null;
    }

    private static void tickSafely() {
        try {
            flushSegment();
        } catch (IOException ioException) {
            flag = true;
            ChatUtil.addChatMessage("§cNeuro: autosave failed, the rest is kept in memory until §f.neuro stop§c: " + ioException.getMessage());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.finishPractice();
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (recording && player2 == null && mc.player != null) {
            age = mc.player.age;
            flag2 = true;
            if (attackEvent.getTarget() instanceof PlayerEntity partner && partner != mc.player) {
                player = partner;
            }
        }
    }
}
