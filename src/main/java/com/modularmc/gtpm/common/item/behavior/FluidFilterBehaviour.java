package com.modularmc.gtpm.common.item.behavior;

import com.modularmc.gtpm.api.cover.filter.FilterHandler;
import com.modularmc.gtpm.api.cover.filter.FluidFilter;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.factory.HeldItemUIHolder;
import com.modularmc.gtpm.api.item.component.IItemUIFactory;

import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

import static com.modularmc.gtpm.api.gui.UITemplate.setBounds;

public record FluidFilterBehaviour(Function<ItemStack, FluidFilter> filterCreator) implements IItemUIFactory {

    @Override
    public void onAttached(Item item) {
        IItemUIFactory.super.onAttached(item);
        FluidFilter.FILTERS.put(item, filterCreator);
    }

    @Override
    public boolean canCreateUI(HeldItemUIHolder holder, Player entityPlayer) {
        return entityPlayer.level().isClientSide() || holder.isHoldingOpenedStack();
    }

    @Override
    public boolean isUIStillValid(HeldItemUIHolder holder, Player entityPlayer) {
        return holder.isHoldingOpenedStack();
    }

    @Override
    public UI createUI(HeldItemUIHolder holder, Player entityPlayer) {
        var held = holder.getOpenedStack();
        UIElement root = new UIElement();
        setBounds(root, 0, 0, 176, 157);
        root.style(style -> style.backgroundTexture(GuiTextures.BACKGROUND));
        root.addChild(createLabel(held.getDescriptionId()));
        root.addChild(FilterHandler.openHeldConfigurator(holder, filterCreator, (176 - 80) / 2, (60 - 55) / 2 + 15));
        root.addChild(UITemplate.bindPlayerInventory(entityPlayer.getInventory(), GuiTextures.SLOT, 7, 75, true));
        return UI.of(root);
    }

    private static GTLabelElement createLabel(String descriptionId) {
        GTLabelElement label = new GTLabelElement(5, 5, 166, 10, descriptionId, true);
        label.textStyle(style -> style
                .textColor(0x404040)
                .textShadow(false)
                .textAlignHorizontal(Horizontal.LEFT)
                .textAlignVertical(Vertical.CENTER));
        return label;
    }
}
