package zelesta.topka.other.utils.other;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.render.CustomPictures;
import zelesta.topka.other.config.ConfigPaths;
import zelesta.topka.other.screen.clickgui.GuiIcons;

@Environment(EnvType.CLIENT)
public final class ProfileUtil {
    private static final Path PATH = ConfigPaths.ROOT.resolve("account.xml");
    private static final Path PATH_2 = ConfigPaths.ROOT.resolve("profile");
    private static final Path PATH_3 = PATH_2.resolve("discord.png");
    public static final Path CUSTOM_PICTURE = PATH_2.resolve("custom.png");
    private static final Path PATH_4 = PATH_2.resolve("avatar.properties");
    private static final Identifier IDENTIFIER = Identifier.of("client", "profile/discord_avatar");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "profile/custom_avatar");
    private static ProfileUtil profileUtil;
    private String name = "Bonzo";
    private boolean discordAvatar;
    private boolean flag;
    private ProfileUtil.Source source = ProfileUtil.Source.DISCORD;

    private ProfileUtil() {
    }

    public String name() {
        return this.name;
    }

    public static ProfileUtil get() {
        if (profileUtil == null) {
            profileUtil = new ProfileUtil();
            profileUtil.priv_dok();
        }

        return profileUtil;
    }

    public ProfileUtil.Source source() {
        return this.source;
    }

    public void setDiscordAvatar(BufferedImage var1) {
        GuiIcons.register(IDENTIFIER, "client_discord_avatar", var1, this.discordAvatar);
        this.discordAvatar = true;
    }

    public Identifier avatarTexture() {
        if (this.source == ProfileUtil.Source.CUSTOM && this.flag) {
            return IDENTIFIER_2;
        } else {
            return this.discordAvatar ? IDENTIFIER : null;
        }
    }

    public void showCustomAvatar(BufferedImage var1) {
        GuiIcons.register(IDENTIFIER_2, "client_custom_avatar", var1, this.flag);
        this.flag = true;
        this.source = ProfileUtil.Source.CUSTOM;
    }

    public boolean hasAvatar() {
        return this.avatarTexture() != null;
    }

    public void useDiscord() {
        this.source = ProfileUtil.Source.DISCORD;
        Thread.ofPlatform().daemon().name("zelesta-avatar-save").start(() -> saveChoice(ProfileUtil.Source.DISCORD));
    }

    public static void saveChoice(ProfileUtil.Source var0) {
        Properties properties = new Properties();
        properties.setProperty("source", var0 == ProfileUtil.Source.CUSTOM ? "custom" : "discord");

        try {
            Files.createDirectories(PATH_2);
            Path path = PATH_2.resolve("avatar.properties.tmp");

            try (OutputStream outputstream = Files.newOutputStream(path)) {
                properties.store(outputstream, "Zelesta profile picture: discord or custom");
            }

            Files.move(path, PATH_4, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException var8) {
            PrintStream printstream = System.out;
            String s = String.valueOf(var8);
            printstream.println("[zelesta] profile picture choice not saved: " + s);
        }
    }

    private static ProfileUtil.Source priv_qok() {
        if (!Files.isRegularFile(PATH_4)) {
            return ProfileUtil.Source.DISCORD;
        } else {
            Properties properties = new Properties();

            try (InputStream inputstream = Files.newInputStream(PATH_4)) {
                properties.load(inputstream);
            } catch (IOException | IllegalArgumentException var6) {
                return ProfileUtil.Source.DISCORD;
            }

            return "custom".equals(properties.getProperty("source")) ? ProfileUtil.Source.CUSTOM : ProfileUtil.Source.DISCORD;
        }
    }

    private void priv_dok() {
        Properties properties = new Properties();
        if (Files.isRegularFile(PATH)) {
            try (InputStream inputstream = Files.newInputStream(PATH)) {
                properties.loadFromXML(inputstream);
            } catch (IOException var8) {
                PrintStream printstream = System.out;
                String s1 = String.valueOf(var8);
                printstream.println("[zelesta] account load failed: " + s1);
            }
        }

        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        String s = minecraftclient.getSession() != null ? minecraftclient.getSession().getUsername() : null;
        this.name = properties.getProperty("name", s != null && !s.isBlank() ? s : "Bonzo");
        if (minecraftclient.getTextureManager() != null) {
            BufferedImage bufferedimage = CustomPictures.readSaved(PATH_3);
            if (bufferedimage != null) {
                this.setDiscordAvatar(bufferedimage);
            }

            if (priv_qok() == ProfileUtil.Source.CUSTOM) {
                BufferedImage bufferedimage1 = CustomPictures.readSaved(CUSTOM_PICTURE);
                if (bufferedimage1 != null) {
                    this.showCustomAvatar(bufferedimage1);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Source {
        DISCORD,
        CUSTOM;
    }
}
