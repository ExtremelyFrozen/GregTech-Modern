package com.modularmc.gtpm.common.block;

import com.modularmc.gtpm.api.GTValues;
import com.modularmc.gtpm.api.machine.multiblock.IBatteryData;

import com.modularmc.mmclutils.utils.NumberUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import lombok.Getter;

import java.util.List;
import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

@TransVariants(keyPrefix = "block.gtpm.substation_capacitor",
               value = {
                       @Variant(id = "tooltip_empty",
                                source = "§7For filling space in your Power Substation",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7用于填补蓄能变电站的结构空隙")),
                       @Variant(id = "tooltip_filled",
                                source = "§cEnergy Capacity: §f%d EU",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§c电池容量：§f%d EU")),
               })
@ParametersAreNonnullByDefault
public class BatteryBlock extends Block {

    @Getter
    private final IBatteryData data;

    public BatteryBlock(Properties properties, IBatteryData data) {
        super(properties);
        this.data = data;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (this.data.getTier() == -1) {
            tooltip.add(Component.translatable("block.gtpm.substation_capacitor.tooltip_empty"));
        } else {
            tooltip.add(Component.translatable("block.gtpm.substation_capacitor.tooltip_filled",
                    NumberUtils.formatGrouped(this.data.getCapacity())));
        }
    }

    public enum BatteryPartType implements StringRepresentable, IBatteryData {

        EMPTY_TIER_I,
        EV_LAPOTRONIC(GTValues.EV, 25_000_000L * 6),      // Lapotron Crystal * 6
        IV_LAPOTRONIC(GTValues.IV, 250_000_000L * 6),     // Lapotronic Orb * 6

        EMPTY_TIER_II,
        LuV_LAPOTRONIC(GTValues.LuV, 1_000_000_000L * 6), // Lapotronic Orb Cluster * 6
        ZPM_LAPOTRONIC(GTValues.ZPM, 4_000_000_000L * 6), // Energy Orb * 6

        EMPTY_TIER_III,
        UV_LAPOTRONIC(GTValues.UV, 16_000_000_000L * 6),  // Energy Cluster * 6
        UHV_ULTIMATE(GTValues.UHV, Long.MAX_VALUE),       // Ultimate Battery
        ;

        private final int tier;
        private final long capacity;

        BatteryPartType() {
            this.tier = -1;
            this.capacity = 0;
        }

        BatteryPartType(int tier, long capacity) {
            this.tier = tier;
            this.capacity = capacity;
        }

        @Override
        public int getTier() {
            return tier;
        }

        @Override
        public long getCapacity() {
            return capacity;
        }

        // must be separately named because of reobf issue
        @Override
        public String getBatteryName() {
            return name().toLowerCase(Locale.ROOT);
        }

        @Override
        public String getSerializedName() {
            return getBatteryName();
        }
    }
}
