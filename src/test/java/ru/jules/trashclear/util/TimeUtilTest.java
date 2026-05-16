package ru.jules.trashclear.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TimeUtilTest {
    @Test
    public void testParseToSeconds() {
        assertEquals(300, TimeUtil.parseToSeconds("5m"));
        assertEquals(30, TimeUtil.parseToSeconds("30s"));
        assertEquals(3600, TimeUtil.parseToSeconds("1h"));
        assertEquals(90, TimeUtil.parseToSeconds("1m30s"));
        assertEquals(3661, TimeUtil.parseToSeconds("1h1m1s"));
    }

    @Test
    public void testFormatTime() {
        assertEquals("5м", TimeUtil.formatTime(300));
        assertEquals("30с", TimeUtil.formatTime(30));
        assertEquals("1м 30с", TimeUtil.formatTime(90));
    }
}
