package zelesta.topka.other.manager.event_impl;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.other.manager.Event;

@Environment(EnvType.CLIENT)
public class TextEvent extends Event {
    private String text;

    public void replaceText(String text, String text2) {
        if (this.text != null && !this.text.isEmpty() && text != null && !text.isEmpty() && this.text.toLowerCase().contains(text.toLowerCase())) {
            String text3 = this.text;
            String s = Pattern.quote(text);
            this.text = text3.replaceAll("(?ui)" + s, Matcher.quoteReplacement(text2));
        }
    }

    public void replaceName(String username, String selfAlias) {
        if (this.text != null
            && !this.text.isEmpty()
            && username != null
            && !username.isEmpty()
            && selfAlias != null
            && this.text.toLowerCase().contains(username.toLowerCase())) {
            String s = Pattern.quote(username);
            this.text = Pattern.compile("(?ui)(?:(?<=§[0-9a-fk-orx])|(?<![A-Za-z0-9_]))" + s + "(?![A-Za-z0-9_])")
                .matcher(this.text)
                .replaceAll(Matcher.quoteReplacement(selfAlias));
        }
    }

    public void replaceRegex(String text, String text2) {
        if (this.text != null && !this.text.isEmpty()) {
            this.text = this.text.replaceAll(text, text2);
        }
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getText() {
        return this.text;
    }

    public TextEvent(String text) {
        this.text = text;
    }
}
