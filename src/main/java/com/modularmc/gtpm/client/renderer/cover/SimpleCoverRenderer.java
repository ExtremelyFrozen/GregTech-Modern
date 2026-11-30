package com.modularmc.gtpm.client.renderer.cover;

import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.client.util.ModelEventHelper;

import com.modularmc.mmclutils.client.model.QuadUtils;
import com.modularmc.mmclutils.client.model.QuadView.MaterialInfo;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.model.data.ModelData;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SimpleCoverRenderer implements ICoverRenderer {

    @OnlyIn(Dist.CLIENT)
    protected TextureAtlasSprite sprite = null;
    @OnlyIn(Dist.CLIENT)
    protected TextureAtlasSprite emissiveSprite = null;

    public SimpleCoverRenderer(ResourceLocation texture) {
        this(texture, null);
    }

    public SimpleCoverRenderer(ResourceLocation texture, ResourceLocation emissiveTexture) {
        ModelEventHelper.registerAtlasStitchedEventListener(false, InventoryMenu.BLOCK_ATLAS, event -> {
            var atlas = event.getAtlas();

            sprite = atlas.getSprite(texture);
            if (emissiveTexture != null) {
                emissiveSprite = atlas.getSprite(emissiveTexture);
            } else {
                ResourceLocation emissiveTex = texture.withSuffix("_emissive");
                if (atlas.getTextures().containsKey(emissiveTex)) {
                    emissiveSprite = atlas.getSprite(emissiveTex);
                }
            }
        });
    }

    @OnlyIn(Dist.CLIENT)
    public void renderCover(List<BakedQuad> quads, Direction side, RandomSource rand,
                            @NotNull CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                            @NotNull ModelData modelData, @Nullable RenderType renderType) {
        if (side == null || side == coverBehavior.attachedSide) {
            quads.add(QuadUtils.boxFace(COVER_OVERLAY_BOUNDS, coverBehavior.attachedSide,
                    new MaterialInfo(sprite, -1, true, true), BlockModelRotation.X0_Y0, 0, true).quad());
            if (emissiveSprite != null) {
                quads.add(QuadUtils.boxFace(COVER_OVERLAY_BOUNDS, coverBehavior.attachedSide,
                        new MaterialInfo(emissiveSprite, -1, true, true), BlockModelRotation.X0_Y0, 0, true).quad());
            }
        }
    }
}
