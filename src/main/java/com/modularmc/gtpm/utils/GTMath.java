package com.modularmc.gtpm.utils;

import org.jetbrains.annotations.NotNull;

public class GTMath {

    public static float min(float @NotNull... values) {
        // noinspection ConstantValue
        if (values == null || values.length == 0) throw new IllegalArgumentException();
        if (values.length == 1) return values[0];
        if (values.length == 2) return Math.min(values[0], values[1]);
        float min = Float.MAX_VALUE;
        for (float i : values) {
            if (i < min) {
                min = i;
            }
        }
        return min;
    }

    public static float max(float @NotNull... values) {
        // noinspection ConstantValue
        if (values == null || values.length == 0) throw new IllegalArgumentException();
        if (values.length == 1) return values[0];
        if (values.length == 2) return Math.max(values[0], values[1]);
        float max = -Float.MAX_VALUE;
        for (float i : values) {
            if (i > max) {
                max = i;
            }
        }
        return max;
    }
}
