package zelesta.topka.features.cosmetic;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import zelesta.topka.features.cosmetic.geo.GeoBone;
import zelesta.topka.features.cosmetic.geo.GeoModel;
import zelesta.topka.features.cosmetic.geo.GeoParser;
import zelesta.topka.features.cosmetic.hats.HeadFit;

@Environment(EnvType.CLIENT)
public final class SkinCosmetic implements CosmeticItem {
    private static final String[] TEXTS = new String[]{"Head", "Body", "LeftArm", "RightArm", "LeftLeg", "RightLeg"};
    private static final String[] TEXTS_2 = new String[]{"head", "Body", "LeftArm", "RightArm", "LeftLeg", "RightLeg"};
    public static final List<SkinCosmetic> ALL = List.of(
        new SkinCosmetic("akita_neru", "Akita Neru", TEXTS),
        new SkinCosmetic("android", "Android", TEXTS),
        new SkinCosmetic("aria", "Aria", TEXTS_2),
        new SkinCosmetic("baron", "Baron Bunny", TEXTS),
        new SkinCosmetic("beardie", "Beardie", new String[]{"Head", "Body", "Left Arm", "Right Arm", "Left Leg", "Right Leg"}),
        new SkinCosmetic("cotton", "Cotton", TEXTS_2),
        new SkinCosmetic("elise", "Elise", new String[]{"head", "body", "l_arm", "r_arm", "l_leg", "r_leg"}),
        new SkinCosmetic("goldenglow", "Goldenglow", new String[]{"FHead", "Body", "LeftArm", "RightArm", "LeftLeg", "RightLeg"}),
        new SkinCosmetic("kaltsit", "Kal'tsit", TEXTS),
        new SkinCosmetic("mikie", "Mikie", TEXTS_2),
        new SkinCosmetic("miku", "Miku", TEXTS),
        new SkinCosmetic("mothi", "Mothi", new String[]{"head", "Body", "LeftArm", "RightArm", "Leftleg", "Rightleg"}),
        new SkinCosmetic("mothli", "Mothli", new String[]{"head", "body", "LeftArm", "RightArm", "LeftLeg", "RightLeg"}),
        new SkinCosmetic("peter", "Peter", TEXTS),
        new SkinCosmetic("repo", "Repo", new String[]{"head", "body", "leftarm", "rightarm", "leftleg", "rightleg"}),
        new SkinCosmetic("turbo_granny", "Turbo Granny", TEXTS),
        new SkinCosmetic("goose", "Untitled Goose", new String[]{"head", "gorso", "leftwing", "rightwing", "chknlegleft", "chknlegright"}),
        new SkinCosmetic("wheelchair", "Wheelchair", TEXTS)
    );
    private final String key;
    private final String displayName;
    private final String[] texts;
    public final Identifier texture;
    private GeoModel geoModel;
    private GeoBone headBone;
    private HeadFit headFit;
    private SkinClips clips;
    private SkinPartFilter skinPartFilter;
    private boolean flag;

    @Override
    public CosmeticSlot slot() {
        return CosmeticSlot.SKINS;
    }

    private SkinCosmetic(String var1, String var2, String[] var3) {
        this.key = var1;
        this.displayName = var2;
        this.texts = var3;
        this.texture = CosmeticResources.id("textures/cosmetic/skins/" + var1 + ".png");
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public String displayName() {
        return this.displayName;
    }

    public static float[][] captureLimbs(PlayerEntityModel var0) {
        return new float[][]{
            priv_dbx(var0.head),
            priv_dbx(var0.body),
            priv_dbx(var0.leftArm),
            priv_dbx(var0.rightArm),
            priv_dbx(var0.leftLeg),
            priv_dbx(var0.rightLeg)
        };
    }

    public GeoModel model() {
        if (this.geoModel == null && !this.flag) {
            try {
                this.geoModel = GeoParser.parse(CosmeticResources.read("cosmetic/skins/" + this.key + ".geo.json"));
                String s = "cosmetic/skins/" + this.key + ".anim.json";
                this.clips = CosmeticResources.exists(s) ? SkinClips.parse(CosmeticResources.read(s)) : null;
                this.skinPartFilter = SkinPartFilter.applies(this.geoModel) ? new SkinPartFilter() : null;
                this.headBone = this.geoModel.bone(this.texts[0]);
                this.headFit = this.headBone == null ? null : HeadFit.of(this.headBone);
            } catch (RuntimeException var2) {
                this.flag = true;
                CosmeticResources.LOGGER.warn("Failed to load skin {}", this.key, var2);
            }
        }

        return this.geoModel;
    }

    public SkinClips clips() {
        return this.clips;
    }

    private static float[] priv_dbx(ModelPart var0) {
        return new float[]{var0.pitch, var0.yaw, var0.roll};
    }

    public void pose(GeoModel var1, float[][] var2, SkinPose var3, AbstractClientPlayerEntity var4) {
        var1.resetToBasePose();
        if (var2 != null) {
            for (int i = 0; i < this.texts.length; i++) {
                GeoBone geobone = var1.bone(this.texts[i]);
                if (geobone != null) {
                    float[] afloat = var1.basePose(geobone);
                    geobone.rotX = afloat[0] - var2[i][0];
                    geobone.rotY = afloat[1] - var2[i][1];
                    geobone.rotZ = afloat[2] + var2[i][2];
                }
            }
        }

        if (this.clips != null) {
            var3.apply(var1, this.clips, var4);
        }

        if (this.skinPartFilter != null && var4 != null) {
            this.skinPartFilter.apply(var1, var4);
        }
    }

    public GeoBone headBone() {
        return this.headBone;
    }

    public HeadFit headFit() {
        return this.headFit;
    }
}
