package ru.jules.trashclear.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeUtil {
    private static final Pattern TIME_PATTERN = Pattern.compile("(?:(\\d+)h)?\\s*(?:(\\d+)m)?\\s*(?:(\\d+)s)?");

    public static long parseToSeconds(String input) {
        if (input == null || input.isEmpty()) return 0;

        // Try simple number first
        try {
            return Long.parseLong(input);
        } catch (NumberFormatException ignored) {}

        long totalSeconds = 0;
        Matcher matcher = TIME_PATTERN.matcher(input.toLowerCase());
        while (matcher.find()) {
            if (matcher.group(0).isEmpty()) continue;
            if (matcher.group(1) != null) totalSeconds += Long.parseLong(matcher.group(1)) * 3600;
            if (matcher.group(2) != null) totalSeconds += Long.parseLong(matcher.group(2)) * 60;
            if (matcher.group(3) != null) totalSeconds += Long.parseLong(matcher.group(3));
        }
        return totalSeconds;
    }

    public static String formatTime(long seconds) {
        if (seconds >= 60) {
            long minutes = seconds / 60;
            long remainingSeconds = seconds % 60;
            if (remainingSeconds == 0) return minutes + "м";
            return minutes + "м " + remainingSeconds + "с";
        }
        return seconds + "с";
    }
}
