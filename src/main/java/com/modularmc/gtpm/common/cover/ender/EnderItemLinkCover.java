package com.modularmc.gtpm.common.cover.ender;

import com.modularmc.gtpm.api.blockentity.ConfigCopyHelper;
import com.modularmc.gtpm.api.capability.ICoverable;
import com.modularmc.gtpm.api.cover.CoverDefinition;
import com.modularmc.gtpm.api.cover.filter.FilterHandler;
import com.modularmc.gtpm.api.cover.filter.FilterHandlers;
import com.modularmc.gtpm.api.cover.filter.ItemFilter;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTItemSlotElement;
import com.modularmc.gtpm.api.misc.virtualregistry.EntryTypes;
import com.modularmc.gtpm.api.misc.virtualregistry.VirtualEntry;
import com.modularmc.gtpm.api.misc.virtualregistry.entries.VirtualItemStorage;
import com.modularmc.gtpm.api.sync_system.SyncDataHolder;
import com.modularmc.gtpm.api.sync_system.SyncFieldData;
import com.modularmc.gtpm.api.sync_system.annotations.SaveField;
import com.modularmc.gtpm.api.sync_system.annotations.SyncToClient;
import com.modularmc.gtpm.api.transfer.item.ItemHandlerDelegate;
import com.modularmc.gtpm.utils.GTTransferUtils;

import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.Trans;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Trans(key = "cover.ender_item_link.title",
       source = "Ender Item Link",
       translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "末影物品连接"))
@TransVariants(keyPrefix = "gtpm.ender_item_link_cover",
               value = {
                       @Variant(id = "title",
                                source = "Ender Item Link",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "末影物品连接")),
                       @Variant(id = "tooltip",
                                source = "§7Transports §fItems§7 with a §fWireless §dEnder§f Connection§7 as §fCover§7.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "作§f覆盖板§7时利用§f无线§7§d末影§f连接§7传输§f物品§7。")),
               })
public class EnderItemLinkCover extends AbstractEnderLinkCover<VirtualItemStorage> {

    @Getter
    protected final SyncDataHolder syncDataHolder = new SyncDataHolder(this);

    protected static final int TRANSFER_RATE = 8;

    @SaveField
    @SyncToClient
    protected VirtualItemStorage storage = new VirtualItemStorage();
    protected int itemsLeftToTransferLastSecond;
    @Getter
    @SaveField
    @SyncToClient
    protected FilterHandler<ItemStack, ItemFilter> filterHandler;

    public EnderItemLinkCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
        super(definition, coverHolder, attachedSide);
        itemsLeftToTransferLastSecond = TRANSFER_RATE * 20;
        filterHandler = FilterHandlers.item(this);
    }

    @Override
    public boolean canAttach() {
        return true;
    }

    @Override
    protected String identifier() {
        return "EILink#";
    }

    @Override
    protected VirtualItemStorage getEntry() {
        return storage;
    }

    @Override
    protected void setEntry(VirtualEntry entry) {
        storage = (VirtualItemStorage) entry;
    }

    @Override
    protected EntryTypes<VirtualItemStorage> getEntryType() {
        return EntryTypes.ENDER_ITEM;
    }

    @Override
    protected void transfer() {
        long timer = coverHolder.getOffsetTimer();
        if (itemsLeftToTransferLastSecond > 0) {
            itemsLeftToTransferLastSecond -= doTransferItems(itemsLeftToTransferLastSecond);
        }
        if (timer % 20 == 0) itemsLeftToTransferLastSecond = TRANSFER_RATE * 20;
    }

    private int doTransferItems(int max) {
        IItemHandler ownHandler = getOwnItemHandler();
        if (ownHandler == null) return 0;
        return switch (io) {
            case IN -> GTTransferUtils.transferItemsFiltered(ownHandler, storage.getHandler(),
                    filterHandler.getFilter(), max);
            case OUT -> GTTransferUtils.transferItemsFiltered(storage.getHandler(), ownHandler,
                    filterHandler.getFilter(), max);
            default -> 0;
        };
    }

    public @Nullable IItemHandler getOwnItemHandler() {
        return coverHolder.getItemHandlerCap(attachedSide, false);
    }

    @Override
    public SyncFieldData copyConfig(HolderLookup.Provider registries) {
        return ConfigCopyHelper.withFields(super.copyConfig(registries), fields -> fields
                .put(SyncFieldData.key("filter"), ItemStack.OPTIONAL_CODEC, filterHandler.getFilterItem(), registries));
    }

    @Override
    public void pasteConfig(ServerPlayer player, HolderLookup.Provider registries, SyncFieldData config) {
        filterHandler
                .setFilterItem(ConfigCopyHelper.getItem(registries, config, "filter"));
        super.pasteConfig(player, registries, config);
    }

    @Override
    public @NotNull List<ItemStack> getAdditionalDrops() {
        var list = super.getAdditionalDrops();
        if (!filterHandler.getFilterItem().isEmpty()) {
            list.add(filterHandler.getFilterItem());
        }
        return list;
    }

    @Override
    protected UIElement addVirtualEntryElement(VirtualEntry entry, int x, int y, int width, int height,
                                               boolean canClick) {
        UIElement group = UITemplate.setBounds(new UIElement(), x, y, width, height);
        var initialHandler = ((VirtualItemStorage) entry).getHandler();
        var channelHandler = new ItemHandlerDelegate(initialHandler) {

            @Override
            protected IItemHandlerModifiable getDelegate() {
                return getEntry().getHandler();
            }
        };
        for (int i = 0; i < initialHandler.getSlots(); i++) {
            GTItemSlotElement slot = (canClick ? new GTItemSlotElement(channelHandler, i) : new GTItemSlotElement())
                    .setCanPutItems(canClick)
                    .setCanTakeItems(canClick)
                    .setBackgroundTexture(GuiTextures.SLOT);
            if (!canClick) slot.setItem(initialHandler.getStackInSlot(i), false);
            group.addChild(UITemplate.setBounds(slot, 8 * i, 0, 18, 18));
        }
        return group;
    }

    @Override
    protected String getUITitle() {
        return "cover.ender_item_link.title";
    }
}
