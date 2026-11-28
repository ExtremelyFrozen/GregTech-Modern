package com.modularmc.gtpm.api.machine;

import com.modularmc.gtpm.api.machine.multiblock.MultiblockControllerMachine;
import com.modularmc.gtpm.api.machine.multiblock.PartAbility;
import com.modularmc.gtpm.api.multiblock.pattern.match.MultiBlockPattern;
import com.modularmc.gtpm.api.multiblock.structurepredicate.PatternPredicate;
import com.modularmc.gtpm.api.recipe.modifier.RecipeModifier;
import com.modularmc.gtpm.api.recipe.modifier.RecipeModifierList;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.api.tooltip.TipSpec;
import com.modularmc.gtpm.common.data.GTRecipeModifiers;
import com.modularmc.gtpm.data.pattern.StructurePatternRegistry;

import com.modularmc.mmclutils.utils.ComponentUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.Translation;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import org.jspecify.annotations.NullMarked;

/** Builds common tooltip rows from the same recipe and structure definitions that machines use. */
@NullMarked
public final class MachineTooltip {

    private static final Component LIST_SEPARATOR = Component.literal(", ");

    @Trans(source = "Compatible hatches: %s",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可安装的仓室：%s"))
    private static final String HATCHES = "gtpm.tooltip.machine.compatible_hatches";

    @Trans(source = "Available recipe types: %s",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可用配方类型：%s"))
    private static final String RECIPES = "gtpm.tooltip.machine.recipe_types";

    @Trans(source = "Parallel recipes selected: %s",
           translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "当前设定的并行数：%s"))
    private static final String PARALLEL_SELECTED = "gtpm.tooltip.machine.parallel_selected";

    private static final Reference2ObjectOpenHashMap<MultiblockMachineDefinition, TipSpec> STRUCTURES = new Reference2ObjectOpenHashMap<>();
    private static final Reference2ObjectOpenHashMap<Block, ObjectLinkedOpenHashSet<PartAbility>> HATCH_ABILITIES = new Reference2ObjectOpenHashMap<>();
    private static long structureGeneration = Long.MIN_VALUE;

    private MachineTooltip() {}

    public static TipSpec forDefinition(MachineDefinition definition) {
        TipSpec.Builder tips = TipSpec.builder();
        if (definition.getRecipeTypes().length != 0) {
            var names = new ObjectLinkedOpenHashSet<Component>();
            for (var type : definition.getRecipeTypes()) names.add(type.getName());
            tips.line(TipRole.STAT, Component.translatable(RECIPES,
                    ComponentUtils.join(names, LIST_SEPARATOR)));
        }
        if (definition instanceof MultiblockMachineDefinition multiblock) {
            tips.deferred(context -> structureTips(multiblock));
            if (hasParallelModifier(definition.getRecipeModifier())) {
                tips.dynamicLine(TipRole.STAT, context -> {
                    if (context.machine() instanceof MultiblockControllerMachine controller && controller.isFormed()) {
                        return controller.getParallelHatch()
                                .map(hatch -> Component.translatable(PARALLEL_SELECTED, hatch.getCurrentParallel()))
                                .orElse(null);
                    }
                    return null;
                });
            }
        }
        return tips.build();
    }

    private static synchronized TipSpec structureTips(MultiblockMachineDefinition definition) {
        long generation = StructurePatternRegistry.generation();
        if (structureGeneration != generation) {
            STRUCTURES.clear();
            HATCH_ABILITIES.clear();
            for (PartAbility ability : PartAbility.values()) {
                for (Block block : ability.getAllBlocks()) {
                    HATCH_ABILITIES.computeIfAbsent(block, ignored -> new ObjectLinkedOpenHashSet<>()).add(ability);
                }
            }
            structureGeneration = generation;
        }
        return STRUCTURES.computeIfAbsent(definition, MachineTooltip::describeStructure);
    }

    private static TipSpec describeStructure(MultiblockMachineDefinition definition) {
        var abilities = new ObjectLinkedOpenHashSet<PartAbility>();
        var visited = new ReferenceOpenHashSet<PatternPredicate>();
        var details = TipSpec.builder();
        for (String name : definition.getStructureOrder()) {
            MultiBlockPattern pattern = definition.getPattern(name);
            if (name.equals(MultiblockControllerMachine.DEFAULT_STRUCTURE)) {
                details.line(TipRole.STAT, Component.translatable("gtpm.multiblock.dimension",
                        pattern.getFingerLength(), pattern.getThumbLength(), pattern.getPalmLength()));
            }
            for (PatternPredicate predicate : pattern.getAllPredicates()) {
                if (!visited.add(predicate)) continue;
                for (var candidate : predicate.getPreviewCandidates(definition)) {
                    var candidates = HATCH_ABILITIES.get(candidate.blockInfo().getBlockState().getBlock());
                    if (candidates != null) abilities.addAll(candidates);
                }
            }
        }

        if (!abilities.isEmpty()) {
            var names = new ObjectArrayList<Component>(abilities.size());
            for (PartAbility ability : abilities) {
                names.add(Component.translatableWithFallback("gtpm.multiblock.ability." + ability.getName(),
                        ability.getName()));
            }
            details.line(TipRole.FEATURE, Component.translatable(HATCHES,
                    ComponentUtils.join(names, LIST_SEPARATOR)));
        }
        var tips = TipSpec.builder();
        if (abilities.contains(PartAbility.PARALLEL_HATCH) && hasParallelModifier(definition.getRecipeModifier())) {
            tips.line(TipRole.SUPPORTED, Component.translatable("gtpm.multiblock.parallelizable.tooltip"));
        }
        return tips.details(details.build()).build();
    }

    private static boolean hasParallelModifier(RecipeModifier modifier) {
        if (modifier == GTRecipeModifiers.PARALLEL_HATCH) return true;
        if (modifier instanceof RecipeModifierList list) {
            for (RecipeModifier entry : list.getModifiers()) {
                if (hasParallelModifier(entry)) return true;
            }
        }
        return false;
    }
}
