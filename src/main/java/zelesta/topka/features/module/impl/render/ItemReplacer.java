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
    private static final float FLOAT_VALUE_85 = 32.0F;
    private final BufferAllocator bufferAllocator26 = new BufferAllocator(262144);
    private final Map<String, List<ItemReplacer.Data_ng>> map30 = new HashMap<>();
    private static final RenderPipeline RENDER_PIPELINE_17 = RenderPipelines.register(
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
        "client:weapon_triangles", RenderSetup.builder(RENDER_PIPELINE_17).expectedBufferSize(16384).build()
    );

    public static ItemReplacer get() {
        return Modules.get(ItemReplacer.class);
    }

    public void renderCustomWeapon(LivingEntity living, ItemStack stack, ItemDisplayContext itemDisplayContext, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var6) {
        if (mc.player != null && mc.world != null) {
            matrices.push();
            matrices.translate(this.offsetX.getValue(), this.offsetY.getValue(), this.offsetZ.getValue());
            float scale = this.scale.getValue();
            matrices.scale(scale, scale, scale);
            if (this.rotationX.getValue() != 0.0F) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(this.rotationX.getValue()));
            }

            if (this.rotationY.getValue() != 0.0F) {
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(this.rotationY.getValue()));
            }

            if (this.rotationZ.getValue() != 0.0F) {
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(this.rotationZ.getValue()));
            }

            if (this.spinAnimation.getValue()) {
                float f1 = (float)(System.currentTimeMillis() % 360000L) * 0.36F * this.spinSpeed.getValue();
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f1));
            }

            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator26);
            VertexConsumer buffer = consumers.getBuffer(WEAPON_TRIANGLES_LAYER);
            Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
            String s = this.weaponModel.getValue().toLowerCase().replace(" ", "_");
            List<ItemReplacer.Data_ng> model = this.loadModel(s);
            if (model != null && !model.isEmpty()) {
                for (ItemReplacer.Data_ng data : model) {
                    this.putBox(
                        buffer,
                        positionMatrix,
                        data.minX,
                        data.minY,
                        data.minZ,
                        data.maxX,
                        data.maxY,
                        data.maxZ,
                        data.color
                    );
                }
            } else {
                this.drawWeapon(buffer, positionMatrix, this.weaponModel.getValue());
            }

            consumers.draw();
            matrices.pop();
        }
    }

    public boolean shouldReplace(LivingEntity living, ItemStack stack) {
        if (!this.isEnabled() || stack == null || stack.isEmpty()) {
            return false;
        } else if (this.selfOnly.getValue() && living != mc.player) {
            return false;
        } else if (stack.isIn(ItemTags.SWORDS) && this.applyTo.get("Swords").getValue()) {
            return true;
        } else if (stack.isIn(ItemTags.AXES) && this.applyTo.get("Axes").getValue()) {
            return true;
        } else {
            return stack.isOf(Items.MACE) && this.applyTo.get("Maces").getValue()
                ? true
                : stack.isOf(Items.CROSSBOW) && this.applyTo.get("Crossbows").getValue();
        }
    }

    private List<ItemReplacer.Data_ng> loadModel(String text) {
        if (this.map30.containsKey(text)) {
            return this.map30.get(text);
        } else {
            Identifier id = Identifier.of("client", "zelesta/weapon_models/" + text + ".json");

            try {
                ArrayList list;
                try (InputStream input = MinecraftClient.getInstance().getResourceManager().open(id)) {
                    JsonObject reader = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
                    ArrayList list2 = new ArrayList();
                    if (reader.has("elements")) {
                        for (JsonElement jsonElement : reader.getAsJsonArray("elements")) {
                            if (jsonElement.isJsonObject()) {
                                JsonObject json = jsonElement.getAsJsonObject();
                                JsonArray from = json.getAsJsonArray("from");
                                JsonArray to = json.getAsJsonArray("to");
                                float minX = (from.get(0).getAsFloat() - 8.0F) / 16.0F;
                                float minY = (from.get(1).getAsFloat() - 8.0F) / 16.0F;
                                float minZ = (from.get(2).getAsFloat() - 8.0F) / 16.0F;
                                float maxX = (to.get(0).getAsFloat() - 8.0F) / 16.0F;
                                float maxY = (to.get(1).getAsFloat() - 8.0F) / 16.0F;
                                float maxZ = (to.get(2).getAsFloat() - 8.0F) / 16.0F;
                                int color = json.has("color") ? json.get("color").getAsInt() : -2236963;
                                list2.add(new ItemReplacer.Data_ng(minX, minY, minZ, maxX, maxY, maxZ, color));
                            }
                        }
                    }

                    this.map30.put(text, list2);
                    list = list2;
                }

                return list;
            } catch (Throwable throwable) {
                this.map30.put(text, null);
                return null;
            }
        }
    }

    private void putBox(VertexConsumer buffer, Matrix4f positionMatrix, float minX, float minY, float minZ, float minX2, float maxY, float minZ2, int color) {
        int i = color >> 16 & 0xFF;
        int j = color >> 8 & 0xFF;
        int k = color & 0xFF;
        int l = color >> 24 & 0xFF;
        if (l == 0) {
            l = 255;
        }

        this.putQuad(buffer, positionMatrix, minX, minY, minZ2, minX2, minY, minZ2, minX2, maxY, minZ2, minX, maxY, minZ2, i, j, k, l);
        this.putQuad(buffer, positionMatrix, minX2, minY, minZ, minX, minY, minZ, minX, maxY, minZ, minX2, maxY, minZ, i, j, k, l);
        this.putQuad(
            buffer,
            positionMatrix,
            minX,
            minY,
            minZ,
            minX,
            minY,
            minZ2,
            minX,
            maxY,
            minZ2,
            minX,
            maxY,
            minZ,
            (int)((float)i * 0.8F),
            (int)((float)j * 0.8F),
            (int)((float)k * 0.8F),
            l
        );
        this.putQuad(
            buffer,
            positionMatrix,
            minX2,
            minY,
            minZ2,
            minX2,
            minY,
            minZ,
            minX2,
            maxY,
            minZ,
            minX2,
            maxY,
            minZ2,
            (int)((float)i * 0.8F),
            (int)((float)j * 0.8F),
            (int)((float)k * 0.8F),
            l
        );
        this.putQuad(
            buffer,
            positionMatrix,
            minX,
            maxY,
            minZ,
            minX,
            maxY,
            minZ2,
            minX2,
            maxY,
            minZ2,
            minX2,
            maxY,
            minZ,
            (int)Math.min(255.0F, (float)i * 1.15F),
            (int)Math.min(255.0F, (float)j * 1.15F),
            (int)Math.min(255.0F, (float)k * 1.15F),
            l
        );
        this.putQuad(
            buffer,
            positionMatrix,
            minX,
            minY,
            minZ2,
            minX,
            minY,
            minZ,
            minX2,
            minY,
            minZ,
            minX2,
            minY,
            minZ2,
            (int)((float)i * 0.65F),
            (int)((float)j * 0.65F),
            (int)((float)k * 0.65F),
            l
        );
    }

    private void drawDagger(VertexConsumer buffer, Matrix4f positionMatrix) {
        this.putBox(buffer, positionMatrix, -0.02F, -0.24F, -0.02F, 0.02F, -0.04F, 0.02F, -14606047);
        this.putBox(buffer, positionMatrix, -0.035F, -0.28F, -0.035F, 0.035F, -0.24F, 0.035F, -5194043);
        this.putBox(buffer, positionMatrix, -0.08F, -0.04F, -0.03F, 0.08F, -0.02F, 0.03F, -12434878);
        this.putBox(buffer, positionMatrix, -0.035F, -0.02F, -0.012F, 0.035F, 0.38F, 0.012F, -1249295);
        this.putBox(buffer, positionMatrix, -0.02F, 0.38F, -0.008F, 0.02F, 0.46F, 0.008F, -1249295);
        this.putBox(buffer, positionMatrix, 0.035F, 0.02F, -0.01F, 0.055F, 0.18F, 0.01F, -3155748);
    }

    private void drawWeapon(VertexConsumer buffer, Matrix4f positionMatrix, String weaponModel) {
        switch (weaponModel) {
            case "Cyber Katana":
                this.drawCyberKatana(buffer, positionMatrix);
                break;
            case "Scythe":
                this.drawScythe(buffer, positionMatrix);
                break;
            case "Excalibur":
                this.drawExcalibur(buffer, positionMatrix);
                break;
            case "Warhammer":
                this.drawWarhammer(buffer, positionMatrix);
                break;
            case "Dagger":
                this.drawDagger(buffer, positionMatrix);
                break;
            default:
                this.drawDefaultWeapon(buffer, positionMatrix);
        }
    }

    private void drawExcalibur(VertexConsumer buffer, Matrix4f positionMatrix) {
        this.putBox(buffer, positionMatrix, -0.025F, -0.38F, -0.025F, 0.025F, -0.06F, 0.025F, -12703965);
        this.putBox(buffer, positionMatrix, -0.045F, -0.44F, -0.045F, 0.045F, -0.38F, 0.045F, -10496);
        this.putBox(buffer, positionMatrix, -0.22F, -0.06F, -0.04F, 0.22F, -0.02F, 0.04F, -10496);
        this.putBox(buffer, positionMatrix, -0.25F, -0.04F, -0.03F, -0.21F, 0.04F, 0.03F, -3365632);
        this.putBox(buffer, positionMatrix, 0.21F, -0.04F, -0.03F, 0.25F, 0.04F, 0.03F, -3365632);
        this.putBox(buffer, positionMatrix, -0.06F, -0.02F, -0.015F, 0.06F, 0.95F, 0.015F, -1182985);
        this.putBox(buffer, positionMatrix, -0.015F, -0.02F, -0.018F, 0.015F, 0.85F, 0.018F, -10496);
        this.putBox(buffer, positionMatrix, -0.04F, 0.95F, -0.01F, 0.04F, 1.05F, 0.01F, -1182985);
    }

    private void drawWarhammer(VertexConsumer buffer, Matrix4f positionMatrix) {
        this.putBox(buffer, positionMatrix, -0.03F, -0.6F, -0.03F, 0.03F, 0.75F, 0.03F, -13154481);
        this.putBox(buffer, positionMatrix, -0.04F, 0.5F, -0.04F, 0.04F, 0.56F, 0.04F, -3155748);
        this.putBox(buffer, positionMatrix, -0.16F, 0.6F, -0.16F, 0.16F, 0.88F, 0.16F, -12232092);
        this.putBox(buffer, positionMatrix, -0.18F, 0.62F, -0.18F, 0.18F, 0.86F, -0.16F, -7297874);
        this.putBox(buffer, positionMatrix, -0.18F, 0.62F, 0.16F, 0.18F, 0.86F, 0.18F, -7297874);
        this.putBox(buffer, positionMatrix, -0.04F, 0.7F, 0.16F, 0.04F, 0.78F, 0.45F, -13154481);
        this.putBox(buffer, positionMatrix, -0.02F, 0.72F, 0.45F, 0.02F, 0.76F, 0.55F, -3155748);
        this.putBox(buffer, positionMatrix, -0.03F, 0.88F, -0.03F, 0.03F, 1.02F, 0.03F, -3155748);
    }

    private void putTexturedVertex(
        VertexConsumer buffer, Matrix4f positionMatrix, float minX, float minY, float minZ, boolean var6, boolean var7, int var8, int var9, int var10, int var11
    ) {
        float f = (var6 ? minZ : minX) * 32.0F;
        float f1 = (var7 ? minZ : minY) * 32.0F;
        buffer.vertex(positionMatrix, minX, minY, minZ).color(var8, var9, var10, var11).texture(f, f1);
    }

    private void drawCyberKatana(VertexConsumer buffer, Matrix4f positionMatrix) {
        this.putBox(buffer, positionMatrix, -0.025F, -0.4F, -0.025F, 0.025F, -0.05F, 0.025F, -14937301);
        this.putBox(buffer, positionMatrix, -0.03F, -0.42F, -0.03F, 0.03F, -0.4F, 0.03F, -16718337);
        this.putBox(buffer, positionMatrix, -0.1F, -0.05F, -0.08F, 0.1F, -0.03F, 0.08F, -15658730);
        this.putBox(buffer, positionMatrix, -0.08F, -0.051F, -0.06F, 0.08F, -0.029F, 0.06F, -16718337);
        float minZ = 0.0F;

        for (int i = 0; i < 14; i++) {
            float minY = -0.03F + (float)i * 0.08F;
            float maxY = minY + 0.08F;
            float minZ2 = minZ;
            minZ += 0.005F * (float)i;
            this.putBox(buffer, positionMatrix, -0.012F, minY, minZ2, 0.012F, maxY, minZ + 0.06F, -2038292);
            this.putBox(buffer, positionMatrix, -0.006F, minY, minZ + 0.058F, 0.006F, maxY, minZ + 0.075F, -16718337);
        }
    }

    private void drawDefaultWeapon(VertexConsumer buffer, Matrix4f positionMatrix) {
        this.putBox(buffer, positionMatrix, -0.03F, -0.38F, -0.03F, 0.03F, -0.05F, 0.03F, -15007744);
        this.putBox(buffer, positionMatrix, -0.05F, -0.42F, -0.05F, 0.05F, -0.38F, 0.05F, -59580);
        this.putBox(buffer, positionMatrix, -0.18F, -0.05F, -0.05F, 0.18F, 0.0F, 0.05F, -14613500);
        this.putBox(buffer, positionMatrix, -0.06F, -0.06F, -0.06F, 0.06F, 0.02F, 0.06F, -59580);

        for (int i = 0; i < 11; i++) {
            float minY = (float)i * 0.08F;
            float maxY = minY + 0.08F;
            float f2 = i % 2 == 0 ? 0.025F : -0.01F;
            this.putBox(buffer, positionMatrix, -0.05F - f2, minY, -0.018F, 0.05F + f2, maxY, 0.018F, -15464434);
            this.putBox(buffer, positionMatrix, -0.06F - f2, minY, -0.008F, -0.05F - f2, maxY, 0.008F, -59580);
            this.putBox(buffer, positionMatrix, 0.05F + f2, minY, -0.008F, 0.06F + f2, maxY, 0.008F, -59580);
        }

        this.putBox(buffer, positionMatrix, -0.02F, 0.88F, -0.01F, 0.02F, 1.0F, 0.01F, -59580);
    }

    private void drawScythe(VertexConsumer buffer, Matrix4f positionMatrix) {
        this.putBox(buffer, positionMatrix, -0.03F, -0.7F, -0.03F, 0.03F, 0.8F, 0.03F, -14409688);
        this.putBox(buffer, positionMatrix, -0.035F, 0.1F, -0.035F, 0.035F, 0.15F, 0.035F, -6862849);
        this.putBox(buffer, positionMatrix, -0.035F, -0.2F, -0.035F, 0.035F, -0.15F, 0.035F, -6862849);
        this.putBox(buffer, positionMatrix, -0.05F, 0.75F, -0.05F, 0.05F, 0.85F, 0.05F, -15066590);
        float minX = 0.0F;
        float f1 = 0.0F;

        for (int i = 0; i < 12; i++) {
            float minX2 = minX;
            minX += 0.07F;
            float f3 = 0.85F - f1;
            f1 += 0.015F * (float)i;
            float f4 = 0.85F - f1;
            this.putBox(buffer, positionMatrix, minX2, Math.min(f3, f4), -0.02F, minX, Math.max(f3, f4) + 0.08F, 0.02F, -13752008);
            this.putBox(buffer, positionMatrix, minX2, Math.min(f3, f4) - 0.03F, -0.01F, minX, Math.min(f3, f4), 0.01F, -4177665);
        }

        this.putBox(buffer, positionMatrix, -0.15F, 0.76F, -0.02F, 0.0F, 0.82F, 0.02F, -5230354);
    }

    private void putQuad(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        float minX,
        float minY,
        float minZ,
        float minX2,
        float minY2,
        float minZ2,
        float minX3,
        float maxY,
        float minZ3,
        float minX4,
        float maxY2,
        float minZ4,
        int var15,
        int var16,
        int var17,
        int var18
    ) {
        boolean flag = minX == minX2 && minX2 == minX3;
        boolean flag1 = !flag && minY == minY2 && minY2 == maxY;
        this.putTexturedVertex(buffer, positionMatrix, minX, minY, minZ, flag, flag1, var15, var16, var17, var18);
        this.putTexturedVertex(buffer, positionMatrix, minX2, minY2, minZ2, flag, flag1, var15, var16, var17, var18);
        this.putTexturedVertex(buffer, positionMatrix, minX3, maxY, minZ3, flag, flag1, var15, var16, var17, var18);
        this.putTexturedVertex(buffer, positionMatrix, minX, minY, minZ, flag, flag1, var15, var16, var17, var18);
        this.putTexturedVertex(buffer, positionMatrix, minX3, maxY, minZ3, flag, flag1, var15, var16, var17, var18);
        this.putTexturedVertex(buffer, positionMatrix, minX4, maxY2, minZ4, flag, flag1, var15, var16, var17, var18);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.bufferAllocator26.clear();
        this.map30.clear();
    }

    @Override
    public void onDisable() {
        this.bufferAllocator26.clear();
        this.map30.clear();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_ng(float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int color) {
    }
}
