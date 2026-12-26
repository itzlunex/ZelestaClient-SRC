package zelesta.topka.other.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

@Environment(EnvType.CLIENT)
public class ImageTexture extends NativeImageBackedTexture {
    public ImageTexture(String text, NativeImage nativeImage) {
        super(() -> "zelesta " + text, nativeImage);
        this.upload();
    }

    public ImageTexture(String text, int var2, int var3) {
        super(() -> "zelesta " + text, var2, var3, true);
        this.upload();
    }

    public ImageTexture filter(boolean var1, boolean var2) {
        FilterMode filterMode = var1 ? FilterMode.LINEAR : FilterMode.NEAREST;
        AddressMode addressMode = var2 ? AddressMode.REPEAT : AddressMode.CLAMP_TO_EDGE;
        this.sampler = RenderSystem.getSamplerCache().get(addressMode, addressMode, filterMode, filterMode, false);
        return this;
    }

    public NativeImage image() {
        NativeImage image = this.getImage();
        if (image == null) {
            throw new IllegalStateException("Texture is closed");
        } else {
            return image;
        }
    }

    public GpuTextureView getGlTextureView() {
        if (super.getGlTextureView() == null && this.getImage() != null) {
            this.upload();
        }

        return super.getGlTextureView();
    }
}
