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
    private static long lastTime32 = 0L;
    private static float speed2 = 1.0F;
    private static final float FLOAT_VALUE_53 = 0.3F;
    private static final EmotePose EMOTE_POSE = new EmotePose();
    private static final EmotePose EMOTE_POSE_2 = new EmotePose();
    private static final float FLOAT_VALUE_54 = 0.8F;
    private static final float FLOAT_VALUE_55 = 8.0F;
    private static float stampedTime;
    private Perspective perspective2 = null;

    public static Emotes get() {
        return Modules.get(Emotes.class);
    }

    public static void stamp(PlayerEntityRenderState playerEntityRenderState) {
        Emote emote2 = previewEmote != null ? previewEmote : emote;
        MinecraftClient client = MinecraftClient.getInstance();
        if (emote2 != null && client.player != null && playerEntityRenderState.id == client.player.getId()) {
            float f = previewEmote != null ? previewTime : elapsedSeconds();
            float clamped = previewEmote != null ? 1.0F : MathHelper.clamp(f / 0.3F, 0.0F, 1.0F);
            ((EmoteState)playerEntityRenderState).stampEmote(emote2, f, clamped * clamped * (3.0F - 2.0F * clamped), previewEmote != null);
        }
    }

    public void stopEmote() {
        emote = null;
        lastTime32 = 0L;
        EMOTE_POSE.reset();
        if (this.perspective2 != null && mc.options != null) {
            mc.options.setPerspective(this.perspective2);
            this.perspective2 = null;
        }
    }

    private static float elapsedSeconds() {
        return (float)(System.currentTimeMillis() - lastTime32) / 1000.0F * speed2;
    }

    public static void onModelPosed(BipedEntityRenderState bipedEntityRenderState, BipedEntityModel<?> bipedEntityModel) {
        if (bipedEntityRenderState instanceof EmoteState emoteState && emoteState.getStampedEmote() != null) {
            Emote stampedEmote = emoteState.getStampedEmote();
            EMOTE_POSE.reset();
            stampedEmote.apply(EMOTE_POSE, emoteState.getStampedTime());
            boolean flag = emoteState.isStampedPreview() && stampedEmote.getProp() != EmoteProp.NONE;
            if (flag) {
                EMOTE_POSE.rootX = 0.0F;
                EMOTE_POSE.rootZ = 0.0F;
                EMOTE_POSE.rootUp = Math.min(EMOTE_POSE.rootUp, 8.0F);
            }

            EMOTE_POSE.applyTo(bipedEntityModel, emoteState.getStampedWeight());
            if (flag) {
                ModelPart rootPart = bipedEntityModel.getRootPart();
                rootPart.xScale = 0.8F;
                rootPart.yScale = 0.8F;
                rootPart.zScale = 0.8F;
            }
        }
    }

    public void playEmote(Emote emote2) {
        if (emote2 != null && mc.player != null) {
            emote = emote2;
            lastTime32 = System.currentTimeMillis();
            stampedTime = 0.0F;
            speed2 = this.speed.getValue();
            if (this.thirdPerson.getValue()) {
                if (this.perspective2 == null) {
                    this.perspective2 = mc.options.getPerspective();
                }

                mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
            }
        } else {
            this.stopEmote();
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null && emote != null) {
            if (this.interruptOnMove.getValue()) {
                PlayerInput playerInput = mc.player.input.playerInput;
                boolean flag = playerInput.forward()
                    || playerInput.backward()
                    || playerInput.left()
                    || playerInput.right()
                    || playerInput.jump();
                if (flag) {
                    this.stopEmote();
                    return;
                }
            }

            float elapsedSeconds = elapsedSeconds();
            if (!this.loop.getValue() && elapsedSeconds >= emote.getDuration()) {
                this.stopEmote();
            } else {
                EmoteProp prop = emote.getProp();
                if (prop != EmoteProp.NONE) {
                    EMOTE_POSE_2.reset();
                    emote.apply(EMOTE_POSE_2, elapsedSeconds);
                    EmoteTiming.spawnParticles(prop, EMOTE_POSE_2, elapsedSeconds, stampedTime, mc.player, mc.world);
                }

                stampedTime = elapsedSeconds;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.stopEmote();
    }

    public static boolean isPlaying() {
        return emote != null;
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (mc.player != null && mc.world != null) {
            int bindKey = this.bindKey.get();
            if (bindKey > 0 && keyEvent.getKey() == bindKey && mc.currentScreen == null) {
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
