package com.modularmc.gtpm.api.registry.registrate.provider;

import com.modularmc.gtpm.api.block.property.GTBlockStateProperties;
import com.modularmc.gtpm.api.data.RotationState;
import com.modularmc.gtpm.api.machine.MachineDefinition;

import com.modularmc.mmclutils.client.model.BlockModelRotation;
import com.modularmc.registrate.AbstractRegistrate;
import com.modularmc.registrate.providers.generators.RegistrateModelProvider;

import net.minecraft.core.Direction;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.models.blockstates.*;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.IGeneratedBlockState;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.ExistingFileHelper.ResourceType;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class GTBlockstateProvider extends RegistrateModelProvider {

    public static final String Z_ROT_PROPERTY_NAME = "gtpm:z";
    private static final VariantProperty<VariantProperties.Rotation> X_ROT = VariantProperties.X_ROT;
    private static final VariantProperty<VariantProperties.Rotation> Y_ROT = VariantProperties.Y_ROT;
    private static final VariantProperty<VariantProperties.Rotation> Z_ROT = new VariantProperty<>(Z_ROT_PROPERTY_NAME,
            r -> new JsonPrimitive(r.ordinal() * 90));

    public static final ResourceType TEXTURE = new ResourceType(PackType.CLIENT_RESOURCES, ".png", "textures");
    public static final ResourceType MODEL = new ResourceType(PackType.CLIENT_RESOURCES, ".json", "models");

    public GTBlockstateProvider(AbstractRegistrate<?> parent, PackOutput packOutput, ExistingFileHelper exFileHelper) {
        super(parent, packOutput, exFileHelper);
    }

    private static GTBlockstateProvider CURRENT_PROVIDER = null;

    public static GTBlockstateProvider getCurrentProvider() {
        return CURRENT_PROVIDER;
    }

    @Override
    public @NotNull CompletableFuture<?> run(CachedOutput cache) {
        CURRENT_PROVIDER = this;
        try {
            return super.run(cache);
        } finally {
            CURRENT_PROVIDER = null;
        }
    }

    public ExistingFileHelper getExistingFileHelper() {
        return this.models().existingFileHelper;
    }

    public MultiVariantGenerator multiVariantGenerator(Block block) {
        var multiVariant = MultiVariantGenerator.multiVariant(block);
        registeredBlocks.put(block, new BlockStateGeneratorWrapper(multiVariant));
        return multiVariant;
    }

    public MultiVariantGenerator multiVariantGenerator(Block block, Variant baseVariant) {
        var multiVariant = MultiVariantGenerator.multiVariant(block, baseVariant);
        return addVanillaGenerator(block, multiVariant);
    }

    public MultiPartGenerator multiPartGenerator(Block block) {
        var multiPart = MultiPartGenerator.multiPart(block);
        return addVanillaGenerator(block, multiPart);
    }

    public <T extends BlockStateGenerator> T addVanillaGenerator(Block block, T generator) {
        registeredBlocks.put(block, new BlockStateGeneratorWrapper(generator));
        return generator;
    }

    public static @Nullable PropertyDispatch createFacingDispatch(MachineDefinition definition) {
        return createFacingDispatch(definition.getRotationState(), definition.isAllowExtendedFacing());
    }

    public static @Nullable PropertyDispatch createFacingDispatch(RotationState rotationState,
                                                                  boolean allowExtendedFacing) {
        // doesn't have a rotation property.
        if (rotationState == RotationState.NONE) return null;

        PropertyDispatch dispatch;
        if (!allowExtendedFacing) {
            var disp = PropertyDispatch.property(rotationState.property);

            dispatch = disp.generate((front) -> {
                var orientation = BlockModelRotation.get(front, Direction.NORTH);
                return applyOrientation(Variant.variant(), orientation);
            });
        } else {
            var disp = PropertyDispatch.properties(rotationState.property, GTBlockStateProperties.UPWARDS_FACING);

            dispatch = disp.generate((front, up) -> {
                var orientation = BlockModelRotation.get(front, up);
                return applyOrientation(Variant.variant(), orientation);
            });
        }
        return dispatch;
    }

    public static Variant applyOrientation(Variant variant, BlockModelRotation orientation) {
        return applyRotation(variant, orientation.getAngleX(), orientation.getAngleY(), orientation.getAngleZ());
    }

    public static Variant applyRotation(Variant variant, int angleX, int angleY, int angleZ) {
        angleX = normalizeAngle(angleX);
        angleY = normalizeAngle(angleY);
        angleZ = normalizeAngle(angleZ);

        if (angleX != 0) variant = variant.with(X_ROT, rotationByAngle(angleX));
        if (angleY != 0) variant = variant.with(Y_ROT, rotationByAngle(angleY));
        if (angleZ != 0) variant = variant.with(Z_ROT, rotationByAngle(angleZ));
        return variant;
    }

    private static int normalizeAngle(int angle) {
        return angle - (angle / 360) * 360;
    }

    private static VariantProperties.Rotation rotationByAngle(int angle) {
        return switch (angle) {
            case 0 -> VariantProperties.Rotation.R0;
            case 90 -> VariantProperties.Rotation.R90;
            case 180 -> VariantProperties.Rotation.R180;
            case 270 -> VariantProperties.Rotation.R270;
            default -> throw new IllegalArgumentException("Invalid angle: " + angle);
        };
    }

    protected Optional<BlockStateGeneratorWrapper> getExistingBlockStateGenerator(Block block) {
        return Optional.ofNullable(registeredBlocks.get(block))
                .filter(g -> g instanceof BlockStateGeneratorWrapper)
                .map(g -> (BlockStateGeneratorWrapper) g);
    }

    public Optional<MultiVariantGenerator> getExistingMultiVariantGenerator(Block block) {
        return getExistingBlockStateGenerator(block)
                .filter(g -> g.generator() instanceof MultiVariantGenerator)
                .map(g -> (MultiVariantGenerator) g.generator());
    }

    public Optional<MultiPartGenerator> getExistingMultipartGenerator(Block block) {
        return getExistingBlockStateGenerator(block)
                .filter(g -> g.generator() instanceof MultiPartGenerator)
                .map(g -> (MultiPartGenerator) g.generator());
    }

    public record BlockStateGeneratorWrapper(BlockStateGenerator generator) implements IGeneratedBlockState {

        @Override
        public @NotNull JsonObject toJson() {
            return generator.get().getAsJsonObject();
        }
    }
}
