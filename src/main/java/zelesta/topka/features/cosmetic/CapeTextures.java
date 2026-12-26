package zelesta.topka.features.cosmetic;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import zelesta.topka.other.config.ConfigPaths;

@Environment(EnvType.CLIENT)
public final class CapeTextures {
    public static final Path FOLDER = ConfigPaths.ROOT.resolve("capes");
    private static final Path PATH = FOLDER.resolve(".cache");
    private static final long LONG_VALUE = 16777216L;
    private static final int INT_VALUE = 256;
    private static final int INT_VALUE_2 = 20;
    private static final int INT_VALUE_3 = 2048;
    private static final long LONG_VALUE_2 = 16000000L;
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).followRedirects(Redirect.NORMAL).build();
    private static final List<Identifier> LIST = new ArrayList<>();
    private static int[] delays2 = new int[0];
    private static int intValue;
    private static String text;
    private static int intValue2;

    private CapeTextures() {
    }

    public static void load(String fileURL) {
        String text2 = fileURL == null ? "" : fileURL.trim();
        text = text2;
        int i = ++intValue2;
        if (text2.isEmpty()) {
            MinecraftClient.getInstance().execute(() -> uploadFrames(i, List.of(), new int[0]));
        } else {
            CompletableFuture.<CapeTextures.Data_gu>supplyAsync(() -> {
                try {
                    return decodeImage(loadBytes(text2));
                } catch (Exception exception) {
                    System.err.println("[zelesta] Custom cape failed to load " + text2 + ": " + exception.getMessage());
                    return null;
                }
            }, Util.getIoWorkerExecutor()).thenAccept(data -> {
                if (data != null) {
                    MinecraftClient.getInstance().execute(() -> uploadFrames(i, data.images, data.delays));
                }
            });
        }
    }

    public static void release() {
        intValue2++;
        text = null;
        releaseTextures();
    }

    public static Identifier texture(String fileURL) {
        if (text == null && fileURL != null && !fileURL.isBlank()) {
            load(fileURL);
        }

        if (LIST.isEmpty()) {
            return null;
        } else if (LIST.size() != 1 && intValue > 0) {
            long i = System.currentTimeMillis() % (long)intValue;

            for (int j = 0; j < delays2.length; j++) {
                i -= (long)delays2[j];
                if (i < 0L) {
                    return LIST.get(j);
                }
            }

            return LIST.get(LIST.size() - 1);
        } else {
            return LIST.get(0);
        }
    }

    private static void releaseTextures() {
        for (Identifier id : LIST) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(id);
        }

        LIST.clear();
        delays2 = new int[0];
        intValue = 0;
    }

    private static void uploadFrames(int var0, List<NativeImage> images, int[] delays) {
        if (var0 != intValue2) {
            images.forEach(NativeImage::close);
        } else {
            releaseTextures();

            for (int i = 0; i < images.size(); i++) {
                NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "custom_cape", images.get(i));
                nativeImageBackedTexture.upload();
                Identifier id = Identifier.of("zelesta", "custom_cape/" + var0 + "_" + i);
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, nativeImageBackedTexture);
                LIST.add(id);
            }

            delays2 = delays;
            int k = 0;

            for (int delay : delays) {
                k += delay;
            }

            intValue = k;
        }
    }

    private static byte[] loadBytes(String fileURL) throws IOException, InterruptedException {
        String text = fileURL.toLowerCase(Locale.ROOT);
        if (!text.startsWith("http://") && !text.startsWith("https://")) {
            Path path = Path.of(fileURL);
            if (!path.isAbsolute()) {
                path = FOLDER.resolve(fileURL);
            }

            if (Files.size(path) > 16777216L) {
                throw new IOException("file is larger than 16 MB");
            } else {
                return Files.readAllBytes(path);
            }
        } else {
            return downloadCached(fileURL);
        }
    }

    private static String sha256(String fileURL) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(fileURL.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException(noSuchAlgorithmException);
        }
    }

    public static void openFolder() {
        try {
            Files.createDirectories(FOLDER);
        } catch (IOException ioException) {
            System.err.println("[zelesta] Cannot create cape folder: " + ioException.getMessage());
        }

        Util.getOperatingSystem().open(FOLDER.toFile());
    }

    private static byte[] downloadCached(String text) throws IOException, InterruptedException {
        Path path = PATH.resolve(sha256(text) + ".cape");
        if (Files.isRegularFile(path)) {
            return Files.readAllBytes(path);
        } else {
            HttpRequest request = HttpRequest.newBuilder(URI.create(text)).timeout(Duration.ofSeconds(20L)).GET().build();
            HttpResponse response = HTTP_CLIENT.send(request, BodyHandlers.ofInputStream());
            if (response.statusCode() / 100 != 2) {
                ((InputStream)response.body()).close();
                throw new IOException("HTTP " + response.statusCode());
            } else {
                byte[] nBytes;
                try (InputStream input = (InputStream)response.body()) {
                    nBytes = input.readNBytes(16777217);
                }

                if ((long)nBytes.length > 16777216L) {
                    throw new IOException("download is larger than 16 MB");
                } else {
                    Files.createDirectories(PATH);
                    Files.write(path, nBytes);
                    return nBytes;
                }
            }
        }
    }

    private static CapeTextures.Data_gu composeFrames(ImageReader imageReader, boolean var1, int numImages, List<NativeImage> images) throws IOException {
        int[] aint = new int[numImages];
        BufferedImage image = null;
        long i = 0L;

        for (int j = 0; j < numImages; j++) {
            int width = imageReader.getWidth(j);
            int height = imageReader.getHeight(j);
            if (width <= 0 || height <= 0 || width > 2048 || height > 2048) {
                throw new IOException("cape image dimensions out of bounds");
            }

            BufferedImage image2 = imageReader.read(j);
            if (!var1) {
                i += (long)width * (long)height;
                if (i > 16000000L) {
                    throw new IOException("cape decoded pixel budget exceeded");
                }

                images.add(toNativeImage(image2));
                break;
            }

            IIOMetadata imageMetadata = imageReader.getImageMetadata(j);
            Node asTree = imageMetadata.getAsTree("javax_imageio_gif_image_1.0");
            int i1 = 0;
            int j1 = 0;
            int k1 = 10;
            String nodeValue = "none";

            for (Node firstChild = asTree.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
                NamedNodeMap attributes = firstChild.getAttributes();
                if ("ImageDescriptor".equals(firstChild.getNodeName())) {
                    i1 = Integer.parseInt(attributes.getNamedItem("imageLeftPosition").getNodeValue());
                    j1 = Integer.parseInt(attributes.getNamedItem("imageTopPosition").getNodeValue());
                } else if ("GraphicControlExtension".equals(firstChild.getNodeName())) {
                    k1 = Integer.parseInt(attributes.getNamedItem("delayTime").getNodeValue());
                    nodeValue = attributes.getNamedItem("disposalMethod").getNodeValue();
                }
            }

            if (image == null) {
                int l1 = Math.max(imageReader.getWidth(0), image2.getWidth() + i1);
                int i2 = Math.max(imageReader.getHeight(0), image2.getHeight() + j1);
                if (l1 > 2048 || i2 > 2048) {
                    throw new IOException("cape canvas dimensions out of bounds");
                }

                image = new BufferedImage(l1, i2, 2);
            }

            i += (long)image.getWidth() * (long)image.getHeight();
            if (i > 16000000L) {
                throw new IOException("cape decoded pixel budget exceeded");
            }

            BufferedImage image3 = "restoreToPrevious".equals(nodeValue) ? toArgb(image) : null;
            Graphics2D graphics = image.createGraphics();
            graphics.drawImage(image2, i1, j1, null);
            graphics.dispose();
            images.add(toNativeImage(image));
            aint[j] = Math.max(k1 * 10, 20);
            if ("restoreToBackgroundColor".equals(nodeValue)) {
                Graphics2D graphics2 = image.createGraphics();
                graphics2.setComposite(AlphaComposite.Clear);
                graphics2.fillRect(i1, j1, image2.getWidth(), image2.getHeight());
                graphics2.dispose();
            } else if (image3 != null) {
                image = image3;
            }
        }

        return new CapeTextures.Data_gu(images, images.size() == 1 ? new int[]{0} : aint);
    }

    private static NativeImage toNativeImage(BufferedImage image) {
        NativeImage nativeImage = new NativeImage(image.getWidth(), image.getHeight(), true);

        for (int i = 0; i < image.getHeight(); i++) {
            for (int j = 0; j < image.getWidth(); j++) {
                nativeImage.setColorArgb(j, i, image.getRGB(j, i));
            }
        }

        return nativeImage;
    }

    private static CapeTextures.Data_gu decodeImage(byte[] bytes) throws IOException {
        CapeTextures.Data_gu data;
        try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator imageReaders = ImageIO.getImageReaders(imageInputStream);
            if (!imageReaders.hasNext()) {
                throw new IOException("unsupported image format");
            }

            ImageReader imageReader = (ImageReader)imageReaders.next();

            try {
                imageReader.setInput(imageInputStream, false);
                boolean flag = "gif".equalsIgnoreCase(imageReader.getFormatName());
                int numImages = flag ? Math.min(imageReader.getNumImages(true), 256) : 1;
                ArrayList<NativeImage> images = new ArrayList<>();

                try {
                    data = composeFrames(imageReader, flag, numImages, images);
                } catch (RuntimeException runtimeException) {
                    images.forEach(NativeImage::close);
                    throw new IOException("cape decode failed: " + runtimeException.getMessage(), runtimeException);
                } catch (IOException ioException) {
                    images.forEach(NativeImage::close);
                    throw ioException;
                }
            } finally {
                imageReader.dispose();
            }
        }

        return data;
    }

    private static BufferedImage toArgb(BufferedImage image) {
        BufferedImage image2 = new BufferedImage(image.getWidth(), image.getHeight(), 2);
        Graphics2D graphics = image2.createGraphics();
        graphics.drawImage(image, 0, 0, null);
        graphics.dispose();
        return image2;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gu(List<NativeImage> images, int[] delays) {
    }
}
