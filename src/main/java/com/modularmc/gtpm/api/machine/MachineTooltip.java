package com.modularmc.gtpm.api.machine;

import com.modularmc.gtpm.api.machine.multiblock.MultiblockControllerMachine;
import com.modularmc.gtpm.api.machine.multiblock.PartAbility;
import com.modularmc.gtpm.api.multiblock.pattern.match.MultiBlockPattern;
import com.modularmc.gtpm.api.multiblock.structurepredicate.PatternPredicate;
import com.modularmc.gtpm.api.recipe.GTRecipeType;
import com.modularmc.gtpm.api.recipe.modifier.RecipeModifier;
import com.modularmc.gtpm.api.recipe.modifier.RecipeModifierList;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSlot;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.common.data.GTRecipeModifiers;
import com.modularmc.gtpm.common.data.machines.tooltip.MachineTooltips;
import com.modularmc.gtpm.data.pattern.StructurePatternRegistry;

import com.modularmc.mmclutils.utils.ComponentUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import org.jspecify.annotations.NullMarked;

/** Builds common tooltip rows from the same recipe and structure definitions that machines use. */
@NullMarked
public final class MachineTooltip {

    private static final String TRANSLATION_PREFIX = "gtpm.tooltip.machine";
    private static final Component LIST_SEPARATOR = Component.literal(", ");

    private static final int PARALLEL_HATCH = 1;
    private static final int LASER_INPUT = 1 << 1;
    private static final int LASER_OUTPUT = 1 << 2;
    private static final int BATCH_MODE = 1 << 3;
    private static final int PERFECT_OC = 1 << 4;
    private static final int PERFECT_SUBTICK_OC = 1 << 5;
    private static final int NON_PERFECT_SUBTICK_OC = 1 << 6;

    private static final Reference2ObjectOpenHashMap<MultiblockMachineDefinition, TipSpec> STRUCTURES = new Reference2ObjectOpenHashMap<>();
    private static final Reference2IntOpenHashMap<Block> HATCH_ABILITIES = new Reference2IntOpenHashMap<>();
    private static long structureGeneration = Long.MIN_VALUE;

    private MachineTooltip() {}

    public static TipSpec forDefinition(MachineDefinition definition) {
        TipSpec.Builder tips = TipSpec.builder();
        if (definition instanceof MultiblockMachineDefinition multiblock) {
            tips.deferred(context -> structureTips(multiblock));
        }
        GTRecipeType[] recipeTypes = definition.getRecipeTypes();
        if (recipeTypes.length != 0) {
            var types = new ObjectLinkedOpenHashSet<GTRecipeType>();
            var names = new ObjectArrayList<Component>(recipeTypes.length);
            for (var type : recipeTypes) {
                if (types.add(type)) names.add(type.getName());
            }
            var namesText = ComponentUtils.join(names, LIST_SEPARATOR).copy().withStyle(ChatFormatting.WHITE);
            tips.line(TipSlot.ATTRIBUTES, TipRole.STAT,
                    Component.translatable(TRANSLATION_PREFIX + '.' + Text.RECIPES, namesText)
                            .withStyle(ChatFormatting.YELLOW));
        }
        return tips.build();
    }

    private static synchronized TipSpec structureTips(MultiblockMachineDefinition definition) {
        long generation = StructurePatternRegistry.generation();
        if (structureGeneration != generation) {
            STRUCTURES.clear();
            HATCH_ABILITIES.clear();
            indexHatches(PartAbility.PARALLEL_HATCH, PARALLEL_HATCH);
            indexHatches(PartAbility.INPUT_LASER, LASER_INPUT);
            indexHatches(PartAbility.OUTPUT_LASER, LASER_OUTPUT);
            structureGeneration = generation;
        }
        return STRUCTURES.computeIfAbsent(definition, MachineTooltip::describeStructure);
    }

    private static void indexHatches(PartAbility ability, int flag) {
        for (Block block : ability.getAllBlocks()) {
            HATCH_ABILITIES.put(block, HATCH_ABILITIES.getInt(block) | flag);
        }
    }

