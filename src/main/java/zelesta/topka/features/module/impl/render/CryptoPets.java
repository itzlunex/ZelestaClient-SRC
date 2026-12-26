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
    private static final int INT_VALUE = 1112818481;
    private static final int INT_VALUE_2 = 96;
    private static final Identifier IDENTIFIER = Identifier.of("client", "models/pets/bitcoin/mesh.bin");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/particles/sparkle.png");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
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
        priv_jhr("Bitcoin", "bitcoin", -552166),
        priv_jhr("Ethereum", "ethereum", -10322198),
        priv_jhr("Litecoin", "litecoin", -13345379),
        priv_jhr("Solana", "solana", -6732289)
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
    private final BufferAllocator bufferAllocator = new BufferAllocator(262144);
    private final List<CryptoPets.Inner_io> list = new ArrayList<>();
    private final Random random = new Random();
    private final Quaternionf quaternionf = new Quaternionf();
    private final Vector3f vector3f = new Vector3f();
    private float[] floatValues;
    private int[] intValues;
    private boolean flag;
    private double doubleValue;
    private long longValue = System.nanoTime();
    private long longValue2;

    @Subscribe
    public void onTick(TickEvent var1) {
        long i = System.currentTimeMillis();
        this.list.removeIf(var2x -> i - var2x.born > 650L);

        for (CryptoPets.Inner_io cryptopets$inner_io : this.list) {
            cryptopets$inner_io.pos = cryptopets$inner_io.pos.add(cryptopets$inner_io.vel);
            cryptopets$inner_io.vel = cryptopets$inner_io.vel.multiply(0.92).add(0.0, 0.002, 0.0);
        }
    }

    private boolean priv_khr() {
        if (this.floatValues != null) {
            return true;
        } else if (this.flag) {
            return false;
        } else {
            try {
                boolean flagx;
                try (
                    InputStream inputstream = mc.getResourceManager().getResourceOrThrow(IDENTIFIER).getInputStream();
                    DataInputStream datainputstream = new DataInputStream(inputstream);
                ) {
                    if (datainputstream.readInt() != 1112818481) {
                        throw new IOException("Invalid coin mesh header");
                    }

                    int i = datainputstream.readInt();
                    if (i < 3 || i > 3072 || i % 3 != 0) {
                        throw new IOException("Invalid coin vertex count: " + i);
                    }

                    float[] afloat = new float[i * 5];
                    int[] aint = new int[i];

                    for (int j = 0; j < i; j++) {
                        for (int k = 0; k < 5; k++) {
                            float f = datainputstream.readFloat();
                            if (!Float.isFinite(f)) {
                                throw new IOException("Non-finite coin mesh value");
                            }

                            afloat[j * 5 + k] = f;
                        }

                        aint[j] = datainputstream.readInt();
                    }

                    this.floatValues = afloat;
                    this.intValues = aint;
                    flagx = true;
                }

                return flagx;
            } catch (Exception var14) {
                this.flag = true;
                return false;
            }
        }
    }

    private void priv_dhr() {
        this.list.clear();
        this.doubleValue = 0.0;
        this.longValue = System.nanoTime();
    }

    private static CryptoPets.Data_le priv_jhr(String var0, String var1, int var2) {
        Identifier identifier = Identifier.of("client", "models/pets/" + var1 + "/albedo.png");
        RenderLayer renderlayer = RenderLayer.of(
            "crypto_coin_" + var1, RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", identifier).expectedBufferSize(65536).build()
        );
        return new CryptoPets.Data_le(var0, var1, var2, renderlayer);
    }

    private List<CryptoPets.Data_le> priv_hhr() {
        ArrayList arraylist = new ArrayList(4);
        if (this.bitcoin.getValue()) {
            arraylist.add(LIST.get(0));
        }

        if (this.ethereum.getValue()) {
            arraylist.add(LIST.get(1));
        }

        if (this.litecoin.getValue()) {
            arraylist.add(LIST.get(2));
        }

        if (this.solana.getValue()) {
            arraylist.add(LIST.get(3));
        }

        return arraylist;
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_dhr();
        this.flag = false;
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null && (!mc.options.getPerspective().isFirstPerson() || this.inFirstPerson.getValue())) {
            List listx = this.priv_hhr();
            if (!listx.isEmpty() && this.priv_khr()) {
                long i = System.nanoTime();
                float f = MathHelper.clamp((float)(i - this.longValue) / 1.0E9F, 0.0F, 0.1F);
                this.longValue = i;
                this.doubleValue = this.doubleValue + (double)(f * this.orbitSpeed.getValue()) * 1.15;
                float f1 = var1.getTickDelta();
                double d0 = MathHelper.lerp((double)f1, mc.player.lastRenderX, mc.player.getX());
                double d1 = MathHelper.lerp((double)f1, mc.player.lastRenderY, mc.player.getY());
                double d2 = MathHelper.lerp((double)f1, mc.player.lastRenderZ, mc.player.getZ());
                Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
                Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
                int j = Math.max(1, this.count.getValue().intValue());
                float f2 = this.radius.getValue();
                float f3 = this.size.getValue() * 0.42F;
                double d3 = d1 + (double)this.heightOffset.getValue().floatValue();
                double d4 = (double)i / 1.0E9;
                long k = System.currentTimeMillis();
                boolean flagx = this.sparkleTrail.getValue() && k - this.longValue2 > 45L;
                if (flagx) {
                    this.longValue2 = k;
                }

                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                int l = this.intValues.length;

                for (int i1 = 0; i1 < j; i1++) {
                    CryptoPets.Data_le cryptopets$data_le = (CryptoPets.Data_le)listx.get(i1 % listx.size());
                    double d5 = (Math.PI * 2) * (double)i1 / (double)j;
                    double d6 = this.doubleValue + d5;
                    double d7 = Math.sin(d4 * 2.4 + d5 * 1.5) * 0.14;
                    double d8 = d0 + Math.cos(d6) * (double)f2;
                    double d9 = d3 + d7;
                    double d10 = d2 + Math.sin(d6) * (double)f2;
                    float f5 = (float)(d8 - vec3d.x);
                    float f6 = (float)(d9 - vec3d.y);
                    float f7 = (float)(d10 - vec3d.z);
                    float f8 = (float)(d4 * 2.2 + d5);
                    float f9 = (float)(Math.sin(d4 * 1.3 + d5) * 0.22);
                    this.quaternionf.identity().rotateY(f8).rotateX(f9);
                    VertexConsumer vertexconsumer = immediate.getBuffer(cryptopets$data_le.layer());

                    for (int j1 = 0; j1 < l; j1++) {
                        int k1 = j1 * 5;
                        this.vector3f.set(this.floatValues[k1] * f3, this.floatValues[k1 + 1] * f3, this.floatValues[k1 + 2] * f3);
                        this.quaternionf.transform(this.vector3f);
                        vertexconsumer.vertex(matrix4f, f5 + this.vector3f.x, f6 + this.vector3f.y, f7 + this.vector3f.z)
                            .texture(this.floatValues[k1 + 3], this.floatValues[k1 + 4])
                            .color(this.intValues[j1]);
                    }

                    if (flagx && this.list.size() < 96 && this.random.nextFloat() < 0.65F) {
                        this.list
                            .add(
                                new CryptoPets.Inner_io(
                                    new Vec3d(
                                        d8 + (this.random.nextDouble() - 0.5) * 0.18,
                                        d9 + (this.random.nextDouble() - 0.5) * 0.18,
                                        d10 + (this.random.nextDouble() - 0.5) * 0.18
                                    ),
                                    new Vec3d(
                                        (this.random.nextDouble() - 0.5) * 0.015, this.random.nextDouble() * 0.012, (this.random.nextDouble() - 0.5) * 0.015
                                    ),
                                    k,
                                    cryptopets$data_le.sparkColor(),
                                    0.11F + this.random.nextFloat() * 0.09F
                                )
                            );
                    }
                }

                for (CryptoPets.Inner_io cryptopets$inner_io : this.list) {
                    float f10 = (float)(k - cryptopets$inner_io.born) / 650.0F;
                    if (!(f10 >= 1.0F)) {
                        float f4 = 1.0F - f10;
                        int l1 = ColorUtil.replAlpha(cryptopets$inner_io.color, (int)(210.0F * f4 * f4));
                        BillboardPipeline.draw(
                            immediate,
                            matrix4f,
                            IDENTIFIER_2,
                            mc.gameRenderer.getCamera(),
                            vec3d,
                            cryptopets$inner_io.pos,
                            cryptopets$inner_io.scale * (0.4F + 0.6F * f4),
                            f10 * 140.0F,
                            l1,
                            true
                        );
                    }
                }

                immediate.draw();
            }
        }
    }

    @Override
    public void onDisable() {
        this.priv_dhr();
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

        public Inner_io(Vec3d var1, Vec3d var2, long var3, int var5, float var6) {
            this.pos = var1;
            this.vel = var2;
            this.born = var3;
            this.color = var5;
            this.scale = var6;
        }
    }
}
