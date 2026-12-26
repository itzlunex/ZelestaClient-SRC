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
    public NumberSetting fleeChance = new NumberSetting(this, "Flee chance", 12.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_dhg);
    public NumberSetting fleeDistance = new NumberSetting(this, "Flee distance", 5.0F, 2.0F, 12.0F, 0.5F).setVisible(this::priv_dhg);
    public BooleanSetting lieDown = new BooleanSetting(this, "Lie down", true).setVisible(this::dog);
    public NumberSetting lieChance = new NumberSetting(this, "Lie chance", 14.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_qhg);
    public BooleanSetting dig = new BooleanSetting(this, "Dig", true).setVisible(this::dog);
    public NumberSetting digChance = new NumberSetting(this, "Dig chance", 10.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_rhg);
    public BooleanSetting bark = new BooleanSetting(this, "Bark", true).setVisible(this::dog);
    public NumberSetting barkChance = new NumberSetting(this, "Bark chance", 12.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_zhg);
    public BooleanSetting playBow = new BooleanSetting(this, "Play bow", true).setVisible(this::dog);
    public NumberSetting playBowChance = new NumberSetting(this, "Play bow chance", 10.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_shg);
    public BooleanSetting shake = new BooleanSetting(this, "Shake", true).setVisible(this::dog);
    public NumberSetting shakeChance = new NumberSetting(this, "Shake chance", 8.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_xhg);
    public BooleanSetting sniff = new BooleanSetting(this, "Sniff", true).setVisible(this::dog);
    public NumberSetting sniffChance = new NumberSetting(this, "Sniff chance", 25.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_ehg);
    public BooleanSetting hideInBlock = new BooleanSetting(this, "Hide in block", true).setVisible(this::dog);
    public NumberSetting hideChance = new NumberSetting(this, "Hide chance", 6.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_ihg);
    public BooleanSetting jumping = new BooleanSetting(this, "Jumping", true).setVisible(this::dog);
    public NumberSetting jumpChance = new NumberSetting(this, "Jump chance", 20.0F, 0.0F, 50.0F, 1.0F).setVisible(this::priv_uhg);
    public BooleanSetting bite = new BooleanSetting(this, "Bite", true);
    public NumberSetting biteRange = new NumberSetting(this, "Bite range", 8.0F, 3.0F, 16.0F, 0.5F).setVisible(this::priv_vhg);
    public BooleanSetting petting = new BooleanSetting(this, "Petting", true);
    public NumberSetting bellyChance = new NumberSetting(this, "Belly chance", 50.0F, 0.0F, 100.0F, 1.0F).setVisible(this::priv_ohg);
    public BooleanSetting barkAtStrangers = new BooleanSetting(this, "Bark at strangers", true).setVisible(this::dog);
    public NumberSetting strangerRadius = new NumberSetting(this, "Stranger radius", 6.0F, 3.0F, 12.0F, 0.5F).setVisible(this::priv_ghg);
    public BooleanSetting aport = new BooleanSetting(this, "Aport", true).setVisible(this::dog);
    public BooleanSetting sounds = new BooleanSetting(this, "Sounds", true);
    public NumberSetting volume = new NumberSetting(this, "Sound volume", 50.0F, 0.0F, 100.0F, 1.0F).setVisible(this::priv_fhg);
    public MultiModeSetting particles = new MultiModeSetting(
        this,
        "Particles",
        new BooleanSetting("Hearts", true),
        new BooleanSetting("Flee marks", true),
        new BooleanSetting("Blood", true),
        new BooleanSetting("Dig dust", true),
        new BooleanSetting("Sniff dust", true)
    );
    private static final Identifier IDENTIFIER = Identifier.of("minecraft", "textures/item/bone.png");
    private static final long LONG_VALUE = HitSoundPlayer.durationMs("piesek/dig");
    private static final long LONG_VALUE_2 = HitSoundPlayer.durationMs("piesek/glask");
    private static final double DOUBLE_VALUE = 0.95;
    private static final double DOUBLE_VALUE_2 = 0.9;
    private static final float FLOAT_VALUE = 1.4F;
    private static final float FLOAT_VALUE_2 = 0.4F;
    private final PiesekBrain piesekBrain = new PiesekBrain();
    private final PiesekModel piesekModel = new PiesekModel();
    private final CatBehavior catBehavior = new CatBehavior();
    private final CatModel catModel = new CatModel();
    private final Random random = new Random();
    private PetBone petBone;
    private boolean flag;
    private long longValue;
    private long longValue2;
    private long longValue3;
    private long longValue4;
    private long longValue5;
    private long longValue6;
    private long longValue7;
    private long longValue8;
    private long longValue9;
    private long longValue10;
    private long longValue11;

    public static AnimatedPet get() {
        return Modules.get(AnimatedPet.class);
    }

    public boolean cat() {
        return this.pet.is("Cat");
    }

    private boolean priv_qhg() {
        return this.dog() && this.lieDown.getValue();
    }

    private boolean priv_zhg() {
        return this.dog() && this.bark.getValue();
    }

    private boolean priv_xhg() {
        return this.dog() && this.shake.getValue();
    }

    private boolean priv_ehg() {
        return this.dog() && this.sniff.getValue();
    }

    private boolean priv_ihg() {
        return this.dog() && this.hideInBlock.getValue();
    }

    private boolean priv_shg() {
        return this.dog() && this.playBow.getValue();
    }

    private boolean priv_uhg() {
        return this.dog() && this.jumping.getValue();
    }

    private boolean priv_ohg() {
        return this.dog() && this.petting.getValue();
    }

    private boolean priv_dhg() {
        return this.dog() && this.flee.getValue();
    }

    private boolean priv_fhg() {
        return this.sounds.getValue();
    }

    private PetBehavior priv_phg() {
        return (PetBehavior)(this.dog() ? this.piesekBrain : this.catBehavior);
    }

    private double priv_whg() {
        return this.dog() ? 0.95 : 0.9;
    }

    public boolean startFetch() {
        if (this.dog() && this.aport.getValue() && this.petBone == null && !this.piesekBrain.isEngaged() && mc.player != null && mc.world != null) {
            PiesekBrain.PiesekState piesekbrain$piesekstate = this.piesekBrain.getState();
            if (piesekbrain$piesekstate != PiesekBrain.PiesekState.FOLLOW
                && piesekbrain$piesekstate != PiesekBrain.PiesekState.LAY
                && piesekbrain$piesekstate != PiesekBrain.PiesekState.BELLY) {
                return false;
            } else {
                Vec3d vec3d = mc.player.getEyePos();
                float f = this.random.nextFloat() * 360.0F;
                double d0 = 4.0 + this.random.nextDouble() * 4.0;
                Vec3d vec3d1 = this.priv_qhh(
                    vec3d.x + Math.cos(Math.toRadians((double)f)) * d0, vec3d.z + Math.sin(Math.toRadians((double)f)) * d0, vec3d.y
                );
                this.petBone = new PetBone();
                this.petBone.throwTo(vec3d, vec3d1);
                this.piesekBrain.requestFetch(this.petBone);
                HitSoundPlayer.playSound_wav("piesek/bark", this.priv_khh(), 1.15F);
                return true;
            }
        } else {
            return false;
        }
    }

    private boolean priv_rhg() {
        return this.dog() && this.dig.getValue();
    }

    private boolean priv_vhg() {
        return this.bite.getValue();
    }

    public boolean dog() {
        return this.pet.is("Dog");
    }

    private Vec3d priv_qhh(double var1, double var3, double var5) {
        for (double d0 = var5 + 2.0; d0 >= var5 - 6.0; d0 -= 0.5) {
            BlockPos blockpos = BlockPos.ofFloored(var1, d0 - 0.1, var3);
            if (!mc.world.getBlockState(blockpos).getCollisionShape(mc.world, blockpos).isEmpty()) {
                return new Vec3d(var1, (double)blockpos.getY() + 1.05, var3);
            }
        }

        return new Vec3d(var1, var5, var3);
    }

    private float priv_khh() {
        return this.volume.getValue() / 100.0F;
    }

    private void priv_jhh(PetBehavior var1, float var2, float var3) {
        Vec3d vec3d = var1.getPos();
        BlockPos blockpos = BlockPos.ofFloored(vec3d.x, vec3d.y - 0.2, vec3d.z);
        BlockSoundGroup blocksoundgroup = mc.world.getBlockState(blockpos).getSoundGroup();
        mc.world
            .playSound(
                mc.player,
                blockpos,
                blocksoundgroup.getStepSound(),
                SoundCategory.NEUTRAL,
                this.priv_khh() * var3,
                blocksoundgroup.getPitch() * var2 * (0.9F + this.random.nextFloat() * 0.2F)
            );
    }

    private void priv_lhg() {
        this.piesekBrain.reset();
        this.catBehavior.reset();
        this.petBone = null;
        this.flag = false;
    }

    private void priv_thh(long var1) {
        boolean flagx = this.piesekBrain.consumeBarkPulse();
        boolean flag1 = this.piesekBrain.consumeTap();
        boolean flag2 = this.piesekBrain.consumeStep();
        if (this.sounds.getValue()) {
            PiesekBrain.PiesekState piesekbrain$piesekstate = this.piesekBrain.getState();
            if (flag2) {
                this.priv_jhh(this.piesekBrain, 1.5F, 0.35F);
            }

            if (flagx) {
                float f = piesekbrain$piesekstate == PiesekBrain.PiesekState.BARK_ANGRY
                    ? 0.9F
                    : (piesekbrain$piesekstate == PiesekBrain.PiesekState.BELLY ? 1.2F : 1.0F);
                HitSoundPlayer.playSound_wav(piesekbrain$piesekstate == PiesekBrain.PiesekState.BARK_ANGRY ? "piesek/bark2" : "piesek/bark", this.priv_khh(), f);
            }

            if (flag1) {
                HitSoundPlayer.playSound_wav("piesek/step", this.priv_khh() * 0.4F, 0.9F + this.random.nextFloat() * 0.3F);
            }

            if (piesekbrain$piesekstate == PiesekBrain.PiesekState.BELLY && var1 >= this.longValue9) {
                this.longValue9 = var1 + 900L + this.random.nextLong(700L);
                this.piesekBrain.openMouth(0.7F);
                HitSoundPlayer.playSound_wav("piesek/squeak2", this.priv_khh() * 0.7F, 1.05F + this.random.nextFloat() * 0.15F);
            }

            if (piesekbrain$piesekstate == PiesekBrain.PiesekState.LAY && var1 >= this.longValue5) {
                this.longValue5 = var1 + 1600L + this.random.nextLong(600L);
                if (mc.player != null && mc.world != null) {
                    mc.world
                        .playSound(mc.player, mc.player.getBlockPos(), SoundEvents.ENTITY_FOX_SLEEP, SoundCategory.NEUTRAL, this.priv_khh() * 0.6F, 1.0F);
                }
            }

            if (piesekbrain$piesekstate == PiesekBrain.PiesekState.DIG && var1 >= this.longValue6) {
                this.longValue6 = var1 + Math.max(600L, LONG_VALUE);
                HitSoundPlayer.playSound_wav("piesek/dig", this.priv_khh() * 0.7F, 1.0F);
            }
        }
    }

    private void priv_ahh(long var1) {
        Vec3d vec3d = this.piesekBrain.getPos();
        PiesekBrain.PiesekState piesekbrain$piesekstate = this.piesekBrain.getState();
        if (this.piesekBrain.consumePoof()) {
            for (int i = 0; i < 6; i++) {
                double d0 = (this.random.nextDouble() - 0.5) * 0.5;
                double d1 = (this.random.nextDouble() - 0.5) * 0.5;
                mc.particleManager.addParticle(ParticleTypes.POOF, vec3d.x + d0, vec3d.y + 0.15, vec3d.z + d1, 0.0, 0.01, 0.0);
            }
        }

        switch (piesekbrain$piesekstate) {
            case FOLLOW:
                if (this.particles.getValue("Hearts") && vec3d.distanceTo(mc.player.getEntityPos()) < 2.8 && var1 >= this.longValue) {
                    this.longValue = var1 + 2800L + this.random.nextLong(2200L);
                    this.priv_hhh(vec3d.add(0.0, 0.85 * (double)this.scale.getValue().floatValue(), 0.0), 1);
                }
                break;
            case FLEE:
                if (this.particles.getValue("Flee marks") && var1 >= this.longValue2) {
                    this.longValue2 = var1 + 450L;
                    mc.particleManager
                        .addParticle(
                            ParticleTypes.ANGRY_VILLAGER,
                            vec3d.x,
                            vec3d.y + 0.85 * (double)this.scale.getValue().floatValue(),
                            vec3d.z,
                            0.0,
                            0.0,
                            0.0
                        );
                }
                break;
            case DIG:
                if (this.particles.getValue("Dig dust") && var1 >= this.longValue3) {
                    this.longValue3 = var1 + 140L;
                    BlockPos blockpos = BlockPos.ofFloored(vec3d.x, vec3d.y - 0.2, vec3d.z);
                    BlockStateParticleEffect blockstateparticleeffect = new BlockStateParticleEffect(ParticleTypes.BLOCK, mc.world.getBlockState(blockpos));
                    float f = (float)Math.toRadians((double)this.piesekBrain.getBodyYaw());

                    for (int k = 0; k < 2; k++) {
                        double d2 = (k == 0 ? 1.0 : -1.0) * 0.16;
                        mc.particleManager
                            .addParticle(
                                blockstateparticleeffect,
                                vec3d.x - Math.sin((double)f) * 0.35 + Math.cos((double)f) * d2,
                                vec3d.y + 0.08,
                                vec3d.z + Math.cos((double)f) * 0.35 + Math.sin((double)f) * d2,
                                (this.random.nextDouble() - 0.5) * 0.18,
                                0.14,
                                (this.random.nextDouble() - 0.5) * 0.18
                            );
                    }
                }
                break;
            case SHAKE:
                if (var1 >= this.longValue3) {
                    this.longValue3 = var1 + 110L;

                    for (int j = 0; j < 3; j++) {
                        mc.particleManager
                            .addParticle(
                                ParticleTypes.SPLASH,
                                vec3d.x + (this.random.nextDouble() - 0.5) * 0.7,
                                vec3d.y + 0.35 * (double)this.scale.getValue().floatValue(),
                                vec3d.z + (this.random.nextDouble() - 0.5) * 0.7,
                                (this.random.nextDouble() - 0.5) * 0.3,
                                0.12,
                                (this.random.nextDouble() - 0.5) * 0.3
                            );
                    }
                }
                break;
            case SNIFF:
                if (this.particles.getValue("Sniff dust") && var1 >= this.longValue4) {
                    this.longValue4 = var1 + 260L;
                    Vec3d vec3d1 = this.piesekBrain.mouthWorldPos();
                    mc.particleManager.addParticle(ParticleTypes.SNEEZE, vec3d1.x, vec3d1.y - 0.28, vec3d1.z, 0.0, 0.01, 0.0);
                }
        }
    }

    private void priv_chh(long var1) {
        boolean flagx = this.catBehavior.consumeMeow();
        boolean flag1 = this.catBehavior.consumeStep();
        if (this.sounds.getValue()) {
            if (flag1) {
                this.priv_jhh(this.catBehavior, 1.9F, 0.18F);
            }

            if (flagx) {
                HitSoundPlayer.playSound_wav("meow", this.priv_khh(), 1.15F + this.random.nextFloat() * 0.25F);
            }

            if (this.catBehavior.isPurring() && var1 >= this.longValue11) {
                this.longValue11 = var1 + 2800L;
                float f = this.catBehavior.getState() == CatBehavior.Mode_nm.PURR ? 1.4F : 0.4F;
                mc.world
                    .playSound(
                        mc.player,
                        BlockPos.ofFloored(this.catBehavior.getPos()),
                        SoundEvents.ENTITY_CAT_PURR,
                        SoundCategory.NEUTRAL,
                        this.priv_khh() * f,
                        1.0F
                    );
            }
        }
    }

    private int priv_dhh(Vec3d var1) {
        BlockPos blockpos = BlockPos.ofFloored(var1.x, var1.y + 0.4, var1.z);
        return LightmapTextureManager.pack(mc.world.getLightLevel(LightType.BLOCK, blockpos), mc.world.getLightLevel(LightType.SKY, blockpos));
    }

    public void triggerCat(CatBehavior.Mode_nm var1) {
        this.catBehavior.trigger(var1);
    }

    private void priv_nhg(long var1) {
        boolean flagx = mc.options.useKey.isPressed();
        boolean flag1 = flagx && !this.flag;
        this.flag = flagx;
        if (this.petting.getValue()) {
            boolean flag2 = flagx && this.priv_aahg();
            if (flag1 && flag2 && this.piesekBrain.getPos().distanceTo(mc.player.getEntityPos()) < 3.5) {
                boolean flag3 = this.piesekBrain.onPetted();
                if (flag3) {
                    this.priv_hhh(this.piesekBrain.getPos().add(0.0, 0.55 * (double)this.scale.getValue().floatValue(), 0.0), 7);
                    if (LONG_VALUE_2 > 0L) {
                        this.longValue10 = var1 + LONG_VALUE_2 + 200L;
                        HitSoundPlayer.playSound_wav("piesek/glask", this.priv_khh() * 0.6F, 1.0F);
                    }
                }

                this.longValue7 = var1 + 350L;
            }

            if (flag2 && this.piesekBrain.isBeingPetted()) {
                if (var1 >= this.longValue7) {
                    this.longValue7 = var1 + 380L;
                    this.priv_hhh(this.piesekBrain.getPos().add(0.0, 0.5 * (double)this.scale.getValue().floatValue(), 0.0), 2);
                }

                if (LONG_VALUE_2 > 0L && var1 >= this.longValue10) {
                    this.longValue10 = var1 + LONG_VALUE_2 + 200L;
                    HitSoundPlayer.playSound_wav("piesek/glask", this.priv_khh() * 0.5F, 1.0F);
                }
            }
        }
    }

    private void priv_yhg(long var1) {
        boolean flagx = mc.options.useKey.isPressed();
        boolean flag1 = flagx && !this.flag;
        this.flag = flagx;
        if (this.petting.getValue()) {
            boolean flag2 = flagx && this.priv_aahg();
            boolean flag3 = this.catBehavior.getPos().distanceTo(mc.player.getEntityPos()) < 3.5;
            if (flag2 && flag3 && this.catBehavior.getState() == CatBehavior.Mode_nm.PURR) {
                this.catBehavior.onPetted();
            } else if (flag1 && flag2 && flag3 && this.catBehavior.onPetted()) {
                this.priv_hhh(this.catBehavior.getPos().add(0.0, 0.5 * (double)this.scale.getValue().floatValue(), 0.0), 5);
                this.longValue7 = var1 + 450L;
                this.longValue11 = var1;
            }

            if (flag2 && this.catBehavior.getState() == CatBehavior.Mode_nm.PURR && var1 >= this.longValue7) {
                this.longValue7 = var1 + 600L;
                this.priv_hhh(this.catBehavior.getPos().add(0.0, 0.5 * (double)this.scale.getValue().floatValue(), 0.0), 2);
            }
        }
    }

    private void priv_bhh(long var1) {
        Vec3d vec3d = this.catBehavior.getPos();
        CatBehavior.Mode_nm catbehavior$mode_nm = this.catBehavior.getState();
        if (catbehavior$mode_nm == CatBehavior.Mode_nm.FOLLOW
            && this.particles.getValue("Hearts")
            && vec3d.distanceTo(mc.player.getEntityPos()) < 2.8
            && var1 >= this.longValue) {
            this.longValue = var1 + 3200L + this.random.nextLong(2600L);
            this.priv_hhh(vec3d.add(0.0, 0.8 * (double)this.scale.getValue().floatValue(), 0.0), 1);
        }

        if (catbehavior$mode_nm == CatBehavior.Mode_nm.ZOOM && var1 >= this.longValue3) {
            this.longValue3 = var1 + 180L;
            mc.particleManager.addParticle(ParticleTypes.POOF, vec3d.x, vec3d.y + 0.1, vec3d.z, 0.0, 0.01, 0.0);
        }
    }

    private void priv_rhh(MatrixStack var1, Immediate var2, Vec3d var3, float var4) {
        Vec3d vec3d = this.petBone.getPos(var4);
        float f = this.petBone.getAlpha();
        if (!(f <= 0.02F)) {
            var1.push();
            var1.translate(vec3d.x - var3.x, vec3d.y - var3.y, vec3d.z - var3.z);
            var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
            var1.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
            var1.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(this.petBone.getSpin()));
            float f1 = 0.16F;
            VertexConsumer vertexconsumer = var2.getBuffer(RenderLayers.entityTranslucent(IDENTIFIER, false));
            Matrix4f matrix4f = var1.peek().getPositionMatrix();
            this.priv_zhh(vertexconsumer, matrix4f, -f1, -f1, 0.0F, 0.0F, 1.0F, f);
            this.priv_zhh(vertexconsumer, matrix4f, f1, -f1, 0.0F, 1.0F, 1.0F, f);
            this.priv_zhh(vertexconsumer, matrix4f, f1, f1, 0.0F, 1.0F, 0.0F, f);
            this.priv_zhh(vertexconsumer, matrix4f, -f1, f1, 0.0F, 0.0F, 0.0F, f);
            var1.pop();
        }
    }

    private boolean priv_aahg() {
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = mc.player.getRotationVec(1.0F);
        Vec3d vec3d2 = vec3d.add(vec3d1.multiply(4.0));
        Vec3d vec3d3 = this.priv_phg().getPos();
        double d0 = (double)this.scale.getValue().floatValue();
        double d1 = this.dog() ? 0.55 : 0.4;
        Box box = new Box(
            vec3d3.x - d1 * d0,
            vec3d3.y,
            vec3d3.z - d1 * d0,
            vec3d3.x + d1 * d0,
            vec3d3.y + this.priv_whg() * d0,
            vec3d3.z + d1 * d0
        );
        return box.raycast(vec3d, vec3d2).isPresent();
    }

    private void priv_hhh(Vec3d var1, int var2) {
        for (int i = 0; i < var2; i++) {
            mc.particleManager
                .addParticle(
                    ParticleTypes.HEART,
                    var1.x + (this.random.nextDouble() - 0.5) * 0.5,
                    var1.y + this.random.nextDouble() * 0.3,
                    var1.z + (this.random.nextDouble() - 0.5) * 0.5,
                    0.0,
                    0.02,
                    0.0
                );
        }
    }

    public void triggerDog(PiesekBrain.PiesekState var1) {
        this.piesekBrain.forceState(var1);
    }

    private void priv_bbhg(long var1) {
        if (this.barkAtStrangers.getValue()
            && !this.piesekBrain.isEngaged()
            && this.piesekBrain.getState() == PiesekBrain.PiesekState.FOLLOW
            && var1 >= this.longValue8) {
            this.longValue8 = var1 + 2000L;

            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (playerentity != mc.player
                    && playerentity.isAlive()
                    && !Client.get().friendManager().isFriend(playerentity.getName().getString())
                    && playerentity.getEntityPos().distanceTo(mc.player.getEntityPos()) < (double)this.strangerRadius.getValue().floatValue()
                    && this.random.nextInt(100) < 50) {
                    this.piesekBrain.aggroAt(playerentity);
                    return;
                }
            }
        }
    }

    private void priv_mhg() {
        PetBehavior petbehavior = this.priv_phg();
        if (petbehavior.consumeStrike() && petbehavior.getPrey() != null) {
            Vec3d vec3d = petbehavior.getAttachPoint();
            boolean flagx = this.dog();
            if (this.sounds.getValue() && this.random.nextInt(3) == 0) {
                if (flagx) {
                    HitSoundPlayer.playSound_wav("piesek/squeak", this.priv_khh() * 0.7F, 0.85F + this.random.nextFloat() * 0.3F);
                } else {
                    mc.world
                        .playSound(
                            mc.player,
                            BlockPos.ofFloored(vec3d),
                            SoundEvents.ENTITY_CAT_HISS,
                            SoundCategory.NEUTRAL,
                            this.priv_khh(),
                            0.9F + this.random.nextFloat() * 0.3F
                        );
                }
            }

            if (!flagx || this.particles.getValue("Blood")) {
                for (int i = 0; i < 3; i++) {
                    mc.particleManager
                        .addParticle(
                            flagx ? ParticleTypes.DAMAGE_INDICATOR : ParticleTypes.CRIT,
                            vec3d.x + (this.random.nextDouble() - 0.5) * 0.3,
                            vec3d.y + (this.random.nextDouble() - 0.5) * 0.25,
                            vec3d.z + (this.random.nextDouble() - 0.5) * 0.3,
                            (this.random.nextDouble() - 0.5) * 0.12,
                            0.06,
                            (this.random.nextDouble() - 0.5) * 0.12
                        );
                }
            }
        }
    }

    private void priv_zhh(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        var1.vertex(var2, var3, var4, var5)
            .color(1.0F, 1.0F, 1.0F, var8)
            .texture(var6, var7)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(15728880)
            .normal(0.0F, 0.0F, 1.0F);
    }

    private boolean priv_ghg() {
        return this.dog() && this.barkAtStrangers.getValue();
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_lhg();
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null
            && mc.world != null
            && this.priv_phg().isSpawned()
            && (!mc.options.getPerspective().isFirstPerson() || this.firstPerson.getValue())) {
            float f = var1.getTickDelta();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Vec3d vec3d1 = this.priv_phg().getPos(f);
            Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            MatrixStack matrixstack = var1.getMatrixStack();
            int i = this.priv_dhh(vec3d1);
            float f1 = (float)mc.player.age + f;
            matrixstack.push();
            matrixstack.translate(vec3d1.x - vec3d.x, vec3d1.y - vec3d.y, vec3d1.z - vec3d.z);
            if (this.dog()) {
                this.piesekModel.render(matrixstack, immediate, this.piesekBrain, f1, f, this.scale.getValue(), i);
            } else {
                this.catModel.render(matrixstack, immediate, this.catBehavior, f1, f, this.scale.getValue(), i);
            }

            matrixstack.pop();
            if (this.dog() && this.petBone != null) {
                this.priv_rhh(matrixstack, immediate, vec3d, f);
            }

            immediate.draw();
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            long i = System.currentTimeMillis();
            if (this.dog()) {
                if (this.petBone != null) {
                    this.petBone.update();
                    if (this.petBone.isDone()) {
                        this.petBone = null;
                    }
                }

                this.piesekBrain.tick();
                this.priv_nhg(i);
                this.priv_bbhg(i);
                this.priv_ahh(i);
                this.priv_thh(i);
            } else {
                this.catBehavior.tick();
                this.priv_yhg(i);
                this.priv_bhh(i);
                this.priv_chh(i);
            }

            this.priv_mhg();
        }
    }

    @Subscribe
    public void onDisplay(DisplayEvent var1) {
        if (this.showName.getValue() && mc.player != null && mc.world != null && this.priv_phg().isSpawned()) {
            Vec3d vec3d = this.priv_phg()
                .getPos(var1.getPartialTicks())
                .add(0.0, this.priv_whg() * (double)this.scale.getValue().floatValue() + 0.18, 0.0);
            Vec3d vec3d1 = MathUtil.worldSpaceToScreenSpace(vec3d);
            if (!(vec3d1.z <= 0.0) && !(vec3d1.z >= 1.0)) {
                Vec3d vec3d2 = mc.gameRenderer.getCamera().getCameraPos();
                if (!(vec3d2.distanceTo(vec3d) > 32.0)) {
                    String s = this.dog() ? this.dogName.getValue() : this.catName.getValue();
                    float f = FontRegistry.sf_regular.getWidth(s, 6.0F);
                    float f1 = (float)vec3d1.x;
                    float f2 = (float)vec3d1.y;
                    Draw.rect(f1 - f / 2.0F - 3.0F, f2 - 2.0F, f + 6.0F, 10.0F, ColorUtil.replAlpha(ColorUtil.background(), 90), 3.0F);
                    FontRegistry.sf_regular.drawCentered(s, f1, f2, 6.0F, ColorUtil.WHITE);
                }
            }
        }
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (this.bite.getValue()
            && mc.player != null
            && var1.getTarget() instanceof LivingEntity livingentity
            && livingentity.isAlive()
            && !(livingentity.distanceTo(mc.player) > this.biteRange.getValue())) {
            if (this.dog()) {
                this.petBone = null;
            }

            this.priv_phg().engage(livingentity);
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_lhg();
    }
}
