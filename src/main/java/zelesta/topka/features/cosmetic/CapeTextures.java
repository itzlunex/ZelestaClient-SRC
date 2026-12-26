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
    private static int[] intValues = new int[0];
    private static int intValue;
    private static String text;
    private static int intValue2;

    private CapeTextures() {
    }

    public static void load(String var0) {
        String s = var0 == null ? "" : var0.trim();
        text = s;
        int i = ++intValue2;
        if (s.isEmpty()) {
            MinecraftClient.getInstance().execute(() -> priv_fbn(i, List.of(), new int[0]));
        } else {
            CompletableFuture.<CapeTextures.Data_gu>supplyAsync(() -> {
                try {
                    return priv_nbn(priv_wbn(s));
                } catch (Exception var2x) {
                    System.err.println("[zelesta] Custom cape failed to load " + s + ": " + var2x.getMessage());
                    return null;
                }
            }, Util.getIoWorkerExecutor()).thenAccept(var1x -> {
                if (var1x != null) {
                    MinecraftClient.getInstance().execute(() -> priv_fbn(i, var1x.images, var1x.delays));
                }
            });
        }
    }

    public static void release() {
        intValue2++;
        text = null;
        priv_pbn();
    }

    public static Identifier texture(String var0) {
        if (text == null && var0 != null && !var0.isBlank()) {
            load(var0);
        }

        if (LIST.isEmpty()) {
            return null;
        } else if (LIST.size() != 1 && intValue > 0) {
            long i = System.currentTimeMillis() % (long)intValue;

            for (int j = 0; j < intValues.length; j++) {
                i -= (long)intValues[j];
                if (i < 0L) {
                    return LIST.get(j);
                }
            }

            return LIST.get(LIST.size() - 1);
        } else {
            return LIST.get(0);
        }
    }

    private static void priv_pbn() {
        for (Identifier identifier : LIST) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(identifier);
        }

        LIST.clear();
        intValues = new int[0];
        intValue = 0;
    }

    private static void priv_fbn(int var0, List<NativeImage> var1, int[] var2) {
        if (var0 != intValue2) {
            var1.forEach(NativeImage::close);
        } else {
            priv_pbn();

            for (int i = 0; i < var1.size(); i++) {
                NativeImageBackedTexture nativeimagebackedtexture = new NativeImageBackedTexture(() -> "custom_cape", var1.get(i));
                nativeimagebackedtexture.upload();
                Identifier identifier = Identifier.of("zelesta", "custom_cape/" + var0 + "_" + i);
                MinecraftClient.getInstance().getTextureManager().registerTexture(identifier, nativeimagebackedtexture);
                LIST.add(identifier);
            }

            intValues = var2;
            int k = 0;

            for (int j : var2) {
                k += j;
            }

            intValue = k;
        }
    }

    private static byte[] priv_wbn(String var0) throws IOException, InterruptedException {
        String s = var0.toLowerCase(Locale.ROOT);
        if (!s.startsWith("http://") && !s.startsWith("https://")) {
            Path path = Path.of(var0);
            if (!path.isAbsolute()) {
                path = FOLDER.resolve(var0);
            }

            if (Files.size(path) > 16777216L) {
                throw new IOException("file is larger than 16 MB");
            } else {
                return Files.readAllBytes(path);
            }
        } else {
            return priv_lbn(var0);
        }
    }

    private static String priv_mbn(String var0) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(var0.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException var2) {
            throw new IllegalStateException(var2);
        }
    }

    public static void openFolder() {
        try {
            Files.createDirectories(FOLDER);
        } catch (IOException var1) {
            System.err.println("[zelesta] Cannot create cape folder: " + var1.getMessage());
        }

        Util.getOperatingSystem().open(FOLDER.toFile());
    }

    private static byte[] priv_lbn(String var0) throws IOException, InterruptedException {
        Path path = PATH.resolve(priv_mbn(var0) + ".cape");
        if (Files.isRegularFile(path)) {
            return Files.readAllBytes(path);
        } else {
            HttpRequest httprequest = HttpRequest.newBuilder(URI.create(var0)).timeout(Duration.ofSeconds(20L)).GET().build();
            HttpResponse httpresponse = HTTP_CLIENT.send(httprequest, BodyHandlers.ofInputStream());
            if (httpresponse.statusCode() / 100 != 2) {
                ((InputStream)httpresponse.body()).close();
                throw new IOException("HTTP " + httpresponse.statusCode());
            } else {
                byte[] abyte;
                try (InputStream inputstream = (InputStream)httpresponse.body()) {
                    abyte = inputstream.readNBytes(16777217);
                }

                if ((long)abyte.length > 16777216L) {
                    throw new IOException("download is larger than 16 MB");
                } else {
                    Files.createDirectories(PATH);
                    Files.write(path, abyte);
                    return abyte;
                }
            }
        }
    }

    private static CapeTextures.Data_gu priv_ybn(ImageReader var0, boolean var1, int var2, List<NativeImage> var3) throws IOException {
        int[] aint = new int[var2];
        BufferedImage bufferedimage = null;
        long i = 0L;

        for (int j = 0; j < var2; j++) {
            int k = var0.getWidth(j);
            int l = var0.getHeight(j);
            if (k <= 0 || l <= 0 || k > 2048 || l > 2048) {
                throw new IOException("cape image dimensions out of bounds");
            }

            BufferedImage bufferedimage1 = var0.read(j);
            if (!var1) {
                i += (long)k * (long)l;
                if (i > 16000000L) {
                    throw new IOException("cape decoded pixel budget exceeded");
                }

                var3.add(priv_bbbn(bufferedimage1));
                break;
            }

            IIOMetadata iiometadata = var0.getImageMetadata(j);
            Node node = iiometadata.getAsTree("javax_imageio_gif_image_1.0");
            int i1 = 0;
            int j1 = 0;
            int k1 = 10;
            String s = "none";

            for (Node node1 = node.getFirstChild(); node1 != null; node1 = node1.getNextSibling()) {
                NamedNodeMap namednodemap = node1.getAttributes();
                if ("ImageDescriptor".equals(node1.getNodeName())) {
                    i1 = Integer.parseInt(namednodemap.getNamedItem("imageLeftPosition").getNodeValue());
                    j1 = Integer.parseInt(namednodemap.getNamedItem("imageTopPosition").getNodeValue());
                } else if ("GraphicControlExtension".equals(node1.getNodeName())) {
                    k1 = Integer.parseInt(namednodemap.getNamedItem("delayTime").getNodeValue());
                    s = namednodemap.getNamedItem("disposalMethod").getNodeValue();
                }
            }

            if (bufferedimage == null) {
                int l1 = Math.max(var0.getWidth(0), bufferedimage1.getWidth() + i1);
                int i2 = Math.max(var0.getHeight(0), bufferedimage1.getHeight() + j1);
                if (l1 > 2048 || i2 > 2048) {
                    throw new IOException("cape canvas dimensions out of bounds");
                }

                bufferedimage = new BufferedImage(l1, i2, 2);
            }

            i += (long)bufferedimage.getWidth() * (long)bufferedimage.getHeight();
            if (i > 16000000L) {
                throw new IOException("cape decoded pixel budget exceeded");
            }

            BufferedImage bufferedimage2 = "restoreToPrevious".equals(s) ? priv_aabn(bufferedimage) : null;
            Graphics2D graphics2d1 = bufferedimage.createGraphics();
            graphics2d1.drawImage(bufferedimage1, i1, j1, null);
            graphics2d1.dispose();
            var3.add(priv_bbbn(bufferedimage));
            aint[j] = Math.max(k1 * 10, 20);
            if ("restoreToBackgroundColor".equals(s)) {
                Graphics2D graphics2d = bufferedimage.createGraphics();
                graphics2d.setComposite(AlphaComposite.Clear);
                graphics2d.fillRect(i1, j1, bufferedimage1.getWidth(), bufferedimage1.getHeight());
                graphics2d.dispose();
            } else if (bufferedimage2 != null) {
                bufferedimage = bufferedimage2;
            }
        }

        return new CapeTextures.Data_gu(var3, var3.size() == 1 ? new int[]{0} : aint);
    }

    private static NativeImage priv_bbbn(BufferedImage var0) {
        NativeImage nativeimage = new NativeImage(var0.getWidth(), var0.getHeight(), true);

        for (int i = 0; i < var0.getHeight(); i++) {
            for (int j = 0; j < var0.getWidth(); j++) {
                nativeimage.setColorArgb(j, i, var0.getRGB(j, i));
            }
        }

        return nativeimage;
    }

    private static CapeTextures.Data_gu priv_nbn(byte[] var0) throws IOException {
        CapeTextures.Data_gu capetextures$data_gu;
        try (ImageInputStream imageinputstream = ImageIO.createImageInputStream(new ByteArrayInputStream(var0))) {
            Iterator iterator = ImageIO.getImageReaders(imageinputstream);
            if (!iterator.hasNext()) {
                throw new IOException("unsupported image format");
            }

            ImageReader imagereader = (ImageReader)iterator.next();

            try {
                imagereader.setInput(imageinputstream, false);
                boolean flag = "gif".equalsIgnoreCase(imagereader.getFormatName());
                int i = flag ? Math.min(imagereader.getNumImages(true), 256) : 1;
                ArrayList<NativeImage> arraylist = new ArrayList<>();

                try {
                    capetextures$data_gu = priv_ybn(imagereader, flag, i, arraylist);
                } catch (RuntimeException var16) {
                    arraylist.forEach(NativeImage::close);
                    throw new IOException("cape decode failed: " + var16.getMessage(), var16);
                } catch (IOException var17) {
                    arraylist.forEach(NativeImage::close);
                    throw var17;
                }
            } finally {
                imagereader.dispose();
            }
        }

        return capetextures$data_gu;
    }

    private static BufferedImage priv_aabn(BufferedImage var0) {
        BufferedImage bufferedimage = new BufferedImage(var0.getWidth(), var0.getHeight(), 2);
        Graphics2D graphics2d = bufferedimage.createGraphics();
        graphics2d.drawImage(var0, 0, 0, null);
        graphics2d.dispose();
        return bufferedimage;
    }

    @Environment(EnvType.CLIENT)
    private static record Data_gu(List<NativeImage> images, int[] delays) {
    }
}
