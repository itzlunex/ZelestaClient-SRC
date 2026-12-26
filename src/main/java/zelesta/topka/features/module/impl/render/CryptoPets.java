package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.render.BillboardPipeline;
import zelesta.topka.other.utils.render.ColorUtil;

@ModuleInfo(
    name = "Crypto Pets",
    desc = "Orbiting 3D coins",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class CryptoPets extends Module {
    private static final int INT_VALUE_103 = 1112818481;
    private static final int INT_VALUE_104 = 96;
    private static final Identifier IDENTIFIER = Identifier.of("client", "models/pets/bitcoin/mesh.bin");
    private static final Identifier SPARKLE = Identifier.of("client", "textures/particles/sparkle.png");
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/crypto_coin"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.TRIANGLES)
            .withCull(true)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withoutBlend()
            .build()
    );
    private static final List<CryptoPets.Data_le> LIST = List.of(
        createCoin("Bitcoin", "bitcoin", -552166),
        createCoin("Ethereum", "ethereum", -10322198),
        createCoin("Litecoin", "litecoin", -13345379),
        createCoin("Solana", "solana", -6732289)
    );
    private final BooleanSetting bitcoin = new BooleanSetting("Bitcoin", true);
    private final BooleanSetting ethereum = new BooleanSetting("Ethereum", true);
    private final BooleanSetting litecoin = new BooleanSetting("Litecoin", true);
    private final BooleanSetting solana = new BooleanSetting("Solana", true);
    public final MultiModeSetting coins = new MultiModeSetting(this, "Coins", this.bitcoin, this.ethereum, this.litecoin, this.solana);
    public final NumberSetting count = new NumberSetting(this, "Count", 4.0F, 1.0F, 12.0F, 1.0F);
    public final NumberSetting size = new NumberSetting(this, "Size", 1.15F, 0.4F, 2.4F, 0.05F);
    public final NumberSetting radius = new NumberSetting(this, "Radius", 1.25F, 0.6F, 3.0F, 0.05F);
    public final NumberSetting orbitSpeed = new NumberSetting(this, "Orbit speed", 1.0F, 0.0F, 3.0F, 0.05F);
    public final NumberSetting heightOffset = new NumberSetting(this, "Height", 1.05F, 0.2F, 2.5F, 0.05F);
    public final BooleanSetting sparkleTrail = new BooleanSetting(this, "Sparkle trail", true);
    public final BooleanSetting inFirstPerson = new BooleanSetting(this, "In first person", true);
    private final BufferAllocator bufferAllocator13 = new BufferAllocator(262144);
    private final List<CryptoPets.Inner_io> list13 = new ArrayList<>();
    private final Random random5 = new Random();
    private final Quaternionf quaternionf = new Quaternionf();
    private final Vector3f vector3f = new Vector3f();
    private float[] floatValues2;
    private int[] intValues2;
    private boolean flag127;
    private double doubleValue17;
    private long lastTime29 = System.nanoTime();
    private long lastTime30;

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        long now = System.currentTimeMillis();
        this.list13.removeIf(inner -> now - inner.born > 650L);

        for (CryptoPets.Inner_io inner : this.list13) {
            inner.pos = inner.pos.add(inner.vel);
            inner.vel = inner.vel.multiply(0.92).add(0.0, 0.002, 0.0);
        }
    }

    private boolean loadModel() {
        if (this.floatValues2 != null) {
            return true;
        } else if (this.flag127) {
            return false;
        } else {
            try {
                boolean flagx;
                try (
                    InputStream inputStream = mc.getResourceManager().getResourceOrThrow(IDENTIFIER).getInputStream();
                    DataInputStream dataInputStream = new DataInputStream(inputStream);
                ) {
                    if (dataInputStream.readInt() != 1112818481) {
                        throw new IOException("Invalid coin mesh header");
                    }

                    int i = dataInputStream.readInt();
                    if (i < 3 || i > 3072 || i % 3 != 0) {
                        throw new IOException("Invalid coin vertex count: " + i);
                    }

                    float[] afloat = new float[i * 5];
                    int[] aint = new int[i];

                    for (int j = 0; j < i; j++) {
                        for (int k = 0; k < 5; k++) {
                            float f = dataInputStream.readFloat();
                            if (!Float.isFinite(f)) {
                                throw new IOException("Non-finite coin mesh value");
                            }

                            afloat[j * 5 + k] = f;
                        }

                        aint[j] = dataInputStream.readInt();
                    }

                    this.floatValues2 = afloat;
                    this.intValues2 = aint;
                    flagx = true;
                }

                return flagx;
            } catch (Exception exception) {
                this.flag127 = true;
                return false;
            }
        }
    }

    private void resetState() {
        this.list13.clear();
        this.doubleValue17 = 0.0;
        this.lastTime29 = System.nanoTime();
    }

    private static CryptoPets.Data_le createCoin(String name, String folder, int sparkColor) {
        Identifier id = Identifier.of("client", "models/pets/" + folder + "/albedo.png");
        RenderLayer layer = RenderLayer.of(
            "crypto_coin_" + folder, RenderSetup.builder(RENDER_PIPELINE_2).texture("Sampler0", id).expectedBufferSize(65536).build()
        );
        return new CryptoPets.Data_le(name, folder, sparkColor, layer);
    }

    private List<CryptoPets.Data_le> enabledCoins() {
        ArrayList list = new ArrayList(4);
        if (this.bitcoin.getValue()) {
            list.add(LIST.get(0));
        }

        if (this.ethereum.getValue()) {
            list.add(LIST.get(1));
        }

        if (this.litecoin.getValue()) {
            list.add(LIST.get(2));
        }

        if (this.solana.getValue()) {
            list.add(LIST.get(3));
        }

        return list;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.resetState();
        this.flag127 = false;
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null && (!mc.options.getPerspective().isFirstPerson() || this.inFirstPerson.getValue())) {
            List enabledCoins = this.enabledCoins();
            if (!enabledCoins.isEmpty() && this.loadModel()) {
                long now = System.nanoTime();
                float clamped = MathHelper.clamp((float)(now - this.lastTime29) / 1.0E9F, 0.0F, 0.1F);
                this.lastTime29 = now;
                this.doubleValue17 = this.doubleValue17 + (double)(clamped * this.orbitSpeed.getValue()) * 1.15;
                float tickDelta = renderEvent.getTickDelta();
                double x = MathHelper.lerp((double)tickDelta, mc.player.lastRenderX, mc.player.getX());
                double y = MathHelper.lerp((double)tickDelta, mc.player.lastRenderY, mc.player.getY());
                double z = MathHelper.lerp((double)tickDelta, mc.player.lastRenderZ, mc.player.getZ());
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
                int count = Math.max(1, this.count.getValue().intValue());
                float radius = this.radius.getValue();
                float f3 = this.size.getValue() * 0.42F;
                double d3 = y + (double)this.heightOffset.getValue().floatValue();
                double d4 = (double)now / 1.0E9;
                long now2 = System.currentTimeMillis();
                boolean flagx = this.sparkleTrail.getValue() && now2 - this.lastTime30 > 45L;
                if (flagx) {
                    this.lastTime30 = now2;
                }

                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator13);
                int l = this.intValues2.length;

                for (int i1 = 0; i1 < count; i1++) {
                    CryptoPets.Data_le data = (CryptoPets.Data_le)enabledCoins.get(i1 % enabledCoins.size());
                    double d5 = (Math.PI * 2) * (double)i1 / (double)count;
                    double d6 = this.doubleValue17 + d5;
                    double d7 = Math.sin(d4 * 2.4 + d5 * 1.5) * 0.14;
                    double d8 = x + Math.cos(d6) * (double)radius;
                    double d9 = d3 + d7;
                    double d10 = z + Math.sin(d6) * (double)radius;
                    float f5 = (float)(d8 - cameraPos.x);
                    float f6 = (float)(d9 - cameraPos.y);
                    float f7 = (float)(d10 - cameraPos.z);
                    float f8 = (float)(d4 * 2.2 + d5);
                    float f9 = (float)(Math.sin(d4 * 1.3 + d5) * 0.22);
                    this.quaternionf.identity().rotateY(f8).rotateX(f9);
                    VertexConsumer buffer = consumers.getBuffer(data.layer());

                    for (int j1 = 0; j1 < l; j1++) {
                        int k1 = j1 * 5;
                        this.vector3f.set(this.floatValues2[k1] * f3, this.floatValues2[k1 + 1] * f3, this.floatValues2[k1 + 2] * f3);
                        this.quaternionf.transform(this.vector3f);
                        buffer.vertex(positionMatrix, f5 + this.vector3f.x, f6 + this.vector3f.y, f7 + this.vector3f.z)
                            .texture(this.floatValues2[k1 + 3], this.floatValues2[k1 + 4])
                            .color(this.intValues2[j1]);
                    }

                    if (flagx && this.list13.size() < 96 && this.random5.nextFloat() < 0.65F) {
                        this.list13
                            .add(
                                new CryptoPets.Inner_io(
                                    new Vec3d(
                                        d8 + (this.random5.nextDouble() - 0.5) * 0.18,
                                        d9 + (this.random5.nextDouble() - 0.5) * 0.18,
                                        d10 + (this.random5.nextDouble() - 0.5) * 0.18
                                    ),
                                    new Vec3d(
                                        (this.random5.nextDouble() - 0.5) * 0.015, this.random5.nextDouble() * 0.012, (this.random5.nextDouble() - 0.5) * 0.015
                                    ),
                                    now2,
                                    data.sparkColor(),
                                    0.11F + this.random5.nextFloat() * 0.09F
                                )
                            );
                    }
                }

                for (CryptoPets.Inner_io inner : this.list13) {
                    float f10 = (float)(now2 - inner.born) / 650.0F;
                    if (!(f10 >= 1.0F)) {
                        float f4 = 1.0F - f10;
                        int color = ColorUtil.replAlpha(inner.color, (int)(210.0F * f4 * f4));
                        BillboardPipeline.draw(
                            consumers,
                            positionMatrix,
                            SPARKLE,
                            mc.gameRenderer.getCamera(),
                            cameraPos,
                            inner.pos,
                            inner.scale * (0.4F + 0.6F * f4),
                            f10 * 140.0F,
                            color,
                            true
                        );
                    }
                }

                consumers.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        this.resetState();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_le(String name, String folder, int sparkColor, RenderLayer layer) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_io {
        public Vec3d pos;
        public Vec3d vel;
        public final long born;
        public final int color;
        public final float scale;

        public Inner_io(Vec3d pos, Vec3d vel, long born, int color, float scale) {
            this.pos = pos;
            this.vel = vel;
            this.born = born;
            this.color = color;
            this.scale = scale;
        }
    }
}
