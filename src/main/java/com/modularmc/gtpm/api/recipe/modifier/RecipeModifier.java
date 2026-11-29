package com.modularmc.gtpm.api.recipe.modifier;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.machine.MachineDefinition;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.machine.multiblock.PartAbility;
import com.modularmc.gtpm.api.recipe.GTRecipe;
import com.modularmc.gtpm.api.tooltip.TipSpec;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Represents a function that returns a {@link ModifierFunction} given a {@link MetaMachine} and {@link GTRecipe}
 * <p>
 * The ModifierFunction describes how this RecipeModifier wants to modify the recipe for the given state
 * </p>
 */
@FunctionalInterface
public interface RecipeModifier {

    RecipeModifier NO_MODIFIER = (m, r) -> ModifierFunction.IDENTITY;

    /**
     * Get the ModifierFunction for the given state
     *
     * @param machine the machine which is requesting the modifier
     * @param recipe  the recipe - will not be mutated
     * @return A {@link ModifierFunction} describing how the recipe should be modified
     */
    @Contract(pure = true)
    @NotNull
    ModifierFunction getModifier(@NotNull MetaMachine machine, @NotNull GTRecipe recipe);

    /**
     * Gets the ModifierFunction for the given state and immediately applies it to the passed recipe
     *
     * @param machine the machine which is requesting the modified recipe
     * @param recipe  the recipe to be modified - will not be mutated
     * @return A new {@link GTRecipe} which is the modified version of the argument, or {@code null} if the modifier
     *         fails
     */
    @Contract(pure = true)
    default @Nullable GTRecipe applyModifier(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        return getModifier(machine, recipe).apply(recipe);
    }

    /** Adds a tooltip at declaration time and returns this modifier with its identity intact. */
    default RecipeModifier tips(TipSpec tooltip) {
        return tips(context -> tooltip);
    }

    /** Registers a tooltip callback that reads the machine definition and its allowed part abilities. */
    default RecipeModifier tips(Function<TipContext, TipSpec> tooltip) {
        Tooltips.register(this, tooltip);
        return this;
    }

    /** The structure abilities are available while composing a machine tooltip, including on an item stack. */
    record TipContext(MachineDefinition definition, Predicate<PartAbility> supportsAbility) {

        public boolean supports(PartAbility ability) {
            return supportsAbility.test(ability);
        }
    }

    static void collectTips(RecipeModifier modifier, TipContext context, TipSpec.Builder tips) {
        Tooltips.collect(modifier, context, tips, new ReferenceOpenHashSet<>(), new ReferenceOpenHashSet<>());
    }

    final class Tooltips {

        private static final Reference2ObjectOpenHashMap<RecipeModifier, ObjectList<Function<TipContext, TipSpec>>> ENTRIES = new Reference2ObjectOpenHashMap<>();

        private Tooltips() {}

        private static synchronized void register(RecipeModifier modifier, Function<TipContext, TipSpec> tooltip) {
            var callbacks = new ObjectArrayList<>(get(modifier));
            callbacks.add(tooltip);
            ENTRIES.put(modifier, new ObjectImmutableList<>(callbacks));
        }

        private static synchronized ObjectList<Function<TipContext, TipSpec>> get(RecipeModifier modifier) {
            return ENTRIES.getOrDefault(modifier, ObjectList.of());
        }

        private static void collect(RecipeModifier modifier, TipContext context, TipSpec.Builder tips,
                                    ReferenceOpenHashSet<RecipeModifier> visited,
                                    ReferenceOpenHashSet<TipSpec> included) {
            if (!visited.add(modifier)) return;
            for (var callback : get(modifier)) {
                TipSpec tip = callback.apply(context);
                if (included.add(tip)) tips.include(tip);
            }
            if (modifier instanceof RecipeModifierList list) {
                for (RecipeModifier entry : list.getModifiers()) collect(entry, context, tips, visited, included);
            }
        }
    }

    /**
     * Utility method that logs the incorrect use of a RecipeModifier
     *
     * @param type   the class of machine that is required by the RecipeModifier
     * @param actual the actual machine that was passed to the RecipeModifier
     * @return {@link ModifierFunction#NULL}
     */
    static ModifierFunction nullWrongType(Class<?> type, MetaMachine actual) {
        GTPM.LOGGER.error("Incorrect use of modifier, expected machine of type {}, received {}", type.getSimpleName(),
                actual.getDefinition().getName());
        return ModifierFunction.NULL;
    }
}
