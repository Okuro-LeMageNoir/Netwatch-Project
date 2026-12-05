package com.example.netwatch.infra.data;

import java.util.Locale;

/** Converts decimal kilobytes to megabytes and gigabytes. */
public final class memorySpace {
    private static final float RATIO = 1000f;

    private memorySpace() { }

    private static float rationing(float value) {
        return value / RATIO;
    }

    public static String KBToMB(float kilobytes) {
        return String.format(Locale.ROOT, "%.1f", rationing(kilobytes));
    }

    public static String KBToGB(float kilobytes) {
        return String.format(Locale.ROOT, "%.1f", rationing(rationing(kilobytes)));
    }
}
