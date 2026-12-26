package zelesta.topka.other.screen.clickgui;

import com.mojang.blaze3d.textures.FilterMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Uuids;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import zelesta.topka.other.utils.render.Draw;

@Environment(EnvType.CLIENT)
public final class SkinPreview {
    private SkinPreview() {
    }

    public static Identifier skin(String var0) {
        return priv_eqm(var0, online(var0));
    }

    public static void draw(String var0, PlayerListEntry var1, float var2, float var3, float var4, float var5, float var6) {
        draw(priv_eqm(var0, var1), var2, var3, var4, var5, var6);
    }

    public static void draw(String var0, float var1, float var2, float var3, float var4, float var5) {
        draw(skin(var0), var1, var2, var3, var4, var5);
    }

    public static void draw(Identifier var0, float var1, float var2, float var3, float var4, float var5) {
        int i = ScrollBar.tint(-1, var5);
        Draw.texture(var0, var1, var2, var3, var3, 0.125F, 0.125F, 0.25F, 0.25F, i, 1.0F, var4, FilterMode.NEAREST);
        Draw.texture(var0, var1, var2, var3, var3, 0.625F, 0.125F, 0.75F, 0.25F, i, 1.0F, var4, FilterMode.NEAREST);
    }

    public static PlayerListEntry online(String var0) {
        ClientPlayNetworkHandler clientplaynetworkhandler = MinecraftClient.getInstance().getNetworkHandler();
        if (clientplaynetworkhandler == null) {
            return null;
        } else {
            PlayerListEntry playerlistentry = clientplaynetworkhandler.getPlayerListEntry(var0);
            if (playerlistentry != null) {
                return playerlistentry;
            } else {
                for (PlayerListEntry playerlistentry1 : clientplaynetworkhandler.getPlayerList()) {
                    if (var0.equalsIgnoreCase(playerlistentry1.getProfile().name())) {
                        return playerlistentry1;
                    }
                }

                return null;
            }
        }
    }

    private static Identifier priv_eqm(String var0, PlayerListEntry var1) {
        return var1 != null ? var1.getSkinTextures().body().texturePath() : DefaultSkinHelper.getSkinTextures(Uuids.getOfflinePlayerUuid(var0)).body().texturePath();
    }
}
