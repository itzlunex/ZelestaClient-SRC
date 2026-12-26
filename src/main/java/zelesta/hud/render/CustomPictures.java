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

    public static BufferedImage read(Path file) throws IOException {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Pick a picture file.");
        } else {
            long i = Files.size(file);
            CustomPictures.Mode_ct mode = detectImageFormat(file);
            if (mode == CustomPictures.Mode_ct.VIDEO) {
                if (i > 1073741824L) {
                    throw new IOException("The video is larger than 1 GB.");
                } else {
                    return readVideoFrame(file);
                }
            } else if (i > 20971520L) {
                throw new IOException("The picture is larger than 20 MB.");
            } else {
                BufferedImage image;
                try (InputStream input = Files.newInputStream(file)) {
                    image = readImage(input);
                }

                return image;
            }
        }
    }

    public static void pick(Consumer<String> consumer) {
        if (ATOMIC_BOOLEAN.compareAndSet(false, true)) {
            Thread.ofPlatform().daemon().name("zelesta-avatar-pick").start(() -> {
                try {
                    String pictureFile = choosePictureFile();
                    if (pictureFile == null || pictureFile.isBlank()) {
                        return;
                    }

                    BufferedImage saved = cropToSquare(read(Path.of(pictureFile)));
                    savePicture(saved);
                    MinecraftClient.getInstance().execute(() -> ProfileUtil.get().showCustomAvatar(saved));
                } catch (IOException ioException) {
                    reportFailure(consumer, ioException.getMessage());
                    return;
                } catch (RuntimeException | OutOfMemoryError throwable) {
                    reportFailure(consumer, "This file could not be read as a picture.");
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

    private static BufferedImage readImage(InputStream input) throws IOException {
        BufferedImage image;
        try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(input)) {
            if (imageInputStream == null) {
                throw new IOException("The picture could not be read.");
            }

            Iterator imageReaders = ImageIO.getImageReaders(imageInputStream);
            if (!imageReaders.hasNext()) {
                throw new IOException("Only PNG, JPG, GIF, BMP or MP4 files work.");
            }

            ImageReader imageReader = (ImageReader)imageReaders.next();

            try {
                imageReader.setInput(imageInputStream, true, true);
                int width = imageReader.getWidth(0);
                int height = imageReader.getHeight(0);
                if (width <= 0 || height <= 0 || width > 8192 || height > 8192) {
                    throw new IOException("The picture is larger than 8192 px.");
                }

                BufferedImage image2 = imageReader.read(0);
                if (image2 == null) {
                    throw new IOException("The picture could not be read.");
                }

                image = image2;
            } finally {
                imageReader.dispose();
            }
        }

        return image;
    }

    private static BufferedImage cropToCircle(BufferedImage subimage, int var1) {
        BufferedImage image = new BufferedImage(var1, var1, 2);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.drawImage(subimage, 0, 0, var1, var1, null);
        graphics.dispose();
        return image;
    }

    private static CustomPictures.Mode_ct detectImageFormat(Path file) throws IOException {
        byte[] abyte = new byte[12];

        int nBytes;
        try (InputStream input = Files.newInputStream(file)) {
            nBytes = input.readNBytes(abyte, 0, abyte.length);
        }

        if (nBytes >= 8 && abyte[0] == -119 && abyte[1] == 80 && abyte[2] == 78 && abyte[3] == 71) {
            return CustomPictures.Mode_ct.IMAGE;
        } else if (nBytes >= 3 && abyte[0] == -1 && abyte[1] == -40 && abyte[2] == -1) {
            return CustomPictures.Mode_ct.IMAGE;
        } else if (nBytes >= 6 && abyte[0] == 71 && abyte[1] == 73 && abyte[2] == 70 && abyte[3] == 56) {
            return CustomPictures.Mode_ct.IMAGE;
        } else if (nBytes >= 2 && abyte[0] == 66 && abyte[1] == 77) {
            return CustomPictures.Mode_ct.IMAGE;
        } else if (nBytes >= 12 && abyte[4] == 102 && abyte[5] == 116 && abyte[6] == 121 && abyte[7] == 112) {
            return CustomPictures.Mode_ct.VIDEO;
        } else {
            throw new IOException("Only PNG, JPG, GIF, BMP or MP4 files work.");
        }
    }

    private static void savePicture(BufferedImage discordAvatar) throws IOException {
        Path parent = ProfileUtil.CUSTOM_PICTURE.getParent();
        Files.createDirectories(parent);
        Path path = parent.resolve("custom.png.tmp");
        if (!ImageIO.write(discordAvatar, "png", path.toFile())) {
            throw new IOException("The picture could not be saved.");
        } else {
            Files.move(path, ProfileUtil.CUSTOM_PICTURE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            ProfileUtil.saveChoice(ProfileUtil.Source.CUSTOM);
        }
    }

    private static BufferedImage cropToSquare(BufferedImage image) {
        int i = Math.min(image.getWidth(), image.getHeight());

        BufferedImage subimage;
        for (subimage = image.getSubimage((image.getWidth() - i) / 2, (image.getHeight() - i) / 2, i, i);
            i / 2 >= 256;
            subimage = cropToCircle(subimage, i)
        ) {
            i /= 2;
        }

        return cropToCircle(subimage, 256);
    }

    private static String choosePictureFile() {
        MemoryStack memoryStack = MemoryStack.stackPush();

        String s1;
        try {
            PointerBuffer pointerBuffer = memoryStack.mallocPointer(TEXTS.length);

            for (String text : TEXTS) {
                pointerBuffer.put(memoryStack.UTF8(text));
            }

            pointerBuffer.flip();
            s1 = TinyFileDialogs.tinyfd_openFileDialog("Choose a profile picture", null, pointerBuffer, "Pictures and MP4 videos", false);
        } catch (Throwable throwable) {
            if (memoryStack != null) {
                try {
                    memoryStack.close();
                } catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
            }

            throw throwable;
        }

        if (memoryStack != null) {
            memoryStack.close();
        }

        return s1;
    }

    private static void reportFailure(Consumer<String> consumer, String message) {
        System.out.println("[zelesta] custom profile picture: " + message);
        MinecraftClient.getInstance().execute(() -> consumer.accept(message));
    }

    public static BufferedImage readSaved(Path customPicture) {
        try {
            if (Files.isRegularFile(customPicture, LinkOption.NOFOLLOW_LINKS) && Files.size(customPicture) <= 4194304L) {
                BufferedImage image;
                try (InputStream input = Files.newInputStream(customPicture)) {
                    BufferedImage image2 = readImage(input);
                    image = image2.getWidth() <= 512 && image2.getHeight() <= 512 ? image2 : cropToSquare(image2);
                }

                return image;
            } else {
                return null;
            }
        } catch (IOException | RuntimeException exception) {
            PrintStream out = System.out;
            String s = String.valueOf(exception);
            out.println("[zelesta] saved profile picture unreadable: " + s);
            return null;
        }
    }

    private static BufferedImage readVideoFrame(Path file) throws IOException {
        CompletableFuture future = CompletableFuture.supplyAsync(() -> {
            try {
                FileChannelWrapper fileChannelWrapper = NIOUtils.readableChannel(file.toFile());

                BufferedImage image;
                try {
                    FrameGrab frameGrab = FrameGrab.createFrameGrab(fileChannelWrapper);
                    Size dim = frameGrab.getMediaInfo().getDim();
                    if (dim.getWidth() <= 0 || dim.getHeight() <= 0 || dim.getWidth() > 4096 || dim.getHeight() > 4096) {
                        throw new IllegalStateException("The video is larger than 4096 px.");
                    }

                    Picture nativeFrame = frameGrab.getNativeFrame();
                    if (nativeFrame == null) {
                        throw new IllegalStateException("The video has no frames.");
                    }

                    image = AWTUtil.toBufferedImage(nativeFrame);
                } catch (Throwable throwable) {
                    if (fileChannelWrapper != null) {
                        try {
                            fileChannelWrapper.close();
                        } catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }

                    throw throwable;
                }

                if (fileChannelWrapper != null) {
                    fileChannelWrapper.close();
                }

                return image;
            } catch (IOException | JCodecException exception) {
                throw new IllegalStateException("This video could not be read. Try an H.264 MP4 or a picture.", exception);
            }
        }, action -> Thread.ofPlatform().daemon().name("zelesta-avatar-video").start(action));

        try {
            return (BufferedImage)future.get(15L, TimeUnit.SECONDS);
        } catch (TimeoutException timeoutException) {
            future.cancel(true);
            throw new IOException("The video took too long to read.");
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new IOException("Cancelled.");
        } catch (ExecutionException executionException) {
            Throwable cause = executionException.getCause();
            if (cause instanceof IllegalStateException && cause.getMessage() != null) {
                throw new IOException(cause.getMessage());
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
