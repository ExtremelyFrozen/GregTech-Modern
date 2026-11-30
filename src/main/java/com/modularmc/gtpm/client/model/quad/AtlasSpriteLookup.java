package com.modularmc.gtpm.client.model.quad;

import com.modularmc.mmclutils.client.texture.SpriteLookup;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;

/** Gives model baking access to the UV index owned by the current texture atlas. */
public interface AtlasSpriteLookup {

    /** Returns the current index. Callers must reacquire it after an atlas upload. */
    SpriteLookup gtpm$spriteLookup();

    /** Gets the index for the stitched block atlas. */
    @SuppressWarnings("deprecation")
    static SpriteLookup blockAtlas() {
        TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
        return ((AtlasSpriteLookup) atlas).gtpm$spriteLookup();
    }
}
