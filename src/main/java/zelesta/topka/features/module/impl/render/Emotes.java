package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.model.ModelPart;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.render.emotes.Emote;
import zelesta.topka.features.module.impl.render.emotes.EmotePose;
import zelesta.topka.features.module.impl.render.emotes.EmoteProp;
import zelesta.topka.features.module.impl.render.emotes.EmoteState;
import zelesta.topka.features.module.impl.render.emotes.EmoteTiming;
import zelesta.topka.features.module.impl.render.emotes.EmoteWheelScreen;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Emotes",
    category = Category.RENDER,
    desc = "Radial emote wheel"
)
@Environment(EnvType.CLIENT)
public class Emotes extends Module {
    public final BindSetting bindKey = new BindSetting(this, "Open wheel key", 66);
    public final NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.25F, 2.5F, 0.05F);
    public final BooleanSetting loop = new BooleanSetting(this, "Loop", true);
    public final BooleanSetting thirdPerson = new BooleanSetting(this, "Third person", true);
    public final BooleanSetting interruptOnMove = new BooleanSetting(this, "Interrupt on move", true);
    public final NumberSetting panelScale = new NumberSetting(this, "Panel scale", 1.0F, 0.5F, 2.0F, 0.1F);
    public final BooleanSetting previewRotation = new BooleanSetting(this, "Preview rotation", true);
    public static Emote previewEmote = null;
    public static float previewTime = 0.0F;
    private static Emote emote = null;
    private static long longValue = 0L;
    private static float floatValue = 1.0F;
    private static final float FLOAT_VALUE = 0.3F;
    private static final EmotePose EMOTE_POSE = new EmotePose();
    private static final EmotePose EMOTE_POSE_2 = new EmotePose();
    private static final float FLOAT_VALUE_2 = 0.8F;
    private static final float FLOAT_VALUE_3 = 8.0F;
    private static float floatValue2;
    private Perspective perspective = null;

    public static Emotes get() {
        return Modules.get(Emotes.class);
    }

    public static void stamp(PlayerEntityRenderState var0) {
        Emote emotex = previewEmote != null ? previewEmote : emote;
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (emotex != null && minecraftclient.player != null && var0.id == minecraftclient.player.getId()) {
            float f = previewEmote != null ? previewTime : priv_phz();
            float f1 = previewEmote != null ? 1.0F : MathHelper.clamp(f / 0.3F, 0.0F, 1.0F);
            ((EmoteState)var0).stampEmote(emotex, f, f1 * f1 * (3.0F - 2.0F * f1), previewEmote != null);
        }
    }

    public void stopEmote() {
        emote = null;
        longValue = 0L;
        EMOTE_POSE.reset();
        if (this.perspective != null && mc.options != null) {
            mc.options.setPerspective(this.perspective);
            this.perspective = null;
        }
    }

    private static float priv_phz() {
        return (float)(System.currentTimeMillis() - longValue) / 1000.0F * floatValue;
    }

    public static void onModelPosed(BipedEntityRenderState var0, BipedEntityModel<?> var1) {
        if (var0 instanceof EmoteState emotestate && emotestate.getStampedEmote() != null) {
            Emote emotex = emotestate.getStampedEmote();
            EMOTE_POSE.reset();
            emotex.apply(EMOTE_POSE, emotestate.getStampedTime());
            boolean flag = emotestate.isStampedPreview() && emotex.getProp() != EmoteProp.NONE;
            if (flag) {
                EMOTE_POSE.rootX = 0.0F;
                EMOTE_POSE.rootZ = 0.0F;
                EMOTE_POSE.rootUp = Math.min(EMOTE_POSE.rootUp, 8.0F);
            }

            EMOTE_POSE.applyTo(var1, emotestate.getStampedWeight());
            if (flag) {
                ModelPart modelpart = var1.getRootPart();
                modelpart.xScale = 0.8F;
                modelpart.yScale = 0.8F;
                modelpart.zScale = 0.8F;
            }
        }
    }

    public void playEmote(Emote var1) {
        if (var1 != null && mc.player != null) {
            emote = var1;
            longValue = System.currentTimeMillis();
            floatValue2 = 0.0F;
            floatValue = this.speed.getValue();
            if (this.thirdPerson.getValue()) {
                if (this.perspective == null) {
                    this.perspective = mc.options.getPerspective();
                }

                mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
            }
        } else {
            this.stopEmote();
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null && emote != null) {
            if (this.interruptOnMove.getValue()) {
                PlayerInput playerinput = mc.player.input.playerInput;
                boolean flag = playerinput.forward()
                    || playerinput.backward()
                    || playerinput.left()
                    || playerinput.right()
                    || playerinput.jump();
                if (flag) {
                    this.stopEmote();
                    return;
                }
            }

            float f = priv_phz();
            if (!this.loop.getValue() && f >= emote.getDuration()) {
                this.stopEmote();
            } else {
                EmoteProp emoteprop = emote.getProp();
                if (emoteprop != EmoteProp.NONE) {
                    EMOTE_POSE_2.reset();
                    emote.apply(EMOTE_POSE_2, f);
                    EmoteTiming.spawnParticles(emoteprop, EMOTE_POSE_2, f, floatValue2, mc.player, mc.world);
                }

                floatValue2 = f;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.stopEmote();
    }

    public static boolean isPlaying() {
        return emote != null;
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (mc.player != null && mc.world != null) {
            int i = this.bindKey.get();
            if (i > 0 && var1.getKey() == i && mc.currentScreen == null) {
                mc.setScreen(new EmoteWheelScreen(this));
            }
        }
    }

    @Override
    public void onDisable() {
        this.stopEmote();
    }

    @Override
    public void onEnable() {
        this.stopEmote();
    }
}
