package com.modularmc.gtpm.client.renderer.cover;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.capability.recipe.IO;
import com.modularmc.gtpm.api.cover.CoverBehavior;
import com.modularmc.gtpm.api.cover.IIOCover;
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

public class IOCoverRenderer implements ICoverRenderer {

    public static final IOCoverRenderer PUMP_LIKE_COVER_RENDERER = new IOCoverRenderer(
            GTPM.id("block/cover/pump"),
            GTPM.id("block/cover/pump_inverted"),
            null, null);

    @OnlyIn(Dist.CLIENT)
    protected TextureAtlasSprite overlaySprite = null;
    @OnlyIn(Dist.CLIENT)
    protected TextureAtlasSprite invertedOverlaySprite = null;
    @OnlyIn(Dist.CLIENT)
    protected TextureAtlasSprite emissiveOverlaySprite = null;
    @OnlyIn(Dist.CLIENT)
    protected TextureAtlasSprite invertedEmissiveOverlaySprite = null;

    public IOCoverRenderer(@Nullable ResourceLocation overlay,
                           @Nullable ResourceLocation invertedOverlay,
                           @Nullable ResourceLocation emissiveOverlay,
                           @Nullable ResourceLocation invertedEmissiveOverlay) {
        ModelEventHelper.registerAtlasStitchedEventListener(false, InventoryMenu.BLOCK_ATLAS, event -> {
            var atlas = event.getAtlas();

            if (overlay != null) {
                overlaySprite = atlas.getSprite(overlay);
            }
            if (invertedOverlay != null) {
                invertedOverlaySprite = atlas.getSprite(invertedOverlay);
            }
            if (emissiveOverlay != null) {
                emissiveOverlaySprite = atlas.getSprite(emissiveOverlay);
            }
            if (invertedEmissiveOverlay != null) {
                invertedEmissiveOverlaySprite = atlas.getSprite(invertedEmissiveOverlay);
            }
        });
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderCover(List<BakedQuad> quads, @Nullable Direction side, RandomSource rand,
                            @NotNull CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                            @NotNull ModelData modelData, @Nullable RenderType renderType) {
        if ((side == null || side == coverBehavior.attachedSide) && coverBehavior instanceof IIOCover ioCover) {
            boolean isInverted = ioCover.getIo() != IO.OUT;

            var overlay = isInverted && invertedOverlaySprite != null ? invertedOverlaySprite : overlaySprite;
            if (overlay != null) {
                quads.add(QuadUtils.boxFace(COVER_OVERLAY_BOUNDS, coverBehavior.attachedSide,
                        new MaterialInfo(overlay, -1, true, true), BlockModelRotation.X0_Y0, 0, true).quad());
            }
            var emissive = isInverted && invertedEmissiveOverlaySprite != null ?
                    invertedEmissiveOverlaySprite : emissiveOverlaySprite;
            if (emissive != null) {
                quads.add(QuadUtils.boxFace(COVER_OVERLAY_BOUNDS, coverBehavior.attachedSide,
                        new MaterialInfo(emissive, -101, false, true), BlockModelRotation.X0_Y0, 15, true).quad());
            }
        }
    }
}
