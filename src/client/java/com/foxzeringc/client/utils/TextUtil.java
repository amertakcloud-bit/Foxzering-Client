package com.foxzeringc.client.utils;

import java.util.Locale;

/** Small text formatting helpers used by HUD elements and pages. */
public final class TextUtil {
    private static final String[] ROMAN = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    private TextUtil() {}

    /** Formats a double with a fixed number of decimals using a dot separator. */
    public static String fmt(double value, int decimals) {
        return String.format(Locale.ROOT, "%." + Math.max(0, decimals) + "f", value);
    }

    /** Formats ticks as m:ss. */
    public static String ticksToClock(int ticks) {
        int seconds = Math.max(0, ticks / 20);
        return (seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + (seconds % 60);
    }

    /** Converts a small number to roman numerals (1-10), otherwise the number itself. */
    public static String roman(int number) {
        return number > 0 && number < ROMAN.length ? ROMAN[number] : String.valueOf(number);
    }

    /** Truncates text to the given length, adding an ellipsis. */
    public static String clip(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, Math.max(0, max - 1)) + "...";
    }

    /** Formats bytes as MB. */
    public static String mb(long bytes) {
        return (bytes / (1024 * 1024)) + " MB";
    }

    /** Converts a yaw angle to a compass direction. */
    public static String compass(float yaw) {
        float y = ((yaw % 360f) + 360f) % 360f;
        String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        return names[Math.round(y / 45f) % 8];
    }
}
