package zelesta.topka.features.cosmetic.pat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.features.cosmetic.CosmeticResources;

@Environment(EnvType.CLIENT)
public final class PatHandRenderer {
    private static final Identifier IDENTIFIER = CosmeticResources.id("textures/cosmetic/pat/pat_hand.png");
    private static final int INT_VALUE = 16;
    private static final float FLOAT_VALUE = 0.2F;
    private static final float FLOAT_VALUE_2 = 0.0015F;
    private static final float[] FLOAT_VALUES = new float[]{0.0F, 1.0F, 1.0F, 0.0F};
    private final BufferAllocator bufferAllocator = new BufferAllocator(4096);
    private final float[] floatValues = new float[192];
    private final float[] floatValues2 = new float[16];
    private final float[] floatValues3 = new float[16];
    private final int[] intValues = new int[16];
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Mutable mutable = new Mutable();

    public void render(MatrixStack var1, float var2) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        PatManager patmanager = PatManager.INSTANCE;
        if (minecraftclient.world != null && PatHandState.isEnabled()) {
            patmanager.prune(minecraftclient.world, System.currentTimeMillis(), 240L);
            if (!patmanager.isEmpty()) {
                int i = this.priv_ebv(minecraftclient, patmanager, minecraftclient.gameRenderer.getCamera(), var2);
                if (i != 0) {
                    Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                    VertexConsumer vertexconsumer = immediate.getBuffer(RenderLayers.entityTranslucent(IDENTIFIER));
                    Entry entry = var1.peek();

                    for (int j = 0; j < i; j++) {
                        int k = j * 12;

                        for (int l = 0; l < 4; l++) {
                            int i1 = k + l * 3;
                            vertexconsumer.vertex(entry, this.floatValues[i1], this.floatValues[i1 + 1], this.floatValues[i1 + 2])
                                .color(-1)
                                .texture(l < 2 ? this.floatValues2[j] : this.floatValues3[j], FLOAT_VALUES[l])
                                .overlay(OverlayTexture.DEFAULT_UV)
                                .light(this.intValues[j])
                                .normal(entry, 0.0F, 1.0F, 0.0F);
                        }
                    }

                    immediate.draw();
                }
            }
        } else if (!patmanager.isEmpty()) {
            patmanager.clear();
        }
    }

    private void priv_ibv(int var1, float var2, float var3, float var4) {
        this.floatValues[var1] = var2;
        this.floatValues[var1 + 1] = var3;
        this.floatValues[var1 + 2] = var4;
    }

    private int priv_ebv(MinecraftClient var1, PatManager var2, Camera var3, float var4) {
        Quaternionf quaternionf = var3.getRotation();
        quaternionf.transform(1.0F, 0.0F, 0.0F, this.vector3f);
        quaternionf.transform(0.0F, 1.0F, 0.0F, this.vector3f2);
        Vec3d vec3d = var3.getCameraPos();
        float f = 0.425F;
        float f1 = this.vector3f.x * f;
        float f2 = this.vector3f.y * f;
        float f3 = this.vector3f.z * f;
        float f4 = this.vector3f2.x * f;
        float f5 = this.vector3f2.y * f;
        float f6 = this.vector3f2.z * f;
        long i = System.currentTimeMillis();
        int j = 0;

        for (PatManager.Pat patmanager$pat : var2.pats()) {
            if (j >= 16) {
                break;
            }

            LivingEntity livingentity = patmanager$pat.entity();
            if (!livingentity.isInvisible()) {
                float f7 = PatManager.eased(patmanager$pat.linear(i, 240L));
                float f8 = PatManager.squashOf(f7, 0.425F, patmanager$pat.height());
                Vec3d vec3d1 = livingentity.getLerpedPos(var4);
                double d0 = vec3d1.y + (double)(PatHandState.nameTagHeight(livingentity, var4) * f8) + 0.11F;
                float f9 = (float)(vec3d1.x - vec3d.x);
                float f10 = (float)(d0 - vec3d.y);
                float f11 = (float)(vec3d1.z - vec3d.z);
                int k = j * 12;
                this.priv_ibv(k, f9 - f1 + f4, f10 - f2 + f5, f11 - f3 + f6);
                this.priv_ibv(k + 3, f9 - f1 - f4, f10 - f2 - f5, f11 - f3 - f6);
                this.priv_ibv(k + 6, f9 + f1 - f4, f10 + f2 - f5, f11 + f3 - f6);
                this.priv_ibv(k + 9, f9 + f1 + f4, f10 + f2 + f5, f11 + f3 + f6);
                int l = PatManager.frameOf(f7);
                this.floatValues2[j] = (float)l * 0.2F + 0.0015F;
                this.floatValues3[j] = (float)(l + 1) * 0.2F - 0.0015F;
                this.mutable.set(vec3d1.x, d0, vec3d1.z);
                this.intValues[j] = WorldRenderer.getLightmapCoordinates(var1.world, this.mutable);
                j++;
            }
        }

        return j;
    }
}
