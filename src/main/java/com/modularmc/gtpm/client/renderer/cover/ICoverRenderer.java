package com.modularmc.gtpm.client.renderer.cover;

import com.modularmc.gtpm.api.cover.CoverBehavior;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface ICoverRenderer {

    AABB COVER_OVERLAY_BOUNDS = new AABB(0, 0, 0, 1, 1, 1).inflate(0.008f);

    @OnlyIn(Dist.CLIENT)
    void renderCover(List<BakedQuad> quads, @Nullable Direction side, RandomSource rand,
                     @NotNull CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                     @NotNull ModelData modelData, @Nullable RenderType renderType);

    @OnlyIn(Dist.CLIENT)
    default ModelData getModelData(CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                                   ModelData holderModelData) {
        return ModelData.EMPTY;
    }

    @OnlyIn(Dist.CLIENT)
    default ChunkRenderTypeSet getRenderTypes(CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                                              RandomSource rand, ModelData modelData) {
        return ChunkRenderTypeSet.none();
    }

    @OnlyIn(Dist.CLIENT)
    default boolean shouldRenderBackPlateForSide(CoverBehavior coverBehavior, BlockPos pos, BlockAndTintGetter level,
                                                 @Nullable Direction side) {
        return true;
    }
}
