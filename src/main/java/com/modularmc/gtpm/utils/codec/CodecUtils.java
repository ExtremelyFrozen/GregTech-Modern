package com.modularmc.gtpm.utils.codec;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

public final class CodecUtils {

    // Preserve Codec.LONG's conversion for amounts in existing item and fluid data components.
    public static final Codec<Long> NON_NEGATIVE_LONG = Codec.LONG.validate(value -> value >= 0 ?
            DataResult.success(value) : DataResult.error(() -> "Value must be non-negative: " + value));

    private CodecUtils() {}
}
