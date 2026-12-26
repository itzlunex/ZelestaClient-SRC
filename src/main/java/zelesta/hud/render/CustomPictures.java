package zelesta.hud.render;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.jcodec.api.FrameGrab;
import org.jcodec.api.JCodecException;
import org.jcodec.common.io.FileChannelWrapper;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.model.Picture;
import org.jcodec.common.model.Size;
import org.jcodec.scale.AWTUtil;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import zelesta.topka.other.utils.other.ProfileUtil;

@Environment(EnvType.CLIENT)
public final class CustomPictures {
    public static final int SIZE = 256;
    private static final long LONG_VALUE = 20971520L;
    private static final long LONG_VALUE_2 = 1073741824L;
    private static final long LONG_VALUE_3 = 4194304L;
    private static final int INT_VALUE = 8192;
    private static final int INT_VALUE_2 = 4096;
    private static final long LONG_VALUE_4 = 15L;
    private static final String[] TEXTS = new String[]{"*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp", "*.mp4"};
    private static final AtomicBoolean ATOMIC_BOOLEAN = new AtomicBoolean();

    private CustomPictures() {
    }

    public static BufferedImage read(Path var0) throws IOException {
        if (!Files.isRegularFile(var0, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Pick a picture file.");
        } else {
            long i = Files.size(var0);
            CustomPictures.Mode_ct custompictures$mode_ct = priv_ooj(var0);
            if (custompictures$mode_ct == CustomPictures.Mode_ct.VIDEO) {
                if (i > 1073741824L) {
                    throw new IOException("The video is larger than 1 GB.");
                } else {
                    return priv_foj(var0);
                }
            } else if (i > 20971520L) {
                throw new IOException("The picture is larger than 20 MB.");
            } else {
                BufferedImage bufferedimage;
                try (InputStream inputstream = Files.newInputStream(var0)) {
                    bufferedimage = priv_goj(inputstream);
                }

                return bufferedimage;
            }
        }
    }

    public static void pick(Consumer<String> var0) {
        if (ATOMIC_BOOLEAN.compareAndSet(false, true)) {
            Thread.ofPlatform().daemon().name("zelesta-avatar-pick").start(() -> {
                try {
                    String s = priv_voj();
                    if (s == null || s.isBlank()) {
                        return;
                    }

                    BufferedImage bufferedimage = priv_poj(read(Path.of(s)));
                    priv_loj(bufferedimage);
                    MinecraftClient.getInstance().execute(() -> ProfileUtil.get().showCustomAvatar(bufferedimage));
                } catch (IOException var7) {
                    priv_uoj(var0, var7.getMessage());
                    return;
                } catch (RuntimeException | OutOfMemoryError var8) {
                    priv_uoj(var0, "This file could not be read as a picture.");
                    return;
                } finally {
                    ATOMIC_BOOLEAN.set(false);
                }
            });
        }
    }

    public static boolean busy() {
        return ATOMIC_BOOLEAN.get();
    }

    private static BufferedImage priv_goj(InputStream var0) throws IOException {
        BufferedImage bufferedimage1;
        try (ImageInputStream imageinputstream = ImageIO.createImageInputStream(var0)) {
            if (imageinputstream == null) {
                throw new IOException("The picture could not be read.");
            }

            Iterator iterator = ImageIO.getImageReaders(imageinputstream);
            if (!iterator.hasNext()) {
                throw new IOException("Only PNG, JPG, GIF, BMP or MP4 files work.");
            }

            ImageReader imagereader = (ImageReader)iterator.next();

            try {
                imagereader.setInput(imageinputstream, true, true);
                int i = imagereader.getWidth(0);
                int j = imagereader.getHeight(0);
                if (i <= 0 || j <= 0 || i > 8192 || j > 8192) {
                    throw new IOException("The picture is larger than 8192 px.");
                }

                BufferedImage bufferedimage = imagereader.read(0);
                if (bufferedimage == null) {
                    throw new IOException("The picture could not be read.");
                }

                bufferedimage1 = bufferedimage;
            } finally {
                imagereader.dispose();
            }
        }

        return bufferedimage1;
    }

    private static BufferedImage priv_woj(BufferedImage var0, int var1) {
        BufferedImage bufferedimage = new BufferedImage(var1, var1, 2);
        Graphics2D graphics2d = bufferedimage.createGraphics();
        graphics2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2d.drawImage(var0, 0, 0, var1, var1, null);
        graphics2d.dispose();
        return bufferedimage;
    }

    private static CustomPictures.Mode_ct priv_ooj(Path var0) throws IOException {
        byte[] abyte = new byte[12];

        int i;
        try (InputStream inputstream = Files.newInputStream(var0)) {
            i = inputstream.readNBytes(abyte, 0, abyte.length);
        }

        if (i >= 8 && abyte[0] == -119 && abyte[1] == 80 && abyte[2] == 78 && abyte[3] == 71) {
            return CustomPictures.Mode_ct.IMAGE;
        } else if (i >= 3 && abyte[0] == -1 && abyte[1] == -40 && abyte[2] == -1) {
            return CustomPictures.Mode_ct.IMAGE;
        } else if (i >= 6 && abyte[0] == 71 && abyte[1] == 73 && abyte[2] == 70 && abyte[3] == 56) {
            return CustomPictures.Mode_ct.IMAGE;
        } else if (i >= 2 && abyte[0] == 66 && abyte[1] == 77) {
            return CustomPictures.Mode_ct.IMAGE;
        } else if (i >= 12 && abyte[4] == 102 && abyte[5] == 116 && abyte[6] == 121 && abyte[7] == 112) {
            return CustomPictures.Mode_ct.VIDEO;
        } else {
            throw new IOException("Only PNG, JPG, GIF, BMP or MP4 files work.");
        }
    }

    private static void priv_loj(BufferedImage var0) throws IOException {
        Path path = ProfileUtil.CUSTOM_PICTURE.getParent();
        Files.createDirectories(path);
        Path path1 = path.resolve("custom.png.tmp");
        if (!ImageIO.write(var0, "png", path1.toFile())) {
            throw new IOException("The picture could not be saved.");
        } else {
            Files.move(path1, ProfileUtil.CUSTOM_PICTURE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            ProfileUtil.saveChoice(ProfileUtil.Source.CUSTOM);
        }
    }

    private static BufferedImage priv_poj(BufferedImage var0) {
        int i = Math.min(var0.getWidth(), var0.getHeight());

        BufferedImage bufferedimage;
        for (bufferedimage = var0.getSubimage((var0.getWidth() - i) / 2, (var0.getHeight() - i) / 2, i, i);
            i / 2 >= 256;
            bufferedimage = priv_woj(bufferedimage, i)
        ) {
            i /= 2;
        }

        return priv_woj(bufferedimage, 256);
    }

    private static String priv_voj() {
        MemoryStack memorystack = MemoryStack.stackPush();

        String s1;
        try {
            PointerBuffer pointerbuffer = memorystack.mallocPointer(TEXTS.length);

            for (String s : TEXTS) {
                pointerbuffer.put(memorystack.UTF8(s));
            }

            pointerbuffer.flip();
            s1 = TinyFileDialogs.tinyfd_openFileDialog("Choose a profile picture", null, pointerbuffer, "Pictures and MP4 videos", false);
        } catch (Throwable var8) {
            if (memorystack != null) {
                try {
                    memorystack.close();
                } catch (Throwable var7) {
                    var8.addSuppressed(var7);
                }
            }

            throw var8;
        }

        if (memorystack != null) {
            memorystack.close();
        }

        return s1;
    }

    private static void priv_uoj(Consumer<String> var0, String var1) {
        System.out.println("[zelesta] custom profile picture: " + var1);
        MinecraftClient.getInstance().execute(() -> var0.accept(var1));
    }

    public static BufferedImage readSaved(Path var0) {
        try {
            if (Files.isRegularFile(var0, LinkOption.NOFOLLOW_LINKS) && Files.size(var0) <= 4194304L) {
                BufferedImage bufferedimage1;
                try (InputStream inputstream = Files.newInputStream(var0)) {
                    BufferedImage bufferedimage = priv_goj(inputstream);
                    bufferedimage1 = bufferedimage.getWidth() <= 512 && bufferedimage.getHeight() <= 512 ? bufferedimage : priv_poj(bufferedimage);
                }

                return bufferedimage1;
            } else {
                return null;
            }
        } catch (IOException | RuntimeException var7) {
            PrintStream printstream = System.out;
            String s = String.valueOf(var7);
            printstream.println("[zelesta] saved profile picture unreadable: " + s);
            return null;
        }
    }

    private static BufferedImage priv_foj(Path var0) throws IOException {
        CompletableFuture completablefuture = CompletableFuture.supplyAsync(() -> {
            try {
                FileChannelWrapper filechannelwrapper = NIOUtils.readableChannel(var0.toFile());

                BufferedImage bufferedimage;
                try {
                    FrameGrab framegrab = FrameGrab.createFrameGrab(filechannelwrapper);
                    Size size = framegrab.getMediaInfo().getDim();
                    if (size.getWidth() <= 0 || size.getHeight() <= 0 || size.getWidth() > 4096 || size.getHeight() > 4096) {
                        throw new IllegalStateException("The video is larger than 4096 px.");
                    }

                    Picture picture = framegrab.getNativeFrame();
                    if (picture == null) {
                        throw new IllegalStateException("The video has no frames.");
                    }

                    bufferedimage = AWTUtil.toBufferedImage(picture);
                } catch (Throwable var7) {
                    if (filechannelwrapper != null) {
                        try {
                            filechannelwrapper.close();
                        } catch (Throwable var6x) {
                            var7.addSuppressed(var6x);
                        }
                    }

                    throw var7;
                }

                if (filechannelwrapper != null) {
                    filechannelwrapper.close();
                }

                return bufferedimage;
            } catch (IOException | JCodecException var8) {
                throw new IllegalStateException("This video could not be read. Try an H.264 MP4 or a picture.", var8);
            }
        }, var0x -> Thread.ofPlatform().daemon().name("zelesta-avatar-video").start(var0x));

        try {
            return (BufferedImage)completablefuture.get(15L, TimeUnit.SECONDS);
        } catch (TimeoutException var4) {
            completablefuture.cancel(true);
            throw new IOException("The video took too long to read.");
        } catch (InterruptedException var5) {
            Thread.currentThread().interrupt();
            throw new IOException("Cancelled.");
        } catch (ExecutionException var6) {
            Throwable throwable = var6.getCause();
            if (throwable instanceof IllegalStateException && throwable.getMessage() != null) {
                throw new IOException(throwable.getMessage());
            } else {
                throw new IOException("This video could not be read. Try an H.264 MP4 or a picture.");
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Mode_ct {
        IMAGE,
        VIDEO;
    }
}
