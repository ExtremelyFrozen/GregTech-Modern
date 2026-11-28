package com.modularmc.gtpm.api.tooltip;

import org.jspecify.annotations.NullMarked;

import java.util.Arrays;

/** The proportions and ARGB endpoints of consecutive segments in a tooltip bar. */
@NullMarked
public final class TipMeter {

    public static final int ENERGY_START = 0xFF0065B2;
    public static final int ENERGY_END = 0xFFD9EEFF;
    public static final int DURABILITY_START = 0xFF147C00;
    public static final int DURABILITY_END = 0xFF73FF59;
    public static final int FLUID_START = 0xFF167E80;
    public static final int FLUID_END = 0xFF74DED7;

    private final double[] fractions;
    private final int[] starts;
    private final int[] ends;

    private TipMeter(double[] fractions, int[] starts, int[] ends) {
        this.fractions = fractions;
        this.starts = starts;
        this.ends = ends;
    }

    public static TipMeter of(long current, long capacity, int start, int end) {
        double fraction = capacity > 0 ? Math.clamp((double) current / capacity, 0.0, 1.0) : 0.0;
        return new TipMeter(new double[] { fraction }, new int[] { start }, new int[] { end });
    }

    public static TipMeter segments(double[] fractions, int[] starts, int[] ends) {
        if (fractions.length != starts.length || starts.length != ends.length) {
            throw new IllegalArgumentException("Each tooltip segment needs a fraction and two colors");
        }
        return new TipMeter(Arrays.copyOf(fractions, fractions.length), Arrays.copyOf(starts, starts.length),
                Arrays.copyOf(ends, ends.length));
    }

    public int size() {
        return fractions.length;
    }

    public double fraction(int index) {
        return fractions[index];
    }

    public int start(int index) {
        return starts[index];
    }

    public int end(int index) {
        return ends[index];
    }
}
