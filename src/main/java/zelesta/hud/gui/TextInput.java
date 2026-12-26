package zelesta.hud.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TextInput {
    private final int maxLength;
    private String text = "";
    private int cursor;

    public TextInput(int maxLength) {
        this.maxLength = maxLength;
    }

    public boolean insert(String clipboard) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < clipboard.length(); i++) {
            char c0 = clipboard.charAt(i);
            if (c0 >= ' ' && c0 != 127 && c0 != 167) {
                builder.append(c0);
            }
        }

        int j = this.maxLength - this.text.length();
        if (!builder.isEmpty() && j > 0) {
            if (builder.length() > j) {
                builder.setLength(j);
            }

            this.text = this.text.substring(0, this.cursor) + builder + this.text.substring(this.cursor);
            this.cursor = this.cursor + builder.length();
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
            int i = var1 ? this.nextWordBoundary(this.cursor) : this.cursor + 1;
            this.text = this.text.substring(0, this.cursor) + this.text.substring(i);
            return true;
        }
    }

    public void left(boolean var1) {
        this.cursor = var1 ? this.previousWordBoundary(this.cursor) : Math.max(0, this.cursor - 1);
    }

    public void right(boolean var1) {
        this.cursor = var1 ? this.nextWordBoundary(this.cursor) : Math.min(this.text.length(), this.cursor + 1);
    }

    public void setter(String text) {
        this.text = text.length() > this.maxLength ? text.substring(0, this.maxLength) : text;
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

    private int nextWordBoundary(int cursor) {
        int cursor2 = cursor;

        while (cursor2 < this.text.length() && this.text.charAt(cursor2) == ' ') {
            cursor2++;
        }

        while (cursor2 < this.text.length() && this.text.charAt(cursor2) != ' ') {
            cursor2++;
        }

        return cursor2;
    }

    private int previousWordBoundary(int cursor) {
        int cursor2 = cursor;

        while (cursor2 > 0 && this.text.charAt(cursor2 - 1) == ' ') {
            cursor2--;
        }

        while (cursor2 > 0 && this.text.charAt(cursor2 - 1) != ' ') {
            cursor2--;
        }

        return cursor2;
    }

    public boolean backspace(boolean hasCtrlOrCmd) {
        if (this.cursor == 0) {
            return false;
        } else {
            int cursor = hasCtrlOrCmd ? this.previousWordBoundary(this.cursor) : this.cursor - 1;
            this.text = this.text.substring(0, cursor) + this.text.substring(this.cursor);
            this.cursor = cursor;
            return true;
        }
    }
}
