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
    public ImageTexture(String var1, NativeImage var2) {
        super(() -> "zelesta " + var1, var2);
        this.upload();
    }

    public ImageTexture(String var1, int var2, int var3) {
        super(() -> "zelesta " + var1, var2, var3, true);
        this.upload();
    }

    public ImageTexture filter(boolean var1, boolean var2) {
        FilterMode filtermode = var1 ? FilterMode.LINEAR : FilterMode.NEAREST;
        AddressMode addressmode = var2 ? AddressMode.REPEAT : AddressMode.CLAMP_TO_EDGE;
        this.sampler = RenderSystem.getSamplerCache().get(addressmode, addressmode, filtermode, filtermode, false);
        return this;
    }

    public NativeImage image() {
        NativeImage nativeimage = this.getImage();
        if (nativeimage == null) {
            throw new IllegalStateException("Texture is closed");
        } else {
            return nativeimage;
        }
    }

    public GpuTextureView getGlTextureView() {
        if (super.getGlTextureView() == null && this.getImage() != null) {
            this.upload();
        }

        return super.getGlTextureView();
    }
}
