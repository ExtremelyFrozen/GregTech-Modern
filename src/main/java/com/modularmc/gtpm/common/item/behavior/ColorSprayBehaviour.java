package com.modularmc.gtpm.common.item.behavior;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.blockentity.IPaintable;
import com.modularmc.gtpm.api.item.component.IAddInformation;
import com.modularmc.gtpm.api.item.component.IDurabilityBar;
import com.modularmc.gtpm.api.item.component.IInteractionItem;
import com.modularmc.gtpm.api.pipenet.IPipeNode;
import com.modularmc.gtpm.common.data.GTSoundEntries;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.utils.BreadthFirstBlockSearch;
import com.modularmc.gtpm.utils.GradientUtil;

import com.modularmc.mmclutils.api.level.BlockSearch;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.TriPredicate;

import appeng.api.implementations.blockentities.IColorableBlockEntity;
import appeng.api.util.AEColor;
import appeng.blockentity.networking.CableBusBlockEntity;
import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

@TransVariants(keyPrefix = "behaviour.paintspray",
               value = {
                       @Variant(id = "black.tooltip",
                                source = "Can paint things in Black",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成黑色")),
                       @Variant(id = "blue.tooltip",
                                source = "Can paint things in Blue",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成蓝色")),
                       @Variant(id = "brown.tooltip",
                                source = "Can paint things in Brown",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成棕色")),
                       @Variant(id = "cyan.tooltip",
                                source = "Can paint things in Cyan",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成青色")),
                       @Variant(id = "gray.tooltip",
                                source = "Can paint things in Gray",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成灰色")),
                       @Variant(id = "green.tooltip",
                                source = "Can paint things in Green",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成绿色")),
                       @Variant(id = "light_blue.tooltip",
                                source = "Can paint things in Light Blue",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成淡蓝色")),
                       @Variant(id = "light_gray.tooltip",
                                source = "Can paint things in Light Gray",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成银色")),
                       @Variant(id = "lime.tooltip",
                                source = "Can paint things in Lime",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成黄绿色")),
                       @Variant(id = "magenta.tooltip",
                                source = "Can paint things in Magenta",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成品红色")),
                       @Variant(id = "orange.tooltip",
                                source = "Can paint things in Orange",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成橙色")),
                       @Variant(id = "pink.tooltip",
                                source = "Can paint things in Pink",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成粉红色")),
                       @Variant(id = "purple.tooltip",
                                source = "Can paint things in Purple",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成紫色")),
                       @Variant(id = "red.tooltip",
                                source = "Can paint things in Red",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成红色")),
                       @Variant(id = "white.tooltip",
                                source = "Can paint things in White",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成白色")),
                       @Variant(id = "yellow.tooltip",
                                source = "Can paint things in Yellow",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以将物品染成黄色")),
                       @Variant(id = "solvent.tooltip",
                                source = "Can remove color from things",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "可以移除已染色物品的颜色")),
                       @Variant(id = "uses",
                                source = "Remaining Uses: %d",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "剩余次数：%d")),
               })
public class ColorSprayBehaviour implements IDurabilityBar, IInteractionItem, IAddInformation {

    // vanilla
    private static final ImmutableMap<DyeColor, Block> GLASS_MAP;
    private static final ImmutableMap<DyeColor, Block> GLASS_PANE_MAP;
    private static final ImmutableMap<DyeColor, Block> TERRACOTTA_MAP;
    private static final ImmutableMap<DyeColor, Block> WOOL_MAP;
    private static final ImmutableMap<DyeColor, Block> CARPET_MAP;
    private static final ImmutableMap<DyeColor, Block> CONCRETE_MAP;
    private static final ImmutableMap<DyeColor, Block> CONCRETE_POWDER_MAP;
    private static final ImmutableMap<DyeColor, Block> SHULKER_BOX_MAP;
    private static final ImmutableMap<DyeColor, Block> CANDLE_MAP;

    private static Block getBlock(DyeColor color, String postfix) {
        ResourceLocation id = ResourceLocation.withDefaultNamespace(color.getSerializedName() + "_" + postfix);
        return BuiltInRegistries.BLOCK.get(id);
    }

    static {
        ImmutableMap.Builder<DyeColor, Block> glassBuilder = ImmutableMap.builder();
        ImmutableMap.Builder<DyeColor, Block> glassPaneBuilder = ImmutableMap.builder();
        ImmutableMap.Builder<DyeColor, Block> terracottaBuilder = ImmutableMap.builder();
        ImmutableMap.Builder<DyeColor, Block> woolBuilder = ImmutableMap.builder();
        ImmutableMap.Builder<DyeColor, Block> carpetBuilder = ImmutableMap.builder();
        ImmutableMap.Builder<DyeColor, Block> concreteBuilder = ImmutableMap.builder();
        ImmutableMap.Builder<DyeColor, Block> concretePowderBuilder = ImmutableMap.builder();
        ImmutableMap.Builder<DyeColor, Block> shulkerBoxBuilder = ImmutableMap.builder();
        ImmutableMap.Builder<DyeColor, Block> candleBuilder = ImmutableMap.builder();

        for (DyeColor color : DyeColor.values()) {
            glassBuilder.put(color, getBlock(color, "stained_glass"));
            glassPaneBuilder.put(color, getBlock(color, "stained_glass_pane"));
            terracottaBuilder.put(color, getBlock(color, "terracotta"));
            woolBuilder.put(color, getBlock(color, "wool"));
            carpetBuilder.put(color, getBlock(color, "carpet"));
            concreteBuilder.put(color, getBlock(color, "concrete"));
            concretePowderBuilder.put(color, getBlock(color, "concrete_powder"));
            shulkerBoxBuilder.put(color, getBlock(color, "shulker_box"));
            candleBuilder.put(color, getBlock(color, "candle"));
        }
        GLASS_MAP = glassBuilder.build();
        GLASS_PANE_MAP = glassPaneBuilder.build();
        TERRACOTTA_MAP = terracottaBuilder.build();
        WOOL_MAP = woolBuilder.build();
        CARPET_MAP = carpetBuilder.build();
        CONCRETE_MAP = concreteBuilder.build();
        CONCRETE_POWDER_MAP = concretePowderBuilder.build();
        SHULKER_BOX_MAP = shulkerBoxBuilder.build();
        CANDLE_MAP = candleBuilder.build();
    }

    private final Supplier<ItemStack> empty;
    private final DyeColor color;
    public final int totalUses;
    private final IntIntPair durabilityBarColors;

    public ColorSprayBehaviour(Supplier<ItemStack> empty, int totalUses, int color) {
        this.empty = empty;
        DyeColor[] colors = DyeColor.values();
        this.color = color >= colors.length || color < 0 ? null : colors[color];
        // default to a gray color if this.color is null (like for solvent spray)
        int colorValue = this.color == null ? 0x969696 : this.color.getTextColor();
        this.totalUses = totalUses;
        this.durabilityBarColors = GradientUtil.getGradient(colorValue, 10);
    }

    @Override
    public float getDurabilityForDisplay(ItemStack stack) {
        return (float) getUsesLeft(stack) / totalUses;
    }

    @Override
    public int getMaxDurability(ItemStack stack) {
        return totalUses;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float f = Math.max(0.0F, getDurabilityForDisplay(stack));
        return mixColors(f, durabilityBarColors.leftInt(), durabilityBarColors.rightInt());
    }

    @Nullable
    @Override
    public IntIntPair getDurabilityColorsForDisplay(ItemStack itemStack) {
        return durabilityBarColors;
    }

    private static int mixColors(float ratio, int... colors) {
        int r = 0, g = 0, b = 0;
        ratio = ratio * (1.0f / colors.length);
        for (int color : colors) {
            r += FastColor.ARGB32.red(color) * ratio;
            g += FastColor.ARGB32.green(color) * ratio;
            b += FastColor.ARGB32.blue(color) * ratio;
        }
        return FastColor.ARGB32.color(255, r, g, b);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        int remainingUses = getUsesLeft(stack);
        if (color != null) {
            tooltipComponents
                    .add(Component.translatable("behaviour.paintspray." + this.color.getSerializedName() + ".tooltip"));
        } else {
            tooltipComponents.add(Component.translatable("behaviour.paintspray.solvent.tooltip"));
        }
        tooltipComponents.add(Component.translatable("behaviour.paintspray.uses", remainingUses));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack itemStack, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        if (player == null) {
            return InteractionResult.PASS;
        }

        int maxBlocksToRecolor = player.isShiftKeyDown() ? GTPMConfigHolder.INSTANCE.tools.sprayCanChainLength : 1;

        BlockEntity first = level.getBlockEntity(pos);
        if (first == null || !handleSpecialBlockEntities(first, maxBlocksToRecolor, context)) {
            handleBlocks(pos, maxBlocksToRecolor, context);
        }
        GTSoundEntries.SPRAY_CAN_TOOL.play(level, null, player.position(), 1.0f, 1.0f);
        return InteractionResult.SUCCESS;
    }

    private static boolean paintPaintable(IPaintable paintable, DyeColor color) {
        if (color == null) {
            if (!paintable.isPainted()) {
                return false;
            }
            paintable.setPaintingColor(IPaintable.UNPAINTED_COLOR);
        } else if (paintable.getPaintingColor() != color.getMapColor().col) {
            paintable.setPaintingColor(color.getMapColor().col);
        } else {
            return false;
        }
        return true;
    }

    @SuppressWarnings({ "rawtypes", "DataFlowIssue" })
    private boolean handleSpecialBlockEntities(BlockEntity first, int limit, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return false;
        }
        if (GTPM.MODS.AE2.isLoaded() && AE2CallWrapper.isColorable(first)) {
            Set<? extends IColorableBlockEntity> collected;
            if (first instanceof CableBusBlockEntity) {
                collected = AE2CallWrapper.collect(first, limit);
            } else {
                collected = Set.of((IColorableBlockEntity) first);
            }
            var ae2Color = color == null ? AEColor.TRANSPARENT : AEColor.values()[color.ordinal()];
            for (var c : collected) {
                if (c.getColor() == ae2Color) {
                    continue;
                }
                c.recolourBlock(context.getClickedFace(), ae2Color, player);
                if (!useItemDurability(player, context.getHand(), context.getItemInHand(), ItemStack.EMPTY)) {
                    break;
                }
            }
        } else if (first instanceof IPipeNode pipe) {
            Level level = first.getLevel();
            if (level == null) return true;
            var collected = BlockSearch.conditionalSearch(pipe, neighbor -> neighbor.getBlockPos().asLong(),
                    pos -> level.getBlockEntity(BlockPos.of(pos)) instanceof IPipeNode neighbor ? neighbor : null,
                    gtPipePredicate, limit, limit * 6);
            paintPaintables(collected, context);
        } else if (first instanceof IPaintable paintable) {
            Level level = first.getLevel();
            if (level == null) return true;
            var collected = BlockSearch.conditionalSearch(paintable,
                    neighbor -> ((BlockEntity) neighbor).getBlockPos().asLong(),
                    pos -> level.getBlockEntity(BlockPos.of(pos)) instanceof IPaintable neighbor ? neighbor : null,
                    paintablePredicate, limit, limit * 6);
            paintPaintables(collected, context);
        } else if (first instanceof ShulkerBoxBlockEntity shulkerBox) {
            Level level = first.getLevel();
            CompoundTag tag = shulkerBox.saveWithoutMetadata(level.registryAccess());
            BlockPos pos = first.getBlockPos();
            recolorBlockNoState(SHULKER_BOX_MAP, color, level, pos, Blocks.SHULKER_BOX);
            if (level.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity newShulker) {
                newShulker.loadFromTag(tag, level.registryAccess());
            }
        } else {
            return false;
        }
        return true;
    }

    private void handleBlocks(BlockPos start, int limit, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return;
        }
        ItemStack stack = context.getItemInHand();
        var collected = BreadthFirstBlockSearch
                .conditionalBlockPosSearch(start,
                        (parent, child) -> parent == null ||
                                level.getBlockState(child).is(level.getBlockState(parent).getBlock()),
                        limit, limit * 6);
        for (var pos : collected) {
            if (!tryPaintBlock(level, pos)) {
                break;
            }
            if (!useItemDurability(player, context.getHand(), stack, empty.get())) {
                break;
            }
        }
    }

    private <T extends IPaintable> void paintPaintables(Set<T> paintables, UseOnContext context) {
        for (var c : paintables) {
            if (!paintPaintable(c, color)) {
                continue;
            }
            // noinspection DataFlowIssue
            if (!useItemDurability(context.getPlayer(), context.getHand(), context.getItemInHand(), ItemStack.EMPTY)) {
                break;
            }
        }
    }

    private boolean tryPaintBlock(Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        Block block = blockState.getBlock();
        if (color == null) {
            return tryStripBlockColor(level, pos, block);
        }
        return recolorBlockState(level, pos, color) || tryPaintSpecialBlock(level, pos, block);
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static boolean recolorBlockState(Level level, BlockPos pos, DyeColor color) {
        BlockState state = level.getBlockState(pos);
        for (Property property : state.getProperties()) {
            if (property.getValueClass() == DyeColor.class) {
                level.setBlockAndUpdate(pos, state.setValue(property, color));
                return true;
            }
        }
        return false;
    }

    private boolean tryPaintSpecialBlock(Level world, BlockPos pos, Block block) {
        if (block.defaultBlockState().is(Tags.Blocks.GLASS_BLOCKS)) {
            if (recolorBlockNoState(GLASS_MAP, this.color, world, pos, Blocks.GLASS)) {
                return true;
            }
        }
        if (block.defaultBlockState().is(Tags.Blocks.GLASS_PANES)) {
            if (recolorBlockNoState(GLASS_PANE_MAP, this.color, world, pos, Blocks.GLASS_PANE)) {
                return true;
            }
        }
        if (block.defaultBlockState().is(BlockTags.TERRACOTTA)) {
            if (recolorBlockNoState(TERRACOTTA_MAP, this.color, world, pos, Blocks.TERRACOTTA)) {
                return true;
            }
        }
        if (block.defaultBlockState().is(BlockTags.WOOL)) {
            if (recolorBlockNoState(WOOL_MAP, this.color, world, pos)) {
                return true;
            }
        }
        if (block.defaultBlockState().is(BlockTags.WOOL_CARPETS)) {
            if (recolorBlockNoState(CARPET_MAP, this.color, world, pos)) {
                return true;
            }
        }
        if (block.defaultBlockState().is(Tags.Blocks.CONCRETES)) {
            if (recolorBlockNoState(CONCRETE_MAP, this.color, world, pos)) {
                return true;
            }
        }
        if (block.defaultBlockState().is(BlockTags.CONCRETE_POWDER)) {
            if (recolorBlockNoState(CONCRETE_POWDER_MAP, this.color, world, pos)) {
                return true;
            }
        }
        if (block.defaultBlockState().is(BlockTags.CANDLES)) {
            if (recolorBlockNoState(CANDLE_MAP, this.color, world, pos)) {
                return true;
            }
        }
        return false;
    }

    private static boolean recolorBlockNoState(Map<DyeColor, Block> map, DyeColor color, Level world, BlockPos pos) {
        return recolorBlockNoState(map, color, world, pos, null);
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static boolean recolorBlockNoState(Map<DyeColor, Block> map, @Nullable DyeColor color,
                                               Level level, BlockPos pos, Block defaultBlock) {
        Block newBlock = map.getOrDefault(color, defaultBlock);
        if (newBlock == Blocks.AIR) newBlock = defaultBlock;

        BlockState old = level.getBlockState(pos);
        if (newBlock != null && newBlock != old.getBlock()) {
            BlockState state = newBlock.defaultBlockState();
            for (Property property : old.getProperties()) {
                if (!state.hasProperty(property)) continue;
                state.setValue(property, old.getValue(property));
            }
            level.setBlockAndUpdate(pos, state);
            return true;
        }
        return false;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static boolean tryStripBlockColor(Level world, BlockPos pos, Block block) {
        // MC special cases
        if (block instanceof StainedGlassBlock) {
            world.setBlockAndUpdate(pos, Blocks.GLASS.defaultBlockState());
            return true;
        }
        if (block instanceof StainedGlassPaneBlock) {
            world.setBlockAndUpdate(pos, Blocks.GLASS_PANE.defaultBlockState());
            return true;
        }
        if (block.defaultBlockState().is(BlockTags.TERRACOTTA) && block != Blocks.TERRACOTTA) {
            world.setBlockAndUpdate(pos, Blocks.TERRACOTTA.defaultBlockState());
            return true;
        }
        if (block.defaultBlockState().is(BlockTags.WOOL) && block != Blocks.WHITE_WOOL) {
            world.setBlockAndUpdate(pos, Blocks.WHITE_WOOL.defaultBlockState());
            return true;
        }
        if (block.defaultBlockState().is(BlockTags.WOOL_CARPETS) && block != Blocks.WHITE_CARPET) {
            world.setBlockAndUpdate(pos, Blocks.WHITE_CARPET.defaultBlockState());
            return true;
        }
        if (block.defaultBlockState().is(Tags.Blocks.CONCRETES) && block != Blocks.WHITE_CONCRETE) {
            world.setBlockAndUpdate(pos, Blocks.WHITE_CONCRETE.defaultBlockState());
            return true;
        }
        if (block.defaultBlockState().is(BlockTags.CONCRETE_POWDER) && block != Blocks.WHITE_CONCRETE_POWDER) {
            world.setBlockAndUpdate(pos, Blocks.WHITE_CONCRETE_POWDER.defaultBlockState());
            return true;
        }
        if (block.defaultBlockState().is(BlockTags.CANDLES) && block != Blocks.WHITE_CANDLE) {
            recolorBlockNoState(CANDLE_MAP, DyeColor.WHITE, world, pos);
            return true;
        }
        // General case
        BlockState state = world.getBlockState(pos);
        for (Property prop : state.getProperties()) {
            if (prop.getValueClass() == DyeColor.class) {
                BlockState defaultState = block.defaultBlockState();
                DyeColor defaultColor = DyeColor.WHITE;
                try {
                    // try to read the default color value from the default state instead of just
                    // blindly setting it to default state, and potentially resetting other values
                    defaultColor = (DyeColor) defaultState.getValue(prop);
                } catch (IllegalArgumentException ignored) {
                    // no default color, we may have to fallback to WHITE here
                    // other mods that have custom behavior can be done as
                    // special cases above on a case-by-case basis
                }
                recolorBlockState(world, pos, defaultColor);
                return true;
            }
        }

        return false;
    }

    public boolean useItemDurability(Player player, InteractionHand hand, ItemStack stack, ItemStack replacementStack) {
        int usesLeft = getUsesLeft(stack);
        if (!player.isCreative()) {
            if (--usesLeft <= 0) {
                if (replacementStack.isEmpty()) {
                    // if replacement stack is empty, just shrink resulting stack
                    stack.shrink(1);
                } else {
                    // otherwise, update held item to replacement stack
                    player.setItemInHand(hand, replacementStack);
                }
                return false;
            }
            setUsesLeft(stack, usesLeft);
        }
        return true;
    }

    public final int getUsesLeft(ItemStack stack) {
        return totalUses - stack.getOrDefault(DataComponents.DAMAGE, 0);
    }

    public void setUsesLeft(ItemStack itemStack, int usesLeft) {
        itemStack.set(DataComponents.DAMAGE, totalUses - usesLeft);
    }

    private static final TriPredicate<IPaintable, IPaintable, Direction> paintablePredicate = (parent, child, dir) -> {
        if (parent == null) return true;
        if (!parent.getClass().equals(child.getClass())) {
            return false;
        }
        return parent.getPaintingColor() == child.getPaintingColor();
    };

    @SuppressWarnings("rawtypes")
    private static final TriPredicate<IPipeNode, IPipeNode, Direction> gtPipePredicate = (parent, child, direction) -> {
        if (parent == null) return true;
        if (!paintablePredicate.test(parent, child, direction)) {
            return false;
        }
        return parent.isConnected(direction) && child.isConnected(direction.getOpposite());
    };

    private static class AE2CallWrapper {

        static Set<CableBusBlockEntity> collect(BlockEntity first, int limit) {
            Level level = first.getLevel();
            if (level == null) return Set.of();
            return BlockSearch.conditionalSearch((CableBusBlockEntity) first, cable -> cable.getBlockPos().asLong(),
                    pos -> level.getBlockEntity(BlockPos.of(pos)) instanceof CableBusBlockEntity cable ? cable : null,
                    AE2CallWrapper::ae2CablePredicate,
                    limit, limit * 6);
        }

        static boolean isColorable(BlockEntity be) {
            return be instanceof IColorableBlockEntity;
        }

        static boolean ae2CablePredicate(CableBusBlockEntity parent, CableBusBlockEntity child, Direction direction) {
            if (parent == null) return true;
            Direction childDirection = direction.getOpposite();
            return parent.getPart(direction) == null && parent.getCableConnectionType(direction).isValid() &&
                    child.getPart(childDirection) == null && child.getCableConnectionType(childDirection).isValid() &&
                    parent.getColor() == child.getColor();
        }
    }
}
