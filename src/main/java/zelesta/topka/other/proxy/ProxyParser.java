package zelesta.topka.other.proxy;

import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ProxyParser {
    private static final Pattern PATTERN = Pattern.compile("^([a-zA-Z][a-zA-Z0-9+.\\-]*)://");
    private static final Pattern PATTERN_2 = Pattern.compile("^\\d+$");
    private static final Pattern PATTERN_3 = Pattern.compile("^[a-zA-Z0-9._\\-]+$");

    private ProxyParser() {
    }

    public static Proxy parse(String var0) {
        if (var0 == null) {
            return null;
        } else {
            String s = var0.trim();
            if (!s.isEmpty() && !s.startsWith("#")) {
                String s1 = "";
                String s2 = "";
                Matcher matcher = PATTERN.matcher(s);
                String s3 = "";
                if (matcher.find()) {
                    s3 = matcher.group(1).toLowerCase(Locale.ROOT);
                    s = s.substring(matcher.end());
                }

                int i = s.lastIndexOf(64);
                if (i >= 0) {
                    String s4 = s.substring(0, i);
                    s = s.substring(i + 1);
                    int j = s4.indexOf(58);
                    if (j >= 0) {
                        s1 = s4.substring(0, j);
                        s2 = s4.substring(j + 1);
                    } else {
                        s1 = s4;
                    }
                }

                int k = s.indexOf(47);
                if (k >= 0) {
                    s = s.substring(0, k);
                }

                int l = s.indexOf(63);
                if (l >= 0) {
                    s = s.substring(0, l);
                }

                s = s.trim();
                ArrayList arraylist = new ArrayList();

                for (String s5 : s.split(":")) {
                    String s6 = s5.trim();
                    if (!s6.isEmpty()) {
                        arraylist.add(s6);
                    }
                }

                if (arraylist.size() < 2) {
                    return null;
                } else {
                    String s7 = (String)arraylist.get(0);
                    String s8 = (String)arraylist.get(1);
                    if (!s7.isEmpty() && PATTERN_2.matcher(s8).matches() && PATTERN_3.matcher(s7).matches()) {
                        int i1;
                        try {
                            i1 = Integer.parseInt(s8);
                        } catch (NumberFormatException var15) {
                            return null;
                        }

                        if (i1 >= 1 && i1 <= 65535) {
                            if (arraylist.size() >= 4 && s1.isEmpty()) {
                                s1 = (String)arraylist.get(2);
                                s2 = String.join(":", arraylist.subList(3, arraylist.size()));
                            }

                            return new Proxy(priv_xol(s3), s7, i1, s1, s2);
                        } else {
                            return null;
                        }
                    } else {
                        return null;
                    }
                }
            } else {
                return null;
            }
        }
    }

    private static Proxy.Type priv_xol(String var0) {
        return switch (var0) {
            case "socks4" -> Proxy.Type.SOCKS4;
            case "http", "https" -> Proxy.Type.HTTP;
            default -> Proxy.Type.SOCKS5;
        };
    }
}
