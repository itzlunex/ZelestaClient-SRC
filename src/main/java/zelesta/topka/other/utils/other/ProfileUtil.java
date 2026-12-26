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
    private static final Path CUSTOM_PICTURE_2 = PATH_2.resolve("discord.png");
    public static final Path CUSTOM_PICTURE = PATH_2.resolve("custom.png");
    private static final Path PATH_4 = PATH_2.resolve("avatar.properties");
    private static final Identifier DISCORD_AVATAR = Identifier.of("client", "profile/discord_avatar");
    private static final Identifier CUSTOM_AVATAR = Identifier.of("client", "profile/custom_avatar");
    private static ProfileUtil profileUtil;
    private String name = "Bonzo";
    private boolean discordAvatar;
    private boolean discordAvatar2;
    private ProfileUtil.Source source = ProfileUtil.Source.DISCORD;

    private ProfileUtil() {
    }

    public String name() {
        return this.name;
    }

    public static ProfileUtil get() {
        if (profileUtil == null) {
            profileUtil = new ProfileUtil();
            profileUtil.loadProfile();
        }

        return profileUtil;
    }

    public ProfileUtil.Source source() {
        return this.source;
    }

    public void setDiscordAvatar(BufferedImage discordAvatar) {
        GuiIcons.register(DISCORD_AVATAR, "client_discord_avatar", discordAvatar, this.discordAvatar);
        this.discordAvatar = true;
    }

    public Identifier avatarTexture() {
        if (this.source == ProfileUtil.Source.CUSTOM && this.discordAvatar2) {
            return CUSTOM_AVATAR;
        } else {
            return this.discordAvatar ? DISCORD_AVATAR : null;
        }
    }

    public void showCustomAvatar(BufferedImage discordAvatar) {
        GuiIcons.register(CUSTOM_AVATAR, "client_custom_avatar", discordAvatar, this.discordAvatar2);
        this.discordAvatar2 = true;
        this.source = ProfileUtil.Source.CUSTOM;
    }

    public boolean hasAvatar() {
        return this.avatarTexture() != null;
    }

    public void useDiscord() {
        this.source = ProfileUtil.Source.DISCORD;
        Thread.ofPlatform().daemon().name("zelesta-avatar-save").start(() -> saveChoice(ProfileUtil.Source.DISCORD));
    }

    public static void saveChoice(ProfileUtil.Source discord) {
        Properties properties = new Properties();
        properties.setProperty("source", discord == ProfileUtil.Source.CUSTOM ? "custom" : "discord");

        try {
            Files.createDirectories(PATH_2);
            Path path = PATH_2.resolve("avatar.properties.tmp");

            try (OutputStream outputStream = Files.newOutputStream(path)) {
                properties.store(outputStream, "Zelesta profile picture: discord or custom");
            }

            Files.move(path, PATH_4, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ioException) {
            PrintStream out = System.out;
            String s = String.valueOf(ioException);
            out.println("[zelesta] profile picture choice not saved: " + s);
        }
    }

    private static ProfileUtil.Source loadSource() {
        if (!Files.isRegularFile(PATH_4)) {
            return ProfileUtil.Source.DISCORD;
        } else {
            Properties properties = new Properties();

            try (InputStream input = Files.newInputStream(PATH_4)) {
                properties.load(input);
            } catch (IOException | IllegalArgumentException exception) {
                return ProfileUtil.Source.DISCORD;
            }

            return "custom".equals(properties.getProperty("source")) ? ProfileUtil.Source.CUSTOM : ProfileUtil.Source.DISCORD;
        }
    }

    private void loadProfile() {
        Properties properties = new Properties();
        if (Files.isRegularFile(PATH)) {
            try (InputStream input = Files.newInputStream(PATH)) {
                properties.loadFromXML(input);
            } catch (IOException ioException) {
                PrintStream out = System.out;
                String s1 = String.valueOf(ioException);
                out.println("[zelesta] account load failed: " + s1);
            }
        }

        MinecraftClient client = MinecraftClient.getInstance();
        String username = client.getSession() != null ? client.getSession().getUsername() : null;
        this.name = properties.getProperty("name", username != null && !username.isBlank() ? username : "Bonzo");
        if (client.getTextureManager() != null) {
            BufferedImage saved = CustomPictures.readSaved(CUSTOM_PICTURE_2);
            if (saved != null) {
                this.setDiscordAvatar(saved);
            }

            if (loadSource() == ProfileUtil.Source.CUSTOM) {
                BufferedImage saved2 = CustomPictures.readSaved(CUSTOM_PICTURE);
                if (saved2 != null) {
                    this.showCustomAvatar(saved2);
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
