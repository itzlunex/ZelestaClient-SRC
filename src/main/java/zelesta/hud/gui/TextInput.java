package zelesta.hud.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TextInput {
    private final int intValue;
    private String text = "";
    private int cursor;

    public TextInput(int var1) {
        this.intValue = var1;
    }

    public boolean insert(String var1) {
        StringBuilder stringbuilder = new StringBuilder();

        for (int i = 0; i < var1.length(); i++) {
            char c0 = var1.charAt(i);
            if (c0 >= ' ' && c0 != 127 && c0 != 167) {
                stringbuilder.append(c0);
            }
        }

        int j = this.intValue - this.text.length();
        if (!stringbuilder.isEmpty() && j > 0) {
            if (stringbuilder.length() > j) {
                stringbuilder.setLength(j);
            }

            this.text = this.text.substring(0, this.cursor) + stringbuilder + this.text.substring(this.cursor);
            this.cursor = this.cursor + stringbuilder.length();
            return true;
        } else {
            return false;
        }
    }

    public void clear() {
        this.setter("");
    }

    public void end() {
        this.cursor = this.text.length();
    }

    public boolean empty() {
        return this.text.isEmpty();
    }

    public boolean delete(boolean var1) {
        if (this.cursor >= this.text.length()) {
            return false;
        } else {
            int i = var1 ? this.priv_bbi(this.cursor) : this.cursor + 1;
            this.text = this.text.substring(0, this.cursor) + this.text.substring(i);
            return true;
        }
    }

    public void left(boolean var1) {
        this.cursor = var1 ? this.priv_aai(this.cursor) : Math.max(0, this.cursor - 1);
    }

    public void right(boolean var1) {
        this.cursor = var1 ? this.priv_bbi(this.cursor) : Math.min(this.text.length(), this.cursor + 1);
    }

    public void setter(String var1) {
        this.text = var1.length() > this.intValue ? var1.substring(0, this.intValue) : var1;
        this.cursor = this.text.length();
    }

    public String text() {
        return this.text;
    }

    public void home() {
        this.cursor = 0;
    }

    public int getCursor() {
        return this.cursor;
    }

    private int priv_bbi(int var1) {
        int i = var1;

        while (i < this.text.length() && this.text.charAt(i) == ' ') {
            i++;
        }

        while (i < this.text.length() && this.text.charAt(i) != ' ') {
            i++;
        }

        return i;
    }

    private int priv_aai(int var1) {
        int i = var1;

        while (i > 0 && this.text.charAt(i - 1) == ' ') {
            i--;
        }

        while (i > 0 && this.text.charAt(i - 1) != ' ') {
            i--;
        }

        return i;
    }

    public boolean backspace(boolean var1) {
        if (this.cursor == 0) {
            return false;
        } else {
            int i = var1 ? this.priv_aai(this.cursor) : this.cursor - 1;
            this.text = this.text.substring(0, i) + this.text.substring(this.cursor);
            this.cursor = i;
            return true;
        }
    }
}
