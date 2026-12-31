package net.auramc.mod.title;

import java.util.Locale;

public final class AddressField {

    private static final int MAX_LENGTH = 128;
    private static final String SYMBOLS = ".-_:[]";
    private static final String RUSSIAN_KEYS = "йцукенгшщзхъфывапролджэячсмитьбю";
    private static final String LATIN_KEYS = "qwertyuiop[]asdfghjkl;'zxcvbnm,.";

    private String text = "";
    private int caret;
    private boolean selected;

    String text() {
        return text;
    }

    int caret() {
        return caret;
    }

    boolean isSelected() {
        return selected;
    }

    void replace(String address) {
        text = "";
        caret = 0;
        selected = false;
        insert(address);
    }

    public void type(int codePoint) {
        int key = RUSSIAN_KEYS.indexOf(Character.toLowerCase(codePoint));
        insert(key < 0 ? Character.toString(codePoint) : LATIN_KEYS.substring(key, key + 1));
    }

    public void insert(String input) {
        String allowed = input.toLowerCase(Locale.ROOT).codePoints()
                .filter(AddressField::isAllowed)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
        if (allowed.isEmpty()) {
            return;
        }
        eraseSelection();
        String added = allowed.substring(0, Math.min(allowed.length(), MAX_LENGTH - text.length()));
        text = text.substring(0, caret) + added + text.substring(caret);
        caret += added.length();
    }

    private static boolean isAllowed(int codePoint) {
        return codePoint >= 'a' && codePoint <= 'z' || codePoint >= '0' && codePoint <= '9'
                || SYMBOLS.indexOf(codePoint) >= 0;
    }

    public void eraseBefore() {
        if (!eraseSelection() && caret > 0) {
            text = text.substring(0, caret - 1) + text.substring(caret);
            caret--;
        }
    }

    public void eraseAfter() {
        if (!eraseSelection() && caret < text.length()) {
            text = text.substring(0, caret) + text.substring(caret + 1);
        }
    }

    private boolean eraseSelection() {
        if (!selected) {
            return false;
        }
        text = "";
        caret = 0;
        selected = false;
        return true;
    }

    public void selectAll() {
        selected = !text.isEmpty();
        caret = text.length();
    }

    public void moveCaret(int direction) {
        if (selected) {
            selected = false;
            caret = direction < 0 ? 0 : text.length();
        } else {
            caret = Math.clamp(caret + direction, 0, text.length());
        }
    }

    public void moveToStart() {
        selected = false;
        caret = 0;
    }

    public void moveToEnd() {
        selected = false;
        caret = text.length();
    }
}
