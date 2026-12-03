package com.modularmc.gtpm.api.cover.filter;

import com.modularmc.gtpm.api.capability.recipe.ItemRecipeCapability;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.element.GTButtonElement;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.recipe.GTRecipeType;
import com.modularmc.gtpm.api.recipe.content.Content;
import com.modularmc.gtpm.api.sync_system.FieldCodecs;
import com.modularmc.gtpm.common.data.GTDataComponents;
import com.modularmc.gtpm.common.data.GTRecipeTypes;

import com.modularmc.mmclutils.api.inventory.ItemStackStrategy;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;

import java.util.Collections;
import java.util.function.Consumer;

import static com.modularmc.gtpm.api.gui.UITemplate.setBounds;

@TransVariants(keyPrefix = "cover.smart_item_filter",
               value = {
                       @Variant(id = "filtering_mode.centrifuge",
                                source = "Centrifuge",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "离心机")),
                       @Variant(id = "filtering_mode.description.0",
                                source = "Select Machine this Smart Filter will use for filtering.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "为该智能覆盖板选择目标机器。")),
                       @Variant(id = "filtering_mode.description.1",
                                source = "It will automatically pick right portions of items for robotic arm.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "它能够自动挑选符合机器配方的物品。")),
                       @Variant(id = "filtering_mode.electrolyzer",
                                source = "Electrolyzer",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "电解机")),
                       @Variant(id = "filtering_mode.sifter",
                                source = "Sifter",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "筛选机")),
                       @Variant(id = "title",
                                source = "Smart Item Filter",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "智能物品过滤")),
               })
public class SmartItemFilter implements ItemFilter {

    protected Consumer<SmartItemFilter> itemWriter = filter -> {};
    protected Consumer<SmartItemFilter> onUpdated = filter -> itemWriter.accept(filter);

    private SmartFilteringMode filterMode;

    private SmartItemFilter(SmartFilteringMode filterMode) {
        this.filterMode = filterMode;
    }

    public static SmartItemFilter loadFilter(ItemStack itemStack) {
        SmartFilteringMode mode = itemStack.getOrDefault(GTDataComponents.SMART_ITEM_FILTER,
                SmartFilteringMode.ELECTROLYZER);
        SmartItemFilter handler = new SmartItemFilter(mode);
        handler.itemWriter = filter -> itemStack.set(GTDataComponents.SMART_ITEM_FILTER, filter.filterMode);
        return handler;
    }

    @Override
    public void setOnUpdated(Consumer<ItemFilter> onUpdated) {
        this.onUpdated = filter -> {
            this.itemWriter.accept(filter);
            onUpdated.accept(filter);
        };
    }

    /** Changes the matching recipe type and persists the selection to the filter item. */
    public void setFilterMode(SmartFilteringMode filterMode) {
        this.filterMode = filterMode;
        onUpdated.accept(this);
    }

    @Override
    public UIElement openConfigurator(int x, int y) {
        UIElement group = new UIElement();
        setBounds(group, x, y, 18 * 3 + 25, 18 * 3);
        group.addChild(createModeButton(16, 8));
        return group;
    }

    private GTButtonElement createModeButton(int x, int y) {
        GTButtonElement button = new GTButtonElement();
        button.noText();
        updateModeButtonTexture(button);
        button.setOnClick(event -> {
            setFilterMode(nextMode());
            updateModeButtonTexture(button);
        });
        setBounds(button, x, y, 32, 32);
        return button;
    }

    private void updateModeButtonTexture(GTButtonElement button) {
        IGuiTexture texture = GuiTextures.group(GuiTextures.VANILLA_BUTTON, filterMode.getIcon());
        button.setButtonTexture(texture);
    }

    private SmartFilteringMode nextMode() {
        for (int i = 0; i < SmartFilteringMode.VALUES.length; i++) {
            if (SmartFilteringMode.VALUES[i] == filterMode) {
                return SmartFilteringMode.VALUES[(i + 1) % SmartFilteringMode.VALUES.length];
            }
        }
        throw new IllegalStateException("Unknown smart filtering mode: " + filterMode);
    }

    @Override
    public boolean test(ItemStack itemStack) {
        return testItemCount(itemStack) > 0;
    }

    @Override
    public int testItemCount(ItemStack itemStack) {
        return filterMode.cache.computeIfAbsent(itemStack, this::lookup);
    }

    private int lookup(ItemStack itemStack) {
        ItemStack copy = itemStack.copyWithCount(Integer.MAX_VALUE);
        var recipe = filterMode.recipeType.db()
                .find(Collections.singletonMap(ItemRecipeCapability.CAP, Collections.singletonList(copy)), r -> true);
        if (recipe == null) {
            return 0;
        }
        for (Content content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            var stacks = ItemRecipeCapability.CAP.of(content.getContent()).getItems();
            for (var stack : stacks) {
                if (ItemStack.isSameItem(stack, itemStack)) return stack.getCount();
            }
        }
        return 0;
    }

    public void setModeFromMachine(String machineName) {
        for (SmartFilteringMode mode : SmartFilteringMode.VALUES) {
            if (machineName.contains(mode.name)) {
                setFilterMode(mode);
                return;
            }
        }
    }

    public enum SmartFilteringMode implements StringRepresentable {

        ELECTROLYZER("electrolyzer", GTRecipeTypes.ELECTROLYZER_RECIPES),
        CENTRIFUGE("centrifuge", GTRecipeTypes.CENTRIFUGE_RECIPES),
        SIFTER("sifter", GTRecipeTypes.SIFTER_RECIPES);

        public static final Codec<SmartFilteringMode> CODEC = StringRepresentable.fromEnum(SmartFilteringMode::values);

        static {
            FieldCodecs.register(SmartFilteringMode.class, CODEC);
        }
        private static final SmartFilteringMode[] VALUES = values();
        private final String name;
        private final GTRecipeType recipeType;
        private final Object2IntOpenCustomHashMap<ItemStack> cache = new Object2IntOpenCustomHashMap<>(
                ItemStackStrategy.comparingAllButCount());

        SmartFilteringMode(String name, GTRecipeType type) {
            this.name = name;
            this.recipeType = type;
        }

        public String getTooltip() {
            return "cover.smart_item_filter.filtering_mode." + name;
        }

        public IGuiTexture getIcon() {
            return GuiTextures.resource("gtpm:textures/block/machines/" + name + "/overlay_front.png");
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
