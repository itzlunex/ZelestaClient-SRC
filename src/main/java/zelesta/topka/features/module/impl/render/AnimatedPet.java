package zelesta.topka.features.module.impl.render;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.LightType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.engine.Client;
import zelesta.topka.features.cosmetic.pet.CatBehavior;
import zelesta.topka.features.cosmetic.pet.CatModel;
import zelesta.topka.features.cosmetic.pet.PetBehavior;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.features.module.impl.render.pet.PetBone;
import zelesta.topka.features.module.impl.render.piesek.PiesekBrain;
import zelesta.topka.features.module.impl.render.piesek.PiesekModel;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.manager.event_impl.DisplayEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.math.MathUtil;
import zelesta.topka.other.utils.other.HitSoundPlayer;
import zelesta.topka.other.utils.render.ColorUtil;
import zelesta.topka.other.utils.render.Draw;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "AnimatedPet",
    desc = "Client pet companion",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class AnimatedPet extends Module {
    public ModeSetting pet = new ModeSetting(this, "Pet", "Dog", "Cat");
    public StringSetting dogName = new StringSetting(this, "Dog name", "Parowkowski Piesek 67").setVisible(this::dog);
    public StringSetting catName = new StringSetting(this, "Cat name", "Mruczka").setVisible(this::cat);
    public BooleanSetting showName = new BooleanSetting(this, "Show name", true);
    public NumberSetting scale = new NumberSetting(this, "Scale", 1.0F, 0.5F, 1.8F, 0.05F);
    public NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.3F, 2.5F, 0.05F);
    public NumberSetting hoverHeight = new NumberSetting(this, "Hover height", 0.0F, 0.0F, 1.5F, 0.05F);
    public NumberSetting maxDistance = new NumberSetting(this, "Max distance", 20.0F, 10.0F, 40.0F, 1.0F);
    public NumberSetting idleInterval = new NumberSetting(this, "Idle interval", 14.0F, 6.0F, 60.0F, 1.0F);
    public BooleanSetting firstPerson = new BooleanSetting(this, "Render in first person", true);
    public MultiModeSetting catBehaviors = new MultiModeSetting(
            this,
            "Cat behaviors",
            new BooleanSetting("Stretch", true),
            new BooleanSetting("Sit", true),
            new BooleanSetting("Groom", true),
            new BooleanSetting("Sleep", true),
            new BooleanSetting("Chase tail", true),
            new BooleanSetting("Pounce", true),
            new BooleanSetting("Meow", true),
            new BooleanSetting("Zoomies", true)
        )
        .setVisible(this::cat);
    public BooleanSetting flee = new BooleanSetting(this, "Flee", true).setVisible(this::dog);
    public NumberSetting fleeChance = new NumberSetting(this, "Flee chance", 12.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canFlee);
    public NumberSetting fleeDistance = new NumberSetting(this, "Flee distance", 5.0F, 2.0F, 12.0F, 0.5F).setVisible(this::canFlee);
    public BooleanSetting lieDown = new BooleanSetting(this, "Lie down", true).setVisible(this::dog);
    public NumberSetting lieChance = new NumberSetting(this, "Lie chance", 14.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canLieDown);
    public BooleanSetting dig = new BooleanSetting(this, "Dig", true).setVisible(this::dog);
    public NumberSetting digChance = new NumberSetting(this, "Dig chance", 10.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canDig);
    public BooleanSetting bark = new BooleanSetting(this, "Bark", true).setVisible(this::dog);
    public NumberSetting barkChance = new NumberSetting(this, "Bark chance", 12.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canBark);
    public BooleanSetting playBow = new BooleanSetting(this, "Play bow", true).setVisible(this::dog);
    public NumberSetting playBowChance = new NumberSetting(this, "Play bow chance", 10.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canPlayBow);
    public BooleanSetting shake = new BooleanSetting(this, "Shake", true).setVisible(this::dog);
    public NumberSetting shakeChance = new NumberSetting(this, "Shake chance", 8.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canShake);
    public BooleanSetting sniff = new BooleanSetting(this, "Sniff", true).setVisible(this::dog);
    public NumberSetting sniffChance = new NumberSetting(this, "Sniff chance", 25.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canSniff);
    public BooleanSetting hideInBlock = new BooleanSetting(this, "Hide in block", true).setVisible(this::dog);
    public NumberSetting hideChance = new NumberSetting(this, "Hide chance", 6.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canHideInBlock);
    public BooleanSetting jumping = new BooleanSetting(this, "Jumping", true).setVisible(this::dog);
    public NumberSetting jumpChance = new NumberSetting(this, "Jump chance", 20.0F, 0.0F, 50.0F, 1.0F).setVisible(this::canJump);
    public BooleanSetting bite = new BooleanSetting(this, "Bite", true);
    public NumberSetting biteRange = new NumberSetting(this, "Bite range", 8.0F, 3.0F, 16.0F, 0.5F).setVisible(this::canBite);
    public BooleanSetting petting = new BooleanSetting(this, "Petting", true);
    public NumberSetting bellyChance = new NumberSetting(this, "Belly chance", 50.0F, 0.0F, 100.0F, 1.0F).setVisible(this::canBePetted);
    public BooleanSetting barkAtStrangers = new BooleanSetting(this, "Bark at strangers", true).setVisible(this::dog);
    public NumberSetting strangerRadius = new NumberSetting(this, "Stranger radius", 6.0F, 3.0F, 12.0F, 0.5F).setVisible(this::barksAtStrangers);
    public BooleanSetting aport = new BooleanSetting(this, "Aport", true).setVisible(this::dog);
    public BooleanSetting sounds = new BooleanSetting(this, "Sounds", true);
    public NumberSetting volume = new NumberSetting(this, "Sound volume", 50.0F, 0.0F, 100.0F, 1.0F).setVisible(this::hasSounds);
    public MultiModeSetting particles = new MultiModeSetting(
        this,
        "Particles",
        new BooleanSetting("Hearts", true),
        new BooleanSetting("Flee marks", true),
        new BooleanSetting("Blood", true),
        new BooleanSetting("Dig dust", true),
        new BooleanSetting("Sniff dust", true)
    );
    private static final Identifier BONE = Identifier.of("minecraft", "textures/item/bone.png");
    private static final long LONG_VALUE_31 = HitSoundPlayer.durationMs("piesek/dig");
    private static final long LONG_VALUE_32 = HitSoundPlayer.durationMs("piesek/glask");
    private static final double DOUBLE_VALUE_103 = 0.95;
    private static final double DOUBLE_VALUE_104 = 0.9;
    private static final float FLOAT_VALUE_44 = 1.4F;
    private static final float FLOAT_VALUE_45 = 0.4F;
    private final PiesekBrain piesekBrain = new PiesekBrain();
    private final PiesekModel piesekModel = new PiesekModel();
    private final CatBehavior catBehavior = new CatBehavior();
    private final CatModel catModel = new CatModel();
    private final Random random4 = new Random();
    private PetBone bone;
    private boolean isPressed5;
    private long longValue19;
    private long longValue20;
    private long longValue21;
    private long longValue22;
    private long longValue23;
    private long longValue24;
    private long longValue25;
    private long longValue26;
    private long longValue27;
    private long longValue28;
    private long lastTime23;

    public static AnimatedPet get() {
        return Modules.get(AnimatedPet.class);
    }

    public boolean cat() {
        return this.pet.is("Cat");
    }

    private boolean canLieDown() {
        return this.dog() && this.lieDown.getValue();
    }

    private boolean canBark() {
        return this.dog() && this.bark.getValue();
    }

    private boolean canShake() {
        return this.dog() && this.shake.getValue();
    }

    private boolean canSniff() {
        return this.dog() && this.sniff.getValue();
    }

    private boolean canHideInBlock() {
        return this.dog() && this.hideInBlock.getValue();
    }

    private boolean canPlayBow() {
        return this.dog() && this.playBow.getValue();
    }

    private boolean canJump() {
        return this.dog() && this.jumping.getValue();
    }

    private boolean canBePetted() {
        return this.dog() && this.petting.getValue();
    }

    private boolean canFlee() {
        return this.dog() && this.flee.getValue();
    }

    private boolean hasSounds() {
        return this.sounds.getValue();
    }

    private PetBehavior activeBehavior() {
        return (PetBehavior)(this.dog() ? this.piesekBrain : this.catBehavior);
    }

    private double interactionHeight() {
        return this.dog() ? 0.95 : 0.9;
    }

    public boolean startFetch() {
        if (this.dog() && this.aport.getValue() && this.bone == null && !this.piesekBrain.isEngaged() && mc.player != null && mc.world != null) {
            PiesekBrain.PiesekState state = this.piesekBrain.getState();
            if (state != PiesekBrain.PiesekState.FOLLOW
                && state != PiesekBrain.PiesekState.LAY
                && state != PiesekBrain.PiesekState.BELLY) {
                return false;
            } else {
                Vec3d eyePos = mc.player.getEyePos();
                float f = this.random4.nextFloat() * 360.0F;
                double d0 = 4.0 + this.random4.nextDouble() * 4.0;
                Vec3d pos = this.groundPosition(
                    eyePos.x + Math.cos(Math.toRadians((double)f)) * d0, eyePos.z + Math.sin(Math.toRadians((double)f)) * d0, eyePos.y
                );
                this.bone = new PetBone();
                this.bone.throwTo(eyePos, pos);
                this.piesekBrain.requestFetch(this.bone);
                HitSoundPlayer.playSound_wav("piesek/bark", this.soundVolume(), 1.15F);
                return true;
            }
        } else {
            return false;
        }
    }

    private boolean canDig() {
        return this.dog() && this.dig.getValue();
    }

    private boolean canBite() {
        return this.bite.getValue();
    }

    public boolean dog() {
        return this.pet.is("Dog");
    }

    private Vec3d groundPosition(double var1, double var3, double y) {
        for (double d0 = y + 2.0; d0 >= y - 6.0; d0 -= 0.5) {
            BlockPos pos = BlockPos.ofFloored(var1, d0 - 0.1, var3);
            if (!mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).isEmpty()) {
                return new Vec3d(var1, (double)pos.getY() + 1.05, var3);
            }
        }

        return new Vec3d(var1, y, var3);
    }

    private float soundVolume() {
        return this.volume.getValue() / 100.0F;
    }

    private void playStepSound(PetBehavior petBehavior, float var2, float var3) {
        Vec3d pos = petBehavior.getPos();
        BlockPos pos2 = BlockPos.ofFloored(pos.x, pos.y - 0.2, pos.z);
        BlockSoundGroup soundGroup = mc.world.getBlockState(pos2).getSoundGroup();
        mc.world
            .playSound(
                mc.player,
                pos2,
                soundGroup.getStepSound(),
                SoundCategory.NEUTRAL,
                this.soundVolume() * var3,
                soundGroup.getPitch() * var2 * (0.9F + this.random4.nextFloat() * 0.2F)
            );
    }

    private void resetPets() {
        this.piesekBrain.reset();
        this.catBehavior.reset();
        this.bone = null;
        this.isPressed5 = false;
    }

    private void tickDogSounds(long now) {
        boolean consumeBarkPulse = this.piesekBrain.consumeBarkPulse();
        boolean consumeTap = this.piesekBrain.consumeTap();
        boolean consumeStep = this.piesekBrain.consumeStep();
        if (this.sounds.getValue()) {
            PiesekBrain.PiesekState state = this.piesekBrain.getState();
            if (consumeStep) {
                this.playStepSound(this.piesekBrain, 1.5F, 0.35F);
            }

            if (consumeBarkPulse) {
                float pitch = state == PiesekBrain.PiesekState.BARK_ANGRY
                    ? 0.9F
                    : (state == PiesekBrain.PiesekState.BELLY ? 1.2F : 1.0F);
                HitSoundPlayer.playSound_wav(state == PiesekBrain.PiesekState.BARK_ANGRY ? "piesek/bark2" : "piesek/bark", this.soundVolume(), pitch);
            }

            if (consumeTap) {
                HitSoundPlayer.playSound_wav("piesek/step", this.soundVolume() * 0.4F, 0.9F + this.random4.nextFloat() * 0.3F);
            }

            if (state == PiesekBrain.PiesekState.BELLY && now >= this.longValue27) {
                this.longValue27 = now + 900L + this.random4.nextLong(700L);
                this.piesekBrain.openMouth(0.7F);
                HitSoundPlayer.playSound_wav("piesek/squeak2", this.soundVolume() * 0.7F, 1.05F + this.random4.nextFloat() * 0.15F);
            }

            if (state == PiesekBrain.PiesekState.LAY && now >= this.longValue23) {
                this.longValue23 = now + 1600L + this.random4.nextLong(600L);
                if (mc.player != null && mc.world != null) {
                    mc.world
                        .playSound(mc.player, mc.player.getBlockPos(), SoundEvents.ENTITY_FOX_SLEEP, SoundCategory.NEUTRAL, this.soundVolume() * 0.6F, 1.0F);
                }
            }

            if (state == PiesekBrain.PiesekState.DIG && now >= this.longValue24) {
                this.longValue24 = now + Math.max(600L, LONG_VALUE_31);
                HitSoundPlayer.playSound_wav("piesek/dig", this.soundVolume() * 0.7F, 1.0F);
            }
        }
    }

    private void tickDogParticles(long now) {
        Vec3d pos = this.piesekBrain.getPos();
        PiesekBrain.PiesekState state = this.piesekBrain.getState();
        if (this.piesekBrain.consumePoof()) {
            for (int i = 0; i < 6; i++) {
                double d0 = (this.random4.nextDouble() - 0.5) * 0.5;
                double d1 = (this.random4.nextDouble() - 0.5) * 0.5;
                mc.particleManager.addParticle(ParticleTypes.POOF, pos.x + d0, pos.y + 0.15, pos.z + d1, 0.0, 0.01, 0.0);
            }
        }

        switch (state) {
            case FOLLOW:
                if (this.particles.getValue("Hearts") && pos.distanceTo(mc.player.getEntityPos()) < 2.8 && now >= this.longValue19) {
                    this.longValue19 = now + 2800L + this.random4.nextLong(2200L);
                    this.spawnHearts(pos.add(0.0, 0.85 * (double)this.scale.getValue().floatValue(), 0.0), 1);
                }
                break;
            case FLEE:
                if (this.particles.getValue("Flee marks") && now >= this.longValue20) {
                    this.longValue20 = now + 450L;
                    mc.particleManager
                        .addParticle(
                            ParticleTypes.ANGRY_VILLAGER,
                            pos.x,
                            pos.y + 0.85 * (double)this.scale.getValue().floatValue(),
                            pos.z,
                            0.0,
                            0.0,
                            0.0
                        );
                }
                break;
            case DIG:
                if (this.particles.getValue("Dig dust") && now >= this.longValue21) {
                    this.longValue21 = now + 140L;
                    BlockPos pos2 = BlockPos.ofFloored(pos.x, pos.y - 0.2, pos.z);
                    BlockStateParticleEffect blockStateParticleEffect = new BlockStateParticleEffect(ParticleTypes.BLOCK, mc.world.getBlockState(pos2));
                    float bodyYaw = (float)Math.toRadians((double)this.piesekBrain.getBodyYaw());

                    for (int k = 0; k < 2; k++) {
                        double d2 = (k == 0 ? 1.0 : -1.0) * 0.16;
                        mc.particleManager
                            .addParticle(
                                blockStateParticleEffect,
                                pos.x - Math.sin((double)bodyYaw) * 0.35 + Math.cos((double)bodyYaw) * d2,
                                pos.y + 0.08,
                                pos.z + Math.cos((double)bodyYaw) * 0.35 + Math.sin((double)bodyYaw) * d2,
                                (this.random4.nextDouble() - 0.5) * 0.18,
                                0.14,
                                (this.random4.nextDouble() - 0.5) * 0.18
                            );
                    }
                }
                break;
            case SHAKE:
                if (now >= this.longValue21) {
                    this.longValue21 = now + 110L;

                    for (int j = 0; j < 3; j++) {
                        mc.particleManager
                            .addParticle(
                                ParticleTypes.SPLASH,
                                pos.x + (this.random4.nextDouble() - 0.5) * 0.7,
                                pos.y + 0.35 * (double)this.scale.getValue().floatValue(),
                                pos.z + (this.random4.nextDouble() - 0.5) * 0.7,
                                (this.random4.nextDouble() - 0.5) * 0.3,
                                0.12,
                                (this.random4.nextDouble() - 0.5) * 0.3
                            );
                    }
                }
                break;
            case SNIFF:
                if (this.particles.getValue("Sniff dust") && now >= this.longValue22) {
                    this.longValue22 = now + 260L;
                    Vec3d mouthWorldPos = this.piesekBrain.mouthWorldPos();
                    mc.particleManager.addParticle(ParticleTypes.SNEEZE, mouthWorldPos.x, mouthWorldPos.y - 0.28, mouthWorldPos.z, 0.0, 0.01, 0.0);
                }
        }
    }

    private void tickCatSounds(long now) {
        boolean consumeMeow = this.catBehavior.consumeMeow();
        boolean consumeStep = this.catBehavior.consumeStep();
        if (this.sounds.getValue()) {
            if (consumeStep) {
                this.playStepSound(this.catBehavior, 1.9F, 0.18F);
            }

            if (consumeMeow) {
                HitSoundPlayer.playSound_wav("meow", this.soundVolume(), 1.15F + this.random4.nextFloat() * 0.25F);
            }

            if (this.catBehavior.isPurring() && now >= this.lastTime23) {
                this.lastTime23 = now + 2800L;
                float f = this.catBehavior.getState() == CatBehavior.Mode_nm.PURR ? 1.4F : 0.4F;
                mc.world
                    .playSound(
                        mc.player,
                        BlockPos.ofFloored(this.catBehavior.getPos()),
                        SoundEvents.ENTITY_CAT_PURR,
                        SoundCategory.NEUTRAL,
                        this.soundVolume() * f,
                        1.0F
                    );
            }
        }
    }

    private int lightAt(Vec3d pos) {
        BlockPos pos2 = BlockPos.ofFloored(pos.x, pos.y + 0.4, pos.z);
        return LightmapTextureManager.pack(mc.world.getLightLevel(LightType.BLOCK, pos2), mc.world.getLightLevel(LightType.SKY, pos2));
    }

    public void triggerCat(CatBehavior.Mode_nm state) {
        this.catBehavior.trigger(state);
    }

    private void tickCatPetting(long now) {
        boolean isPressed = mc.options.useKey.isPressed();
        boolean flag1 = isPressed && !this.isPressed5;
        this.isPressed5 = isPressed;
        if (this.petting.getValue()) {
            boolean flag2 = isPressed && this.isLookingAtPet();
            if (flag1 && flag2 && this.piesekBrain.getPos().distanceTo(mc.player.getEntityPos()) < 3.5) {
                boolean onPetted = this.piesekBrain.onPetted();
                if (onPetted) {
                    this.spawnHearts(this.piesekBrain.getPos().add(0.0, 0.55 * (double)this.scale.getValue().floatValue(), 0.0), 7);
                    if (LONG_VALUE_32 > 0L) {
                        this.longValue28 = now + LONG_VALUE_32 + 200L;
                        HitSoundPlayer.playSound_wav("piesek/glask", this.soundVolume() * 0.6F, 1.0F);
                    }
                }

                this.longValue25 = now + 350L;
            }

            if (flag2 && this.piesekBrain.isBeingPetted()) {
                if (now >= this.longValue25) {
                    this.longValue25 = now + 380L;
                    this.spawnHearts(this.piesekBrain.getPos().add(0.0, 0.5 * (double)this.scale.getValue().floatValue(), 0.0), 2);
                }

                if (LONG_VALUE_32 > 0L && now >= this.longValue28) {
                    this.longValue28 = now + LONG_VALUE_32 + 200L;
                    HitSoundPlayer.playSound_wav("piesek/glask", this.soundVolume() * 0.5F, 1.0F);
                }
            }
        }
    }

    private void tickDogPetting(long lastTime) {
        boolean isPressed = mc.options.useKey.isPressed();
        boolean flag1 = isPressed && !this.isPressed5;
        this.isPressed5 = isPressed;
        if (this.petting.getValue()) {
            boolean flag2 = isPressed && this.isLookingAtPet();
            boolean flag3 = this.catBehavior.getPos().distanceTo(mc.player.getEntityPos()) < 3.5;
            if (flag2 && flag3 && this.catBehavior.getState() == CatBehavior.Mode_nm.PURR) {
                this.catBehavior.onPetted();
            } else if (flag1 && flag2 && flag3 && this.catBehavior.onPetted()) {
                this.spawnHearts(this.catBehavior.getPos().add(0.0, 0.5 * (double)this.scale.getValue().floatValue(), 0.0), 5);
                this.longValue25 = lastTime + 450L;
                this.lastTime23 = lastTime;
            }

            if (flag2 && this.catBehavior.getState() == CatBehavior.Mode_nm.PURR && lastTime >= this.longValue25) {
                this.longValue25 = lastTime + 600L;
                this.spawnHearts(this.catBehavior.getPos().add(0.0, 0.5 * (double)this.scale.getValue().floatValue(), 0.0), 2);
            }
        }
    }

    private void tickCatParticles(long now) {
        Vec3d pos = this.catBehavior.getPos();
        CatBehavior.Mode_nm state = this.catBehavior.getState();
        if (state == CatBehavior.Mode_nm.FOLLOW
            && this.particles.getValue("Hearts")
            && pos.distanceTo(mc.player.getEntityPos()) < 2.8
            && now >= this.longValue19) {
            this.longValue19 = now + 3200L + this.random4.nextLong(2600L);
            this.spawnHearts(pos.add(0.0, 0.8 * (double)this.scale.getValue().floatValue(), 0.0), 1);
        }

        if (state == CatBehavior.Mode_nm.ZOOM && now >= this.longValue21) {
            this.longValue21 = now + 180L;
            mc.particleManager.addParticle(ParticleTypes.POOF, pos.x, pos.y + 0.1, pos.z, 0.0, 0.01, 0.0);
        }
    }

    private void renderBone(MatrixStack matrixStack, Immediate entityVertexConsumers, Vec3d cameraPos, float tickDelta) {
        Vec3d pos = this.bone.getPos(tickDelta);
        float alpha = this.bone.getAlpha();
        if (!(alpha <= 0.02F)) {
            matrixStack.push();
            matrixStack.translate(pos.x - cameraPos.x, pos.y - cameraPos.y, pos.z - cameraPos.z);
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(this.bone.getSpin()));
            float f1 = 0.16F;
            VertexConsumer buffer = entityVertexConsumers.getBuffer(RenderLayers.entityTranslucent(BONE, false));
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            this.putVertex(buffer, positionMatrix, -f1, -f1, 0.0F, 0.0F, 1.0F, alpha);
            this.putVertex(buffer, positionMatrix, f1, -f1, 0.0F, 1.0F, 1.0F, alpha);
            this.putVertex(buffer, positionMatrix, f1, f1, 0.0F, 1.0F, 0.0F, alpha);
            this.putVertex(buffer, positionMatrix, -f1, f1, 0.0F, 0.0F, 0.0F, alpha);
            matrixStack.pop();
        }
    }

    private boolean isLookingAtPet() {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d rotationVec = mc.player.getRotationVec(1.0F);
        Vec3d vec = eyePos.add(rotationVec.multiply(4.0));
        Vec3d pos = this.activeBehavior().getPos();
        double scale = (double)this.scale.getValue().floatValue();
        double d1 = this.dog() ? 0.55 : 0.4;
        Box box = new Box(
            pos.x - d1 * scale,
            pos.y,
            pos.z - d1 * scale,
            pos.x + d1 * scale,
            pos.y + this.interactionHeight() * scale,
            pos.z + d1 * scale
        );
        return box.raycast(eyePos, vec).isPresent();
    }

    private void spawnHearts(Vec3d vec, int var2) {
        for (int i = 0; i < var2; i++) {
            mc.particleManager
                .addParticle(
                    ParticleTypes.HEART,
                    vec.x + (this.random4.nextDouble() - 0.5) * 0.5,
                    vec.y + this.random4.nextDouble() * 0.3,
                    vec.z + (this.random4.nextDouble() - 0.5) * 0.5,
                    0.0,
                    0.02,
                    0.0
                );
        }
    }

    public void triggerDog(PiesekBrain.PiesekState follow) {
        this.piesekBrain.forceState(follow);
    }

    private void tickBarkAtStrangers(long now) {
        if (this.barkAtStrangers.getValue()
            && !this.piesekBrain.isEngaged()
            && this.piesekBrain.getState() == PiesekBrain.PiesekState.FOLLOW
            && now >= this.longValue26) {
            this.longValue26 = now + 2000L;

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player
                    && player.isAlive()
                    && !Client.get().friendManager().isFriend(player.getName().getString())
                    && player.getEntityPos().distanceTo(mc.player.getEntityPos()) < (double)this.strangerRadius.getValue().floatValue()
                    && this.random4.nextInt(100) < 50) {
                    this.piesekBrain.aggroAt(player);
                    return;
                }
            }
        }
    }

    private void tickAttack() {
        PetBehavior activeBehavior = this.activeBehavior();
        if (activeBehavior.consumeStrike() && activeBehavior.getPrey() != null) {
            Vec3d attachPoint = activeBehavior.getAttachPoint();
            boolean dog = this.dog();
            if (this.sounds.getValue() && this.random4.nextInt(3) == 0) {
                if (dog) {
                    HitSoundPlayer.playSound_wav("piesek/squeak", this.soundVolume() * 0.7F, 0.85F + this.random4.nextFloat() * 0.3F);
                } else {
                    mc.world
                        .playSound(
                            mc.player,
                            BlockPos.ofFloored(attachPoint),
                            SoundEvents.ENTITY_CAT_HISS,
                            SoundCategory.NEUTRAL,
                            this.soundVolume(),
                            0.9F + this.random4.nextFloat() * 0.3F
                        );
                }
            }

            if (!dog || this.particles.getValue("Blood")) {
                for (int i = 0; i < 3; i++) {
                    mc.particleManager
                        .addParticle(
                            dog ? ParticleTypes.DAMAGE_INDICATOR : ParticleTypes.CRIT,
                            attachPoint.x + (this.random4.nextDouble() - 0.5) * 0.3,
                            attachPoint.y + (this.random4.nextDouble() - 0.5) * 0.25,
                            attachPoint.z + (this.random4.nextDouble() - 0.5) * 0.3,
                            (this.random4.nextDouble() - 0.5) * 0.12,
                            0.06,
                            (this.random4.nextDouble() - 0.5) * 0.12
                        );
                }
            }
        }
    }

    private void putVertex(VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, float var6, float var7, float alpha) {
        buffer.vertex(positionMatrix, var3, var4, var5)
            .color(1.0F, 1.0F, 1.0F, alpha)
            .texture(var6, var7)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
    }

    private boolean barksAtStrangers() {
        return this.dog() && this.barkAtStrangers.getValue();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetPets();
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null
            && mc.world != null
            && this.activeBehavior().isSpawned()
            && (!mc.options.getPerspective().isFirstPerson() || this.firstPerson.getValue())) {
            float tickDelta = renderEvent.getTickDelta();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Vec3d pos = this.activeBehavior().getPos(tickDelta);
            Immediate entityVertexConsumers = mc.getBufferBuilders().getEntityVertexConsumers();
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            int i = this.lightAt(pos);
            float age = (float)mc.player.age + tickDelta;
            matrixStack.push();
            matrixStack.translate(pos.x - cameraPos.x, pos.y - cameraPos.y, pos.z - cameraPos.z);
            if (this.dog()) {
                this.piesekModel.render(matrixStack, entityVertexConsumers, this.piesekBrain, age, tickDelta, this.scale.getValue(), i);
            } else {
                this.catModel.render(matrixStack, entityVertexConsumers, this.catBehavior, age, tickDelta, this.scale.getValue(), i);
            }

            matrixStack.pop();
            if (this.dog() && this.bone != null) {
                this.renderBone(matrixStack, entityVertexConsumers, cameraPos, tickDelta);
            }

            entityVertexConsumers.draw();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            if (this.dog()) {
                if (this.bone != null) {
                    this.bone.update();
                    if (this.bone.isDone()) {
                        this.bone = null;
                    }
                }

                this.piesekBrain.tick();
                this.tickCatPetting(now);
                this.tickBarkAtStrangers(now);
                this.tickDogParticles(now);
                this.tickDogSounds(now);
            } else {
                this.catBehavior.tick();
                this.tickDogPetting(now);
                this.tickCatParticles(now);
                this.tickCatSounds(now);
            }

            this.tickAttack();
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent displayEvent) {
        if (this.showName.getValue() && mc.player != null && mc.world != null && this.activeBehavior().isSpawned()) {
            Vec3d pos = this.activeBehavior()
                .getPos(displayEvent.getPartialTicks())
                .add(0.0, this.interactionHeight() * (double)this.scale.getValue().floatValue() + 0.18, 0.0);
            Vec3d vec = MathUtil.worldSpaceToScreenSpace(pos);
            if (!(vec.z <= 0.0) && !(vec.z >= 1.0)) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                if (!(cameraPos.distanceTo(pos) > 32.0)) {
                    String text = this.dog() ? this.dogName.getValue() : this.catName.getValue();
                    float width = FontRegistry.sf_regular.getWidth(text, 6.0F);
                    float x = (float)vec.x;
                    float y = (float)vec.y;
                    Draw.rect(x - width / 2.0F - 3.0F, y - 2.0F, width + 6.0F, 10.0F, ColorUtil.replAlpha(ColorUtil.background(), 90), 3.0F);
                    FontRegistry.sf_regular.drawCentered(text, x, y, 6.0F, ColorUtil.WHITE);
                }
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (this.bite.getValue()
            && mc.player != null
            && attackEvent.getTarget() instanceof LivingEntity prey
            && prey.isAlive()
            && !(prey.distanceTo(mc.player) > this.biteRange.getValue())) {
            if (this.dog()) {
                this.bone = null;
            }

            this.activeBehavior().engage(prey);
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetPets();
    }
}
