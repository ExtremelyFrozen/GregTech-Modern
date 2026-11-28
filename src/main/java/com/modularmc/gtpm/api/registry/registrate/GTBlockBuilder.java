package com.modularmc.gtpm.api.registry.registrate;

import com.modularmc.gtpm.api.registry.registrate.provider.GTBlockstateProvider;
import com.modularmc.gtpm.api.tooltip.ItemTooltipRegistry;
import com.modularmc.gtpm.api.tooltip.TipSpec;

import com.modularmc.registrate.AbstractRegistrate;
import com.modularmc.registrate.builders.BlockBuilder;
import com.modularmc.registrate.builders.BlockEntityBuilder;
import com.modularmc.registrate.builders.ItemBuilder;
import com.modularmc.registrate.builders.base.BuilderCallback;
import com.modularmc.registrate.localization.LocalizationDeclaration;
import com.modularmc.registrate.providers.DataGenContext;
import com.modularmc.registrate.providers.core.GeneratorType;
import com.modularmc.registrate.providers.core.ProviderType;
import com.modularmc.registrate.providers.generators.RegistrateBlockModelGenerator;
import com.modularmc.registrate.providers.generators.RegistrateRecipeProvider;
import com.modularmc.registrate.providers.loot.RegistrateBlockLootTables;
import com.modularmc.registrate.util.nullness.*;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class GTBlockBuilder<T extends Block, P> extends BlockBuilder<T, P> {

    private final TipSpec.Builder tips = TipSpec.builder();

    // spotless:off
    public static <T extends Block, P> GTBlockBuilder<T, P> createGTBlock(AbstractRegistrate<?> owner, P parent, String name,
                                                                   BuilderCallback callback,
                                                                   NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return new GTBlockBuilder<>(owner, parent, name, callback, factory, BlockBehaviour.Properties::of)
                .defaultBlockstate().defaultLoot().defaultLang();
    }

    protected GTBlockBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                             NonNullFunction<BlockBehaviour.Properties, T> factory,
                             NonNullSupplier<BlockBehaviour.Properties> initialProperties) {
        super(owner, parent, name, callback, factory, initialProperties);
    }

    public GTBlockBuilder<T, P> tips(TipSpec spec) {
        tips.include(spec);
        return this;
    }

    @Override
    public <I extends Item> ItemBuilder<I, BlockBuilder<T, P>> item(
                                                                   NonNullBiFunction<? super T, Item.Properties, ? extends I> factory) {
        ItemBuilder<I, BlockBuilder<T, P>> item = super.item(factory);
        TipSpec spec = tips.build();
        if (spec != TipSpec.EMPTY) item.onRegister(registered -> ItemTooltipRegistry.register(registered, spec));
        return item;
    }

    public GTBlockBuilder<T, P> exBlockstate(NonNullBiConsumer<DataGenContext<Block, ? extends Block>, GTBlockstateProvider> cons) {
        return setDataGeneric(ProviderType.BLOCKSTATE, (ctx, prov) -> cons.accept(ctx, (GTBlockstateProvider) prov));
    }

    public GTBlockBuilder<T, P> gtBlockstate(NonNullBiConsumer<DataGenContext<Block, ? extends T>, GTBlockstateProvider> cons) {
        return setData(ProviderType.BLOCKSTATE, (ctx, prov) -> cons.accept(ctx, (GTBlockstateProvider) prov));
    }

    // region default overrides

    @Override
    public GTBlockBuilder<T, P> properties(NonNullUnaryOperator<BlockBehaviour.Properties> func) {
        return (GTBlockBuilder<T, P>) super.properties(func);
    }

    @Override
    public GTBlockBuilder<T, P> initialProperties(NonNullSupplier<? extends Block> block) {
        return (GTBlockBuilder<T, P>) super.initialProperties(block);
    }

    @Override
    public GTBlockBuilder<T, P> addLayer(Supplier<Supplier<RenderType>> layer) {
        return (GTBlockBuilder<T, P>) super.addLayer(layer);
    }

    @Override
    public GTBlockBuilder<T, P> simpleItem() {
        return (GTBlockBuilder<T, P>) super.simpleItem();
    }

    @Override
    public <BE extends BlockEntity> GTBlockBuilder<T, P> simpleBlockEntity(BlockEntityBuilder.BlockEntityFactory<BE> factory) {
        return (GTBlockBuilder<T, P>) super.simpleBlockEntity(factory);
    }

    @Override
    public <BE extends BlockEntity> BlockEntityBuilder<BE, BlockBuilder<T, P>> blockEntity(BlockEntityBuilder.BlockEntityFactory<BE> factory) {
        return super.blockEntity(factory);
    }

    @Override
    public GTBlockBuilder<T, P> color(NonNullSupplier<Supplier<BlockColor>> colorHandler) {
        return (GTBlockBuilder<T, P>) super.color(colorHandler);
    }

    @Override
    public GTBlockBuilder<T, P> defaultBlockstate() {
        return (GTBlockBuilder<T, P>) super.defaultBlockstate();
    }

    @Override
    public GTBlockBuilder<T, P> blockstate(NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockModelGenerator>> cons) {
        return (GTBlockBuilder<T, P>) super.blockstate(cons);
    }

    public GTBlockBuilder<T, P> blockstate(NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockModelGenerator> cons) {
        return blockstate(() -> cons);
    }

    @Override
    public GTBlockBuilder<T, P> defaultLang() {
        return (GTBlockBuilder<T, P>) super.defaultLang();
    }

    @Override
    public GTBlockBuilder<T, P> lang(String name) {
        return (GTBlockBuilder<T, P>) super.lang(name);
    }

    @Override
    public GTBlockBuilder<T, P> localization(Consumer<LocalizationDeclaration.Builder> configure) {
        return (GTBlockBuilder<T, P>) super.localization(configure);
    }

    @Override
    public GTBlockBuilder<T, P> defaultLoot() {
        return (GTBlockBuilder<T, P>) super.defaultLoot();
    }

    @Override
    public GTBlockBuilder<T, P> loot(NonNullBiConsumer<RegistrateBlockLootTables, T> cons) {
        return (GTBlockBuilder<T, P>) super.loot(cons);
    }

    @Override
    public GTBlockBuilder<T, P> recipe(NonNullBiConsumer<DataGenContext<Block, T>, RegistrateRecipeProvider> cons) {
        return (GTBlockBuilder<T, P>) super.recipe(cons);
    }

    // why is it final >:(
    // @SafeVarargs
    // public final BlockBuilder<T, P> tag(TagKey<Block>... tags) {
    //     return tag(ProviderType.BLOCK_TAGS, tags);
    // }

    public <D> GTBlockBuilder<T, P> setDataGeneric(GeneratorType<? extends D> type, NonNullBiConsumer<DataGenContext<Block, ? extends Block>, D> cons) {
        return setData(type, cons::accept);
    }

    @Override
    public <D> GTBlockBuilder<T, P> setData(GeneratorType<? extends D> type, NonNullBiConsumer<DataGenContext<Block, T>, D> cons) {
        return (GTBlockBuilder<T, P>) super.setData(type, cons);
    }

    // spotless:on
    // endregion
}
