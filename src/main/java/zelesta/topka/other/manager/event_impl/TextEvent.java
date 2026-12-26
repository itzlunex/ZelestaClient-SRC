package zelesta.topka.other.manager.event_impl;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class TextEvent extends Event {
    private String text;

    public void replaceText(String var1, String var2) {
        if (this.text != null && !this.text.isEmpty() && var1 != null && !var1.isEmpty() && this.text.toLowerCase().contains(var1.toLowerCase())) {
            String s1 = this.text;
            String s = Pattern.quote(var1);
            this.text = s1.replaceAll("(?ui)" + s, Matcher.quoteReplacement(var2));
        }
    }

    public void replaceName(String var1, String var2) {
        if (this.text != null
            && !this.text.isEmpty()
            && var1 != null
            && !var1.isEmpty()
            && var2 != null
            && this.text.toLowerCase().contains(var1.toLowerCase())) {
            String s = Pattern.quote(var1);
            this.text = Pattern.compile("(?ui)(?:(?<=§[0-9a-fk-orx])|(?<![A-Za-z0-9_]))" + s + "(?![A-Za-z0-9_])")
                .matcher(this.text)
                .replaceAll(Matcher.quoteReplacement(var2));
        }
    }

    public void replaceRegex(String var1, String var2) {
        if (this.text != null && !this.text.isEmpty()) {
            this.text = this.text.replaceAll(var1, var2);
        }
    }

    public void setText(String var1) {
        this.text = var1;
    }

    public String getText() {
        return this.text;
    }

    public TextEvent(String var1) {
        this.text = var1;
    }
}
