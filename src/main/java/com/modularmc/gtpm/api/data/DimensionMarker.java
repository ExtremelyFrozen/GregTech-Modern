package com.modularmc.gtpm.api.data;

import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.api.registry.registrate.GTRegistrate;
import com.modularmc.gtpm.api.registry.registrate.GTRegistryEntryBuilder;
import com.modularmc.gtpm.common.recipe.condition.DimensionCondition;

import com.modularmc.mmclutils.api.function.Memoization;
import com.modularmc.mmclutils.api.function.MemoizedSupplier;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class DimensionMarker {

    public static final class Builder {

        private final GTRegistrate registrate;
        private final ResourceKey<Level> dimension;
        private int tier;
        private @Nullable Component name;

        public Builder(GTRegistrate registrate, ResourceKey<Level> dimension) {
            this.registrate = registrate;
            this.dimension = dimension;
        }

        public Builder tier(int tier) {
            this.tier = tier;
            return this;
        }

        public Builder name(Component name) {
            this.name = name;
            return this;
        }

        public GTRegistryEntryBuilder<DimensionMarker> icon(Supplier<? extends ItemLike> icon) {
            var id = dimension.location();
            var marker = new DimensionMarker(tier, icon,
                    name == null ? DimensionCondition.getDimensionName(dimension) : name);
            return new GTRegistryEntryBuilder<>(registrate, GTRegistries.DIMENSION_MARKERS, id, marker,
                    id.toLanguageKey("dimension_marker"));
        }
    }

    public static final int MAX_TIER = 99;

    @Getter
    public final int tier; // not only used to represent dimension tier, but also for sorting

    @Getter
    private final @Nullable Component overrideName; // there may be other uses, so we store it

    private final MemoizedSupplier<ItemStack> iconSupplier;

    public DimensionMarker(int tier, Supplier<? extends ItemLike> supplier, @Nullable Component overrideName) {
        this.tier = tier;
        this.overrideName = overrideName;
        this.iconSupplier = Memoization.memoize(() -> getStack(supplier.get().asItem()));

        if (tier < 0 || tier > MAX_TIER) {
            throw new IllegalArgumentException("Tier must be between 0 and " + MAX_TIER);
        }
    }

    public ItemStack getIcon() {
        return iconSupplier.get();
    }

    private ItemStack getStack(Item item) {
        ItemStack stack = new ItemStack(item);
        if (overrideName != null) {
            stack.set(DataComponents.ITEM_NAME, overrideName);
        }
        return stack;
    }
}
