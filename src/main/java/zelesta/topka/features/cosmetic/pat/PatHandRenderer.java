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

    public void render(MatrixStack matrixStack, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        PatManager patManager = PatManager.INSTANCE;
        if (client.world != null && PatHandState.isEnabled()) {
            patManager.prune(client.world, System.currentTimeMillis(), 240L);
            if (!patManager.isEmpty()) {
                int vertices = this.buildVertices(client, patManager, client.gameRenderer.getCamera(), tickDelta);
                if (vertices != 0) {
                    Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator);
                    VertexConsumer buffer = consumers.getBuffer(RenderLayers.entityTranslucent(IDENTIFIER));
                    Entry entry = matrixStack.peek();

                    for (int j = 0; j < vertices; j++) {
                        int k = j * 12;

                        for (int l = 0; l < 4; l++) {
                            int i1 = k + l * 3;
                            buffer.vertex(entry, this.floatValues[i1], this.floatValues[i1 + 1], this.floatValues[i1 + 2])
                                .color(-1)
                                .texture(l < 2 ? this.floatValues2[j] : this.floatValues3[j], FLOAT_VALUES[l])
                                .overlay(OverlayTexture.DEFAULT_UV)
                                .light(this.intValues[j])
                                .normal(entry, 0.0F, 1.0F, 0.0F);
                        }
                    }

                    consumers.draw();
                }
            }
        } else if (!patManager.isEmpty()) {
            patManager.clear();
        }
    }

    private void putPosition(int var1, float var2, float var3, float var4) {
        this.floatValues[var1] = var2;
        this.floatValues[var1 + 1] = var3;
        this.floatValues[var1 + 2] = var4;
    }

    private int buildVertices(MinecraftClient client, PatManager patManager, Camera camera, float tickDelta) {
        Quaternionf rotation = camera.getRotation();
        rotation.transform(1.0F, 0.0F, 0.0F, this.vector3f);
        rotation.transform(0.0F, 1.0F, 0.0F, this.vector3f2);
        Vec3d cameraPos = camera.getCameraPos();
        float f = 0.425F;
        float f1 = this.vector3f.x * f;
        float f2 = this.vector3f.y * f;
        float f3 = this.vector3f.z * f;
        float f4 = this.vector3f2.x * f;
        float f5 = this.vector3f2.y * f;
        float f6 = this.vector3f2.z * f;
        long now = System.currentTimeMillis();
        int j = 0;

        for (PatManager.Pat pat : patManager.pats()) {
            if (j >= 16) {
                break;
            }

            LivingEntity entity = pat.entity();
            if (!entity.isInvisible()) {
                float f7 = PatManager.eased(pat.linear(now, 240L));
                float f8 = PatManager.squashOf(f7, 0.425F, pat.height());
                Vec3d lerpedPos = entity.getLerpedPos(tickDelta);
                double d0 = lerpedPos.y + (double)(PatHandState.nameTagHeight(entity, tickDelta) * f8) + 0.11F;
                float deltaX = (float)(lerpedPos.x - cameraPos.x);
                float f10 = (float)(d0 - cameraPos.y);
                float deltaZ = (float)(lerpedPos.z - cameraPos.z);
                int k = j * 12;
                this.putPosition(k, deltaX - f1 + f4, f10 - f2 + f5, deltaZ - f3 + f6);
                this.putPosition(k + 3, deltaX - f1 - f4, f10 - f2 - f5, deltaZ - f3 - f6);
                this.putPosition(k + 6, deltaX + f1 - f4, f10 + f2 - f5, deltaZ + f3 - f6);
                this.putPosition(k + 9, deltaX + f1 + f4, f10 + f2 + f5, deltaZ + f3 + f6);
                int l = PatManager.frameOf(f7);
                this.floatValues2[j] = (float)l * 0.2F + 0.0015F;
                this.floatValues3[j] = (float)(l + 1) * 0.2F - 0.0015F;
                this.mutable.set(lerpedPos.x, d0, lerpedPos.z);
                this.intValues[j] = WorldRenderer.getLightmapCoordinates(client.world, this.mutable);
                j++;
            }
        }

        return j;
    }
}