    private static TipSpec describeStructure(MultiblockMachineDefinition definition) {
        var tips = TipSpec.builder();
        int abilities = collectHatchAbilities(definition);
        int modifiers = recipeFeatures(definition.getRecipeModifier());
        if ((abilities & modifiers & PARALLEL_HATCH) != 0) {
            tips.line(TipRole.SUPPORTED, Component.translatable(TRANSLATION_PREFIX + '.' + Text.PARALLEL_SUPPORTED))
                    .line(TipRole.DETAIL, MachineTooltips.parallelizable())
                    .dynamicLine(TipRole.DETAIL, context -> {
                        if (context.machine() instanceof MultiblockControllerMachine controller &&
                                controller.isFormed()) {
                            return controller.getParallelHatch()
                                    .map(hatch -> Component.translatable(
                                            TRANSLATION_PREFIX + '.' + Text.PARALLEL_SELECTED,
                                            hatch.getCurrentParallel()))
                                    .orElse(null);
                        }
                        return null;
                    });
        }
        if ((abilities & LASER_INPUT) != 0) {
            tips.line(TipRole.SUPPORTED, Component.translatable(TRANSLATION_PREFIX + '.' + Text.LASER_INPUT_SUPPORTED));
        }
        if ((abilities & LASER_OUTPUT) != 0) {
            tips.line(TipRole.SUPPORTED,
                    Component.translatable(TRANSLATION_PREFIX + '.' + Text.LASER_OUTPUT_SUPPORTED));
        }
        if ((modifiers & BATCH_MODE) != 0) {
            tips.line(TipRole.SUPPORTED, Component.translatable(TRANSLATION_PREFIX + '.' + Text.BATCH_PROCESSING));
        }
        if ((modifiers & PERFECT_OC) != 0) {
            tips.line(TipSlot.MODIFIERS, TipRole.STAT, Component.translatable(TRANSLATION_PREFIX + '.' + Text.PERFECT));
        }
        if ((modifiers & PERFECT_SUBTICK_OC) != 0) {
            tips.line(TipSlot.MODIFIERS, TipRole.STAT,
                    Component.translatable(TRANSLATION_PREFIX + '.' + Text.PERFECT_SUBTICK));
        }
        if ((modifiers & NON_PERFECT_SUBTICK_OC) != 0) {
            tips.line(TipSlot.MODIFIERS, TipRole.STAT,
                    Component.translatable(TRANSLATION_PREFIX + '.' + Text.NON_PERFECT_SUBTICK));
        }
        String main = MultiblockControllerMachine.DEFAULT_STRUCTURE;
        if (definition.getStructureNames().contains(main)) {
            MultiBlockPattern pattern = definition.getPattern(main);
            var dimensions = Component.translatable("gtpm.multiblock.dimension",
                    pattern.getFingerLength(), pattern.getThumbLength(), pattern.getPalmLength());
            tips.dynamicLine(TipSlot.DETAILS, TipRole.STAT, context -> context.expanded() ? dimensions : null);
        }
        return tips.build();
    }

    private static int collectHatchAbilities(MultiblockMachineDefinition definition) {
        var visited = new ReferenceOpenHashSet<PatternPredicate>();
        int abilities = 0;
        for (String name : definition.getStructureOrder()) {
            for (PatternPredicate predicate : definition.getPattern(name).getAllPredicates()) {
                if (!visited.add(predicate)) continue;
                for (var candidate : predicate.getPreviewCandidates(definition)) {
                    abilities |= HATCH_ABILITIES.getInt(candidate.blockInfo().getBlockState().getBlock());
                }
            }
        }
        return abilities;
    }

    private static int recipeFeatures(RecipeModifier modifier) {
        if (modifier == GTRecipeModifiers.PARALLEL_HATCH) return PARALLEL_HATCH;
        if (modifier == GTRecipeModifiers.BATCH_MODE) return BATCH_MODE;
        if (modifier == GTRecipeModifiers.OC_PERFECT) return PERFECT_OC;
        if (modifier == GTRecipeModifiers.OC_PERFECT_SUBTICK) return PERFECT_SUBTICK_OC;
        if (modifier == GTRecipeModifiers.OC_NON_PERFECT_SUBTICK) return NON_PERFECT_SUBTICK_OC;

        int features = 0;
        if (modifier instanceof RecipeModifierList list) {
            for (RecipeModifier entry : list.getModifiers()) {
                features |= recipeFeatures(entry);
            }
        }
        return features;
    }

    @TransVariants(keyPrefix = TRANSLATION_PREFIX, useFieldValues = true)
    private static final class Text {

        @Trans(source = "Recipe Type: %s",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "配方类型：%s"))
        private static final String RECIPES = "recipe_types";

        @Trans(source = "Supports Parallel Control Hatches",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "支持并行控制仓"))
        private static final String PARALLEL_SUPPORTED = "parallel_supported";

        @Trans(source = "Parallel recipes selected: %s",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "当前设定的并行数：%s"))
        private static final String PARALLEL_SELECTED = "parallel_selected";

        @Trans(source = "Supports laser input",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "支持激光输入"))
        private static final String LASER_INPUT_SUPPORTED = "laser_input_supported";

        @Trans(source = "Supports laser output",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "支持激光输出"))
        private static final String LASER_OUTPUT_SUPPORTED = "laser_output_supported";

        @Trans(source = "Supports batch processing",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "支持批处理"))
        private static final String BATCH_PROCESSING = "batch_processing";

        @Trans(source = "Perfect overclocking",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "无损超频"))
        private static final String PERFECT = "perfect_overclocking";

        @Trans(source = "Perfect sub-tick overclocking",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "无损亚刻超频"))
        private static final String PERFECT_SUBTICK = "perfect_subtick_overclocking";

        @Trans(source = "Non-perfect sub-tick overclocking",
               translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "有损亚刻超频"))
        private static final String NON_PERFECT_SUBTICK = "non_perfect_subtick_overclocking";

        private Text() {}
    }
}
