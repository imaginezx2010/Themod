package dev.thamod.util;

/** Helpers for ARGB colors. */
public final class Colors {
    private Colors() {
    }

    public static int withAlpha(int color, float alpha) {
        int value = Math.round(Math.max(0F, Math.min(1F, alpha)) * 255F);
        return (value << 24) | (color & 0xFFFFFF);
    }

    public static int mix(int from, int to, float amount) {
        float t = Math.max(0F, Math.min(1F, amount));
        int result = 0;
        for (int shift = 24; shift >= 0; shift -= 8) {
            int a = (from >>> shift) & 0xFF;
            int b = (to >>> shift) & 0xFF;
            result |= Math.round(a + (b - a) * t) << shift;
        }
        return result;
    }
}
