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

    public static Identifier skin(String name) {
        return skinTexture(name, online(name));
    }

    public static void draw(String name, PlayerListEntry playerListEntry, float x, float y, float width, float radius, float a) {
        draw(skinTexture(name, playerListEntry), x, y, width, radius, a);
    }

    public static void draw(String name, float x, float y, float width, float radius, float a) {
        draw(skin(name), x, y, width, radius, a);
    }

    public static void draw(Identifier playerSkin, float x, float y, float width, float halfWidth, float a) {
        int color = ScrollBar.tint(-1, a);
        Draw.texture(playerSkin, x, y, width, width, 0.125F, 0.125F, 0.25F, 0.25F, color, 1.0F, halfWidth, FilterMode.NEAREST);
        Draw.texture(playerSkin, x, y, width, width, 0.625F, 0.125F, 0.75F, 0.25F, color, 1.0F, halfWidth, FilterMode.NEAREST);
    }

    public static PlayerListEntry online(String name) {
        ClientPlayNetworkHandler networkHandler = MinecraftClient.getInstance().getNetworkHandler();
        if (networkHandler == null) {
            return null;
        } else {
            PlayerListEntry playerListEntry = networkHandler.getPlayerListEntry(name);
            if (playerListEntry != null) {
                return playerListEntry;
            } else {
                for (PlayerListEntry playerListEntry2 : networkHandler.getPlayerList()) {
                    if (name.equalsIgnoreCase(playerListEntry2.getProfile().name())) {
                        return playerListEntry2;
                    }
                }

                return null;
            }
        }
    }

    private static Identifier skinTexture(String text, PlayerListEntry playerListEntry) {
        return playerListEntry != null ? playerListEntry.getSkinTextures().body().texturePath() : DefaultSkinHelper.getSkinTextures(Uuids.getOfflinePlayerUuid(text)).body().texturePath();
    }
}
