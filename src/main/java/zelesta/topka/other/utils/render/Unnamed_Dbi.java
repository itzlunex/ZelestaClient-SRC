package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

@Environment(EnvType.CLIENT)
public final class Unnamed_Dbi extends NativeImageBackedTexture {
    public Unnamed_Dbi(Supplier<String> supplier, NativeImage image) {
        super(supplier, image);
        this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
    }
}
