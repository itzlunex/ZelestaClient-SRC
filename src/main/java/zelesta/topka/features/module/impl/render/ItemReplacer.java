package zelesta.topka.features.module.impl.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Item Replacer",
    category = Category.RENDER,
    desc = "Custom 3D weapons"
)
@Environment(EnvType.CLIENT)
public class ItemReplacer extends Module {
    public final MultiModeSetting applyTo = new MultiModeSetting(
        this,
        "Apply to",
        BooleanSetting.of("Swords", true),
        BooleanSetting.of("Axes", true),
        BooleanSetting.of("Maces", true),
        BooleanSetting.of("Crossbows", false)
    );
    public final BooleanSetting selfOnly = new BooleanSetting(this, "Self only", true);
    public final ModeSetting weaponModel = new ModeSetting(this, "Weapon model", "Cyber Katana", "Scythe", "Excalibur", "Warhammer", "Dagger", "Demon Blade");
    public final NumberSetting scale = new NumberSetting(this, "Scale", 1.0F, 0.4F, 2.5F, 0.05F);
    public final NumberSetting offsetX = new NumberSetting(this, "Offset X", 0.0F, -1.0F, 1.0F, 0.05F);
    public final NumberSetting offsetY = new NumberSetting(this, "Offset Y", 0.0F, -1.0F, 1.0F, 0.05F);
    public final NumberSetting offsetZ = new NumberSetting(this, "Offset Z", 0.0F, -1.0F, 1.0F, 0.05F);
    public final NumberSetting rotationX = new NumberSetting(this, "Rotation X", 0.0F, -180.0F, 180.0F, 5.0F);
    public final NumberSetting rotationY = new NumberSetting(this, "Rotation Y", 0.0F, -180.0F, 180.0F, 5.0F);
    public final NumberSetting rotationZ = new NumberSetting(this, "Rotation Z", 0.0F, -180.0F, 180.0F, 5.0F);
    public final BooleanSetting spinAnimation = new BooleanSetting(this, "Spin animation", false);
    public final NumberSetting spinSpeed = new NumberSetting(this, "Spin speed", 1.5F, 0.5F, 5.0F, 0.1F).setVisible(() -> this.spinAnimation.getValue());
    private static final float FLOAT_VALUE = 32.0F;
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);
    private final Map<String, List<ItemReplacer.Data_ng>> map = new HashMap<>();
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/weapon_triangles"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    public static final RenderLayer WEAPON_TRIANGLES_LAYER = RenderLayer.of(
        "client:weapon_triangles", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(16384).build()
    );

    public static ItemReplacer get() {
        return Modules.get(ItemReplacer.class);
    }

    public void renderCustomWeapon(LivingEntity var1, ItemStack var2, ItemDisplayContext var3, MatrixStack var4, OrderedRenderCommandQueue var5, int var6) {
        if (mc.player != null && mc.world != null) {
            var4.push();
            var4.translate(this.offsetX.getValue(), this.offsetY.getValue(), this.offsetZ.getValue());
            float f = this.scale.getValue();
            var4.scale(f, f, f);
            if (this.rotationX.getValue() != 0.0F) {
                var4.multiply(RotationAxis.POSITIVE_X.rotationDegrees(this.rotationX.getValue()));
            }

            if (this.rotationY.getValue() != 0.0F) {
                var4.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(this.rotationY.getValue()));
            }

            if (this.rotationZ.getValue() != 0.0F) {
                var4.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(this.rotationZ.getValue()));
            }

            if (this.spinAnimation.getValue()) {
                float f1 = (float)(System.currentTimeMillis() % 360000L) * 0.36F * this.spinSpeed.getValue();
                var4.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f1));
            }

            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(WEAPON_TRIANGLES_LAYER);
            Matrix4f matrix4f = var4.peek().getPositionMatrix();
            String s = this.weaponModel.getValue().toLowerCase().replace(" ", "_");
            List<ItemReplacer.Data_ng> list = this.priv_liq(s);
            if (list != null && !list.isEmpty()) {
                for (ItemReplacer.Data_ng itemreplacer$data_ng : list) {
                    this.priv_fiq(
                        vertexconsumer,
                        matrix4f,
                        itemreplacer$data_ng.minX,
                        itemreplacer$data_ng.minY,
                        itemreplacer$data_ng.minZ,
                        itemreplacer$data_ng.maxX,
                        itemreplacer$data_ng.maxY,
                        itemreplacer$data_ng.maxZ,
                        itemreplacer$data_ng.color
                    );
                }
            } else {
                this.priv_xiq(vertexconsumer, matrix4f, this.weaponModel.getValue());
            }

            immediate.draw();
            var4.pop();
        }
    }

    public boolean shouldReplace(LivingEntity var1, ItemStack var2) {
        if (!this.isEnabled() || var2 == null || var2.isEmpty()) {
            return false;
        } else if (this.selfOnly.getValue() && var1 != mc.player) {
            return false;
        } else if (var2.isIn(ItemTags.SWORDS) && this.applyTo.get("Swords").getValue()) {
            return true;
        } else if (var2.isIn(ItemTags.AXES) && this.applyTo.get("Axes").getValue()) {
            return true;
        } else {
            return var2.isOf(Items.MACE) && this.applyTo.get("Maces").getValue()
                ? true
                : var2.isOf(Items.CROSSBOW) && this.applyTo.get("Crossbows").getValue();
        }
    }

    private List<ItemReplacer.Data_ng> priv_liq(String var1) {
        if (this.map.containsKey(var1)) {
            return this.map.get(var1);
        } else {
            Identifier identifier = Identifier.of("client", "zelesta/weapon_models/" + var1 + ".json");

            try {
                ArrayList arraylist1;
                try (InputStream inputstream = MinecraftClient.getInstance().getResourceManager().open(identifier)) {
                    JsonObject jsonobject = JsonParser.parseReader(new InputStreamReader(inputstream, StandardCharsets.UTF_8)).getAsJsonObject();
                    ArrayList arraylist = new ArrayList();
                    if (jsonobject.has("elements")) {
                        for (JsonElement jsonelement : jsonobject.getAsJsonArray("elements")) {
                            if (jsonelement.isJsonObject()) {
                                JsonObject jsonobject1 = jsonelement.getAsJsonObject();
                                JsonArray jsonarray = jsonobject1.getAsJsonArray("from");
                                JsonArray jsonarray1 = jsonobject1.getAsJsonArray("to");
                                float f = (jsonarray.get(0).getAsFloat() - 8.0F) / 16.0F;
                                float f1 = (jsonarray.get(1).getAsFloat() - 8.0F) / 16.0F;
                                float f2 = (jsonarray.get(2).getAsFloat() - 8.0F) / 16.0F;
                                float f3 = (jsonarray1.get(0).getAsFloat() - 8.0F) / 16.0F;
                                float f4 = (jsonarray1.get(1).getAsFloat() - 8.0F) / 16.0F;
                                float f5 = (jsonarray1.get(2).getAsFloat() - 8.0F) / 16.0F;
                                int i = jsonobject1.has("color") ? jsonobject1.get("color").getAsInt() : -2236963;
                                arraylist.add(new ItemReplacer.Data_ng(f, f1, f2, f3, f4, f5, i));
                            }
                        }
                    }

                    this.map.put(var1, arraylist);
                    arraylist1 = arraylist;
                }

                return arraylist1;
            } catch (Throwable var21) {
                this.map.put(var1, null);
                return null;
            }
        }
    }

    private void priv_fiq(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        int i = var9 >> 16 & 0xFF;
        int j = var9 >> 8 & 0xFF;
        int k = var9 & 0xFF;
        int l = var9 >> 24 & 0xFF;
        if (l == 0) {
            l = 255;
        }

        this.priv_piq(var1, var2, var3, var4, var8, var6, var4, var8, var6, var7, var8, var3, var7, var8, i, j, k, l);
        this.priv_piq(var1, var2, var6, var4, var5, var3, var4, var5, var3, var7, var5, var6, var7, var5, i, j, k, l);
        this.priv_piq(
            var1,
            var2,
            var3,
            var4,
            var5,
            var3,
            var4,
            var8,
            var3,
            var7,
            var8,
            var3,
            var7,
            var5,
            (int)((float)i * 0.8F),
            (int)((float)j * 0.8F),
            (int)((float)k * 0.8F),
            l
        );
        this.priv_piq(
            var1,
            var2,
            var6,
            var4,
            var8,
            var6,
            var4,
            var5,
            var6,
            var7,
            var5,
            var6,
            var7,
            var8,
            (int)((float)i * 0.8F),
            (int)((float)j * 0.8F),
            (int)((float)k * 0.8F),
            l
        );
        this.priv_piq(
            var1,
            var2,
            var3,
            var7,
            var5,
            var3,
            var7,
            var8,
            var6,
            var7,
            var8,
            var6,
            var7,
            var5,
            (int)Math.min(255.0F, (float)i * 1.15F),
            (int)Math.min(255.0F, (float)j * 1.15F),
            (int)Math.min(255.0F, (float)k * 1.15F),
            l
        );
        this.priv_piq(
            var1,
            var2,
            var3,
            var4,
            var8,
            var3,
            var4,
            var5,
            var6,
            var4,
            var5,
            var6,
            var4,
            var8,
            (int)((float)i * 0.65F),
            (int)((float)j * 0.65F),
            (int)((float)k * 0.65F),
            l
        );
    }

    private void priv_oiq(VertexConsumer var1, Matrix4f var2) {
        this.priv_fiq(var1, var2, -0.02F, -0.24F, -0.02F, 0.02F, -0.04F, 0.02F, -14606047);
        this.priv_fiq(var1, var2, -0.035F, -0.28F, -0.035F, 0.035F, -0.24F, 0.035F, -5194043);
        this.priv_fiq(var1, var2, -0.08F, -0.04F, -0.03F, 0.08F, -0.02F, 0.03F, -12434878);
        this.priv_fiq(var1, var2, -0.035F, -0.02F, -0.012F, 0.035F, 0.38F, 0.012F, -1249295);
        this.priv_fiq(var1, var2, -0.02F, 0.38F, -0.008F, 0.02F, 0.46F, 0.008F, -1249295);
        this.priv_fiq(var1, var2, 0.035F, 0.02F, -0.01F, 0.055F, 0.18F, 0.01F, -3155748);
    }

    private void priv_xiq(VertexConsumer var1, Matrix4f var2, String var3) {
        switch (var3) {
            case "Cyber Katana":
                this.priv_eiq(var1, var2);
                break;
            case "Scythe":
                this.priv_iiq(var1, var2);
                break;
            case "Excalibur":
                this.priv_uiq(var1, var2);
                break;
            case "Warhammer":
                this.priv_viq(var1, var2);
                break;
            case "Dagger":
                this.priv_oiq(var1, var2);
                break;
            default:
                this.priv_giq(var1, var2);
        }
    }

    private void priv_uiq(VertexConsumer var1, Matrix4f var2) {
        this.priv_fiq(var1, var2, -0.025F, -0.38F, -0.025F, 0.025F, -0.06F, 0.025F, -12703965);
        this.priv_fiq(var1, var2, -0.045F, -0.44F, -0.045F, 0.045F, -0.38F, 0.045F, -10496);
        this.priv_fiq(var1, var2, -0.22F, -0.06F, -0.04F, 0.22F, -0.02F, 0.04F, -10496);
        this.priv_fiq(var1, var2, -0.25F, -0.04F, -0.03F, -0.21F, 0.04F, 0.03F, -3365632);
        this.priv_fiq(var1, var2, 0.21F, -0.04F, -0.03F, 0.25F, 0.04F, 0.03F, -3365632);
        this.priv_fiq(var1, var2, -0.06F, -0.02F, -0.015F, 0.06F, 0.95F, 0.015F, -1182985);
        this.priv_fiq(var1, var2, -0.015F, -0.02F, -0.018F, 0.015F, 0.85F, 0.018F, -10496);
        this.priv_fiq(var1, var2, -0.04F, 0.95F, -0.01F, 0.04F, 1.05F, 0.01F, -1182985);
    }

    private void priv_viq(VertexConsumer var1, Matrix4f var2) {
        this.priv_fiq(var1, var2, -0.03F, -0.6F, -0.03F, 0.03F, 0.75F, 0.03F, -13154481);
        this.priv_fiq(var1, var2, -0.04F, 0.5F, -0.04F, 0.04F, 0.56F, 0.04F, -3155748);
        this.priv_fiq(var1, var2, -0.16F, 0.6F, -0.16F, 0.16F, 0.88F, 0.16F, -12232092);
        this.priv_fiq(var1, var2, -0.18F, 0.62F, -0.18F, 0.18F, 0.86F, -0.16F, -7297874);
        this.priv_fiq(var1, var2, -0.18F, 0.62F, 0.16F, 0.18F, 0.86F, 0.18F, -7297874);
        this.priv_fiq(var1, var2, -0.04F, 0.7F, 0.16F, 0.04F, 0.78F, 0.45F, -13154481);
        this.priv_fiq(var1, var2, -0.02F, 0.72F, 0.45F, 0.02F, 0.76F, 0.55F, -3155748);
        this.priv_fiq(var1, var2, -0.03F, 0.88F, -0.03F, 0.03F, 1.02F, 0.03F, -3155748);
    }

    private void priv_wiq(
        VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, boolean var6, boolean var7, int var8, int var9, int var10, int var11
    ) {
        float f = (var6 ? var5 : var3) * 32.0F;
        float f1 = (var7 ? var5 : var4) * 32.0F;
        var1.vertex(var2, var3, var4, var5).color(var8, var9, var10, var11).texture(f, f1);
    }

    private void priv_eiq(VertexConsumer var1, Matrix4f var2) {
        this.priv_fiq(var1, var2, -0.025F, -0.4F, -0.025F, 0.025F, -0.05F, 0.025F, -14937301);
        this.priv_fiq(var1, var2, -0.03F, -0.42F, -0.03F, 0.03F, -0.4F, 0.03F, -16718337);
        this.priv_fiq(var1, var2, -0.1F, -0.05F, -0.08F, 0.1F, -0.03F, 0.08F, -15658730);
        this.priv_fiq(var1, var2, -0.08F, -0.051F, -0.06F, 0.08F, -0.029F, 0.06F, -16718337);
        float f = 0.0F;

        for (int i = 0; i < 14; i++) {
            float f1 = -0.03F + (float)i * 0.08F;
            float f2 = f1 + 0.08F;
            float f3 = f;
            f += 0.005F * (float)i;
            this.priv_fiq(var1, var2, -0.012F, f1, f3, 0.012F, f2, f + 0.06F, -2038292);
            this.priv_fiq(var1, var2, -0.006F, f1, f + 0.058F, 0.006F, f2, f + 0.075F, -16718337);
        }
    }

    private void priv_giq(VertexConsumer var1, Matrix4f var2) {
        this.priv_fiq(var1, var2, -0.03F, -0.38F, -0.03F, 0.03F, -0.05F, 0.03F, -15007744);
        this.priv_fiq(var1, var2, -0.05F, -0.42F, -0.05F, 0.05F, -0.38F, 0.05F, -59580);
        this.priv_fiq(var1, var2, -0.18F, -0.05F, -0.05F, 0.18F, 0.0F, 0.05F, -14613500);
        this.priv_fiq(var1, var2, -0.06F, -0.06F, -0.06F, 0.06F, 0.02F, 0.06F, -59580);

        for (int i = 0; i < 11; i++) {
            float f = (float)i * 0.08F;
            float f1 = f + 0.08F;
            float f2 = i % 2 == 0 ? 0.025F : -0.01F;
            this.priv_fiq(var1, var2, -0.05F - f2, f, -0.018F, 0.05F + f2, f1, 0.018F, -15464434);
            this.priv_fiq(var1, var2, -0.06F - f2, f, -0.008F, -0.05F - f2, f1, 0.008F, -59580);
            this.priv_fiq(var1, var2, 0.05F + f2, f, -0.008F, 0.06F + f2, f1, 0.008F, -59580);
        }

        this.priv_fiq(var1, var2, -0.02F, 0.88F, -0.01F, 0.02F, 1.0F, 0.01F, -59580);
    }

    private void priv_iiq(VertexConsumer var1, Matrix4f var2) {
        this.priv_fiq(var1, var2, -0.03F, -0.7F, -0.03F, 0.03F, 0.8F, 0.03F, -14409688);
        this.priv_fiq(var1, var2, -0.035F, 0.1F, -0.035F, 0.035F, 0.15F, 0.035F, -6862849);
        this.priv_fiq(var1, var2, -0.035F, -0.2F, -0.035F, 0.035F, -0.15F, 0.035F, -6862849);
        this.priv_fiq(var1, var2, -0.05F, 0.75F, -0.05F, 0.05F, 0.85F, 0.05F, -15066590);
        float f = 0.0F;
        float f1 = 0.0F;

        for (int i = 0; i < 12; i++) {
            float f2 = f;
            f += 0.07F;
            float f3 = 0.85F - f1;
            f1 += 0.015F * (float)i;
            float f4 = 0.85F - f1;
            this.priv_fiq(var1, var2, f2, Math.min(f3, f4), -0.02F, f, Math.max(f3, f4) + 0.08F, 0.02F, -13752008);
            this.priv_fiq(var1, var2, f2, Math.min(f3, f4) - 0.03F, -0.01F, f, Math.min(f3, f4), 0.01F, -4177665);
        }

        this.priv_fiq(var1, var2, -0.15F, 0.76F, -0.02F, 0.0F, 0.82F, 0.02F, -5230354);
    }

    private void priv_piq(
        VertexConsumer var1,
        Matrix4f var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        int var15,
        int var16,
        int var17,
        int var18
    ) {
        boolean flag = var3 == var6 && var6 == var9;
        boolean flag1 = !flag && var4 == var7 && var7 == var10;
        this.priv_wiq(var1, var2, var3, var4, var5, flag, flag1, var15, var16, var17, var18);
        this.priv_wiq(var1, var2, var6, var7, var8, flag, flag1, var15, var16, var17, var18);
        this.priv_wiq(var1, var2, var9, var10, var11, flag, flag1, var15, var16, var17, var18);
        this.priv_wiq(var1, var2, var3, var4, var5, flag, flag1, var15, var16, var17, var18);
        this.priv_wiq(var1, var2, var9, var10, var11, flag, flag1, var15, var16, var17, var18);
        this.priv_wiq(var1, var2, var12, var13, var14, flag, flag1, var15, var16, var17, var18);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.bufferAllocator.clear();
        this.map.clear();
    }

    @Override
    public void onDisable() {
        this.bufferAllocator.clear();
        this.map.clear();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ng(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int color) {
    }
}
