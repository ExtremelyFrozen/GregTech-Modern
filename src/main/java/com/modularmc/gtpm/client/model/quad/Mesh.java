package com.modularmc.gtpm.client.model.quad;

import com.modularmc.mmclutils.client.texture.SpriteLookup;

import net.minecraft.client.renderer.block.model.BakedQuad;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import java.util.List;
import java.util.function.Consumer;

/**
 * A bundle of one or more {@link QuadView} instances encoded by the renderer.
 *
 * <p>
 * Similar in purpose to the {@code List<BakedQuad>} instances returned by BakedModel, but affords the renderer the
 * ability to optimize the format for performance and memory allocation.
 *
 * <p>
 * Only the renderer should implement or extend this interface.
 *
 * @implNote The way we encode meshes makes it very simple.
 */
public class Mesh {

    /** Used to satisfy external calls to {@link #forEach(Consumer)}. */
    private static final ThreadLocal<QuadView> POOL = ThreadLocal.withInitial(QuadView::new);

    final int[] data;

    Mesh(int[] data) {
        this.data = data;
    }

    public int[] data() {
        return data;
    }

    public void forEach(Consumer<QuadView> consumer) {
        forEach(consumer, POOL.get());
    }

    /**
     * The renderer will call this with its own cursor to avoid the performance hit of a thread-local lookup. Also
     * means renderer can hold final references to quad buffers.
     */
    void forEach(Consumer<QuadView> consumer, QuadView cursor) {
        final int limit = data.length;
        int index = 0;

        while (index < limit) {
            cursor.load(data, index);
            consumer.accept(cursor);
            index += EncodingFormat.QUAD_STRIDE;
        }
    }

    public List<BakedQuad> toBlockBakedQuads() {
        SpriteLookup lookup = AtlasSpriteLookup.blockAtlas();
        var result = new ObjectArrayList<BakedQuad>(data.length / EncodingFormat.QUAD_STRIDE);
        forEach(quad -> result.add(quad.toBlockBakedQuad(lookup)));
        return result;
    }
}
