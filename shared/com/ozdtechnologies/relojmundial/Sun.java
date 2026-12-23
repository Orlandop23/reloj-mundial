package com.ozdtechnologies.relojmundial;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

/** The sun's height (low-precision solar position, right to about a minute), sunrise and sunset. */
public final class Sun {
    private Sun() {}
    static final long DAY = 86400000L, HOUR = 3600000L;

    public static final class City {
        public final String code, name, zone; public final double lat, lon, peak; public final int seed; public final boolean snake;
        City(String code, String name, String zone, double lat, double lon, int seed, double peak, boolean snake) {
            this.code = code; this.name = name; this.zone = zone; this.lat = lat; this.lon = lon; this.seed = seed; this.peak = peak; this.snake = snake;
        }
    }

    public static final City[] CITIES = {
        new City("BOG", "Bogotá", "America/Bogota", 4.71, -74.07, 71, 1.5, false),
        new City("MAD", "Madrid", "Europe/Madrid", 40.42, -3.7, 2024, 0.9, true),
        new City("MEL", "Melbourne", "Australia/Melbourne", -37.81, 144.96, 509, 0.6, false),
    };

    public static double alt(long ms, double lat, double lon) {
        double r = Math.PI / 180, n = ms / (double) DAY - 10957.5, L = 280.46 + 0.9856474 * n, g = (357.528 + 0.9856003 * n) * r;
        double lam = (L + 1.915 * Math.sin(g) + 0.02 * Math.sin(2 * g)) * r, eps = (23.439 - 0.0000004 * n) * r;
        double dec = Math.asin(Math.sin(eps) * Math.sin(lam)), ra = Math.atan2(Math.cos(eps) * Math.sin(lam), Math.cos(lam));
        double ha = (280.46061837 + 360.98564736629 * n + lon) * r - ra;
        return Math.asin(Math.sin(lat * r) * Math.sin(dec) + Math.cos(lat * r) * Math.cos(dec) * Math.cos(ha)) / r;
    }

    public static boolean isDay(long ms, City c) { return alt(ms, c.lat, c.lon) > -0.833; }

    /** The next sunrise or sunset after ms, to the second, or -1. */
    public static long nextFlip(long ms, City c) {
        boolean now = isDay(ms, c); long step = 300000;
        for (long t = ms + step; t < ms + 40 * HOUR; t += step) if (isDay(t, c) != now) {
            long a = t - step, b = t;
            for (int k = 0; k < 12; k++) { long m = (a + b) / 2; if (isDay(m, c) == now) a = m; else b = m; }
            return b;
        }
        return -1;
    }

    /** Midnight of the city's day that holds ms. */
    public static long dayStart(long ms, City c) {
        Calendar k = Calendar.getInstance(TimeZone.getTimeZone(c.zone));
        k.setTimeInMillis(ms); k.set(Calendar.HOUR_OF_DAY, 0); k.set(Calendar.MINUTE, 0); k.set(Calendar.SECOND, 0); k.set(Calendar.MILLISECOND, 0);
        return k.getTimeInMillis();
    }

    /** Daylight runs of the city's day as fractions [start, end] of 0..1, and now as a fraction. */
    public static float[][] dayRuns(long ms, City c) {
        long from = dayStart(ms, c); int n = 144; List<float[]> runs = new ArrayList<>(); int a = -1;
        for (int i = 0; i <= n; i++) {
            boolean lit = i < n && isDay(from + (long) ((i + 0.5) * DAY / n), c);
            if (lit && a < 0) a = i;
            if (!lit && a >= 0) { runs.add(new float[]{a / (float) n, i / (float) n}); a = -1; }
        }
        return runs.toArray(new float[0][]);
    }

    public static float nowFraction(long ms, City c) { return Math.min(1f, (ms - dayStart(ms, c)) / (float) DAY); }
}
