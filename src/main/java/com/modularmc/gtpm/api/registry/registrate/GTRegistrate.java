package com.modularmc.gtpm.api.registry.registrate;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.block.MetaMachineBlock;
import com.modularmc.gtpm.api.blockentity.BlockEntityCreationInfo;
import com.modularmc.gtpm.api.capability.recipe.RecipeCapability;
import com.modularmc.gtpm.api.cover.CoverDefinition;
import com.modularmc.gtpm.api.data.DimensionMarker;
import com.modularmc.gtpm.api.data.chemical.Element;
import com.modularmc.gtpm.api.data.chemical.material.Material;
import com.modularmc.gtpm.api.data.tag.TagPrefix;
import com.modularmc.gtpm.api.data.worldgen.GTOreDefinition;
import com.modularmc.gtpm.api.data.worldgen.bedrockfluid.BedrockFluidDefinition;
import com.modularmc.gtpm.api.item.MetaMachineItem;
import com.modularmc.gtpm.api.item.tool.behavior.ToolBehaviorType;
import com.modularmc.gtpm.api.machine.MachineDefinition;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.machine.MultiblockMachineDefinition;
import com.modularmc.gtpm.api.multiblock.autobuild.MaterialSources;
import com.modularmc.gtpm.api.multiblock.structurepredicate.PredicateType;
import com.modularmc.gtpm.api.multiblock.structurepredicate.StructurePredicateType;
import com.modularmc.gtpm.api.recipe.GTRecipeType;
import com.modularmc.gtpm.api.recipe.category.GTRecipeCategory;
import com.modularmc.gtpm.api.recipe.chance.logic.ChanceLogic;
import com.modularmc.gtpm.api.recipe.condition.RecipeConditionType;
import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.api.registry.registrate.provider.GTLanguageProvider;
import com.modularmc.gtpm.api.tooltip.TipSpec;

import com.modularmc.registrate.AbstractRegistrate;
import com.modularmc.registrate.builders.base.Builder;
import com.modularmc.registrate.builders.base.NoConfigBuilder;
import com.modularmc.registrate.localization.LocalizationDeclaration;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.TranslationKey;
import com.modularmc.registrate.providers.RegistrateLangProvider;
import com.modularmc.registrate.providers.core.GeneratorType;
import com.modularmc.registrate.providers.core.ProviderType;
import com.modularmc.registrate.util.entry.ItemEntry;
import com.modularmc.registrate.util.entry.RegistryEntry;
import com.modularmc.registrate.util.nullness.NonNullFunction;
import com.modularmc.registrate.util.nullness.NonNullSupplier;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class GTRegistrate extends AbstractRegistrate<GTRegistrate> {

    private static final Map<String, GTRegistrate> EXISTING_REGISTRATES = new ConcurrentHashMap<>();

    private final AtomicBoolean registered = new AtomicBoolean(false);
    private final Map<String, LocalizationDeclaration> defaultLocalizations = new Object2ObjectLinkedOpenHashMap<>();
    private @Nullable PackOutput languageOutput;
    private @Nullable ResourceKey<CreativeModeTab> defaultItemTab = CreativeModeTabs.SEARCH;

    protected GTRegistrate(String modId) {
        super(modId);
        sourceLocale(MinecraftLocale.EN_US);
    }

    public ResourceLocation makeResourceLocation(String path) {
        return ResourceLocation.fromNamespaceAndPath(this.getModid(), path);
    }

    /**
     * Get or create a new {@link GTRegistrate} and register event listeners for registration and data generation.
     * A new {@code GTRegistrate} instance is only made if one doesn't already exist in the cache.
     *
     * @param modId The mod ID for which objects will be registered
     * @return The {@link GTRegistrate} instance
     */
    public static GTRegistrate create(String modId) {
        return create(modId, true);
    }

    /**
     * Get or create a new {@link GTRegistrate} and conditionally register event listeners.
     * A new {@code GTRegistrate} instance is only made if one doesn't already exist in the cache.
     * <br>
     * Note that if you do not allow event listeners to be registered automatically, you <strong>must</strong>
     * call {@link #registerEventListeners(IEventBus)} yourself with your {@link IEventBus mod event bus}.
     *
     * @param modId          The mod ID for which objects will be registered
     * @param registerEvents Whether to register required event listeners.
     * @return The {@link GTRegistrate} instance
     */
    public static GTRegistrate create(String modId, boolean registerEvents) {
        GTRegistrate registrate = EXISTING_REGISTRATES.computeIfAbsent(modId, GTRegistrate::new);
        if (registerEvents) {
            ModList.get().getModContainerById(modId).map(ModContainer::getEventBus)
                    .ifPresentOrElse(registrate::registerEventListeners,
                            () -> GTPM.LOGGER.error("No mod event bus for GTRegistrate namespace {}", modId));
        }
        return registrate;
    }

    /**
     * Gets a material namespace's Registrate. CommonProxy binds it to the owning mod bus after material registration.
     *
     * @param modId The mod ID for which objects will be registered
     * @return The {@link GTRegistrate} instance
     */
    @ApiStatus.Internal
    public static GTRegistrate createIgnoringListenerErrors(String modId) {
        return create(modId, false);
    }

    @Override
    public GTRegistrate registerEventListeners(IEventBus bus) {
        if (registered.getAndSet(true)) {
            // early exit if event listeners are already registered
            return this;
        }
        return super.registerEventListeners(bus);
    }

    @Override
    protected void onData(GatherDataEvent event) {
        languageOutput = event.getGenerator().getPackOutput();
        super.onData(event);
    }

    /**
     * Records the first default for a material or one of its tags during registration in a DataGen run.
     * Language callbacks can replace the default before RegistrateLib resolves the declarations.
     */
    @ApiStatus.Internal
    public void addDefaultLocalization(String key, Supplier<LocalizationDeclaration> declaration) {
        defaultLocalizations.computeIfAbsent(key, ignored -> declaration.get());
    }

    @Override
    public <T> void genData(GeneratorType<? extends T> type, T generator) {
        if (type == ProviderType.LANG && generator instanceof RegistrateLangProvider language &&
                languageOutput != null) {
            // Preserve addon replacements before Registrate-Lib checks for conflicting declarations.
            var staged = new GTLanguageProvider(this, languageOutput);
            defaultLocalizations
                    .forEach((key, declaration) -> GTLanguageProvider.addLocalization(staged, this, key, declaration));
            super.genData(ProviderType.LANG, staged);
            staged.submitTo(language);
            return;
        }
        super.genData(type, generator);
    }

    protected <P> NoConfigBuilder<CreativeModeTab, CreativeModeTab, P> createCreativeModeTab(P parent, String name,
                                                                                             Consumer<CreativeModeTab.Builder> config) {
        return this.generic(parent, name, Registries.CREATIVE_MODE_TAB, () -> {
            var builder = CreativeModeTab.builder()
                    .icon(() -> getAll(Registries.ITEM).stream().findFirst().map(ItemEntry::cast)
                            .map(ItemEntry::asStack).orElse(new ItemStack(Items.AIR)));
            config.accept(builder);
            return builder.build();
        });
    }

    public <DEFINITION extends MachineDefinition> MachineBuilder<DEFINITION, ?> machine(String name,
                                                                                        Function<ResourceLocation, DEFINITION> definitionFactory,
                                                                                        BiFunction<BlockBehaviour.Properties, DEFINITION, MetaMachineBlock> blockFactory,
                                                                                        BiFunction<MetaMachineBlock, Item.Properties, MetaMachineItem> itemFactory,
                                                                                        Function<BlockEntityCreationInfo, MetaMachine> blockEntityFactory) {
        return new MachineBuilder<>(this, name, definitionFactory,
                blockFactory, itemFactory, blockEntityFactory);
    }

    public MachineBuilder<MachineDefinition, ?> machine(String name,
                                                        Function<BlockEntityCreationInfo, MetaMachine> blockEntityFactory) {
        return new MachineBuilder<>(this, name, MachineDefinition::new,
                MetaMachineBlock::new, MetaMachineItem::new, blockEntityFactory);
    }

    public MultiblockMachineBuilder<MultiblockMachineDefinition, ?> multiblock(String name,
                                                                               BiFunction<BlockBehaviour.Properties, MultiblockMachineDefinition, MetaMachineBlock> blockFactory,
                                                                               BiFunction<MetaMachineBlock, Item.Properties, MetaMachineItem> itemFactory,
                                                                               Function<BlockEntityCreationInfo, MetaMachine> blockEntityFactory) {
        return new MultiblockMachineBuilder<>(this, name,
                blockFactory, itemFactory, blockEntityFactory);
    }

    public MultiblockMachineBuilder<MultiblockMachineDefinition, ?> multiblock(String name,
                                                                               Function<BlockEntityCreationInfo, MetaMachine> blockEntityFactory) {
        return new MultiblockMachineBuilder<>(this, name, MetaMachineBlock::new, MetaMachineItem::new,
                blockEntityFactory);
    }

    /** Starts a structure predicate and its runtime compiler under this mod's namespace. */
    public StructurePredicateType.Builder structurePredicate(String name) {
        return new StructurePredicateType.Builder(this, name);
    }

    public GTRegistryEntryBuilder.Definition<PredicateType<?>> predicate(String name) {
        return registryEntry(name, GTRegistries.PREDICATE_TYPES);
    }

    /**
     * Creates a material-source registration under this mod's namespace. Lower priorities supply materials first
     * and receive returned materials last.
     */
    public MaterialSources.Builder materialSource(String name) {
        return new MaterialSources.Builder(this, name, 0);
    }

    /** Declares an ore vein key in this mod's namespace for use during datapack bootstrap. */
    public DatapackKeyBuilder<GTOreDefinition> oreVein(String name) {
        return datapackKey(GTRegistries.ORE_VEIN_REGISTRY, name);
    }

    /** Declares a bedrock fluid key in this mod's namespace for use during datapack bootstrap. */
    public DatapackKeyBuilder<BedrockFluidDefinition> bedrockFluid(String name) {
        return datapackKey(GTRegistries.BEDROCK_FLUID_REGISTRY, name);
    }

    /** Declares an ID for an entry bound later by the corresponding datapack bootstrap. */
    public <T> DatapackKeyBuilder<T> datapackKey(ResourceKey<? extends Registry<T>> registry, String name) {
        return new DatapackKeyBuilder<>(this, ResourceKey.create(registry, makeResourceLocation(name)));
    }

    public DatapackKeyBuilder<DamageType> damageType(String name) {
        var type = ResourceKey.create(Registries.DAMAGE_TYPE, makeResourceLocation(name));
        return new DatapackKeyBuilder<>(this, type, type.location().toLanguageKey("death.attack"));
    }

    public DatapackKeyBuilder.JukeboxSongBuilder jukeboxSong(String name) {
        return new DatapackKeyBuilder.JukeboxSongBuilder(this,
                ResourceKey.create(Registries.JUKEBOX_SONG, makeResourceLocation(name)));
    }

    /** Starts a recipe type declaration in this mod's namespace. */
    public GTRecipeType.Builder recipeType(String name) {
        return new GTRecipeType.Builder(this, name);
    }

    /** Starts a category with a name independent of the recipe type's default category. */
    public GTRecipeCategory.Builder recipeCategory(String name) {
        return new GTRecipeCategory.Builder(this, makeResourceLocation(name));
    }

    /** Starts a definition that can be referenced before the registry event. */
    public <R> GTRegistryEntryBuilder.Definition<R> registryEntry(String name, Registry<R> registry) {
        var id = makeResourceLocation(name);
        return new GTRegistryEntryBuilder.Definition<>(this, registry, id,
                id.toLanguageKey(registry.key().location().getPath()));
    }

    public RecipeConditionType.Builder recipeCondition(String name) {
        return new RecipeConditionType.Builder(this, makeResourceLocation(name));
    }

    /** Declares translations shared by recipe conditions or supplied for an optional integration. */
    public GTRegistrate recipeConditionLocalization(String path, Consumer<LocalizationDeclaration.Builder> configure) {
        addLocalization(new TranslationKey(getModid(), "recipe.condition." + path), configure);
        return this;
    }

    public GTRegistryEntryBuilder.Definition<RecipeCapability<?>> recipeCapability(String name) {
        return registryEntry(name, GTRegistries.RECIPE_CAPABILITIES);
    }

    public GTRegistryEntryBuilder.Definition<ChanceLogic> chanceLogic(String name) {
        var id = makeResourceLocation(name);
        return new GTRegistryEntryBuilder.Definition<>(this, GTRegistries.CHANCE_LOGICS, id,
                id.getNamespace() + ".chance_logic." + id.getPath());
    }

    public CoverDefinition.Builder cover(String name) {
        return new CoverDefinition.Builder(this, makeResourceLocation(name));
    }

    /** Uses the dimension's registry ID so consumers can resolve the marker by dimension. */
    public DimensionMarker.Builder dimensionMarker(ResourceKey<Level> dimension) {
        return new DimensionMarker.Builder(this, dimension);
    }

    public Element.Builder element(String name) {
        return new Element.Builder(this, name);
    }

    /** Starts a material declaration in this mod's namespace. */
    public Material.Builder material(String name) {
        return new Material.Builder(this, name);
    }

    /** Starts a material prefix using the shared prefix IDs used by the material codecs. */
    public TagPrefix tagPrefix(String name) {
        return new TagPrefix(this, name);
    }

    public GTRegistryEntryBuilder.Definition<ToolBehaviorType<?>> toolBehavior(String name) {
        return registryEntry(name, GTRegistries.TOOL_BEHAVIORS);
    }

    public <T> DataComponentBuilder<T> dataComponent(String name) {
        return new DataComponentBuilder<>(this, name);
    }

    public record DataComponentBuilder<T>(GTRegistrate registrate, String name) {

        public NoConfigBuilder<DataComponentType<?>, DataComponentType<T>, GTRegistrate> properties(
                                                                                                    Consumer<DataComponentType.Builder<T>> configure) {
            return registrate.generic(name, Registries.DATA_COMPONENT_TYPE, () -> {
                var builder = DataComponentType.<T>builder();
                configure.accept(builder);
                return builder.build();
            });
        }
    }

    public SoundEntryBuilder sound(String name) {
        return sound(makeResourceLocation(name));
    }

    public SoundEntryBuilder sound(ResourceLocation name) {
        return new SoundEntryBuilder(this, name);
    }

    /** Declares bilingual tooltip lines using keys derived from this mod's namespace and the description. */
    public TipSpec tips(String name, BiConsumer<TipSpec.Builder, TipSpec.Text> define) {
        return TipSpec.localized(this, name, define);
    }

    /** Declares a tooltip line once for reuse with different values at machine registration. */
    public TipSpec.Template tipText(String name, Consumer<LocalizationDeclaration.Builder> configure) {
        return TipSpec.localizedText(this, name, configure);
    }

    @Override
    public GTRegistrate defaultCreativeTab(@Nullable ResourceKey<CreativeModeTab> key) {
        defaultItemTab = key;
        return super.defaultCreativeTab(key);
    }

    @Override
    public <T extends Item> GTItemBuilder<T, GTRegistrate> item(NonNullFunction<Item.Properties, T> factory) {
        return item(this, factory);
    }

    @Override
    public <T extends Item> GTItemBuilder<T, GTRegistrate> item(String name,
                                                                NonNullFunction<Item.Properties, T> factory) {
        return item(this, name, factory);
    }

    @Override
    public <T extends Item, P> GTItemBuilder<T, P> item(P parent, NonNullFunction<Item.Properties, T> factory) {
        return item(parent, currentName(), factory);
    }

    @Override
    public <T extends Item, P> GTItemBuilder<T, P> item(P parent, String name,
                                                        NonNullFunction<Item.Properties, T> factory) {
        return (GTItemBuilder<T, P>) entry(name, callback -> {
            var builder = new GTItemBuilder<>(this, parent, name, callback, factory);
            if (defaultItemTab != null) builder.tab(defaultItemTab);
            return builder;
        });
    }

    // Blocks
    @Override
    public <T extends Block> GTBlockBuilder<T, GTRegistrate> block(NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(this, factory);
    }

    @Override
    public <T extends Block> GTBlockBuilder<T, GTRegistrate> block(String name,
                                                                   NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(this, name, factory);
    }

    @Override
    public <T extends Block, P> GTBlockBuilder<T, P> block(P parent,
                                                           NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(parent, currentName(), factory);
    }

    @Override
    public <T extends Block, P> GTBlockBuilder<T, P> block(P parent, String name,
                                                           NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return (GTBlockBuilder<T, P>) entry(name,
                callback -> GTBlockBuilder.createGTBlock(this, parent, name, callback, factory));
    }

    private @Nullable RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> currentTab;
    private static final Map<RegistryEntry<?, ?>, RegistryEntry<CreativeModeTab, ? extends CreativeModeTab>> TAB_LOOKUP = new IdentityHashMap<>();

    public @Nullable RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> creativeModeTab() {
        return this.currentTab;
    }

    public void creativeModeTab(Supplier<RegistryEntry<CreativeModeTab, ? extends CreativeModeTab>> currentTab) {
        this.currentTab = currentTab.get();
    }

    public void resetCreativeModeTab() {
        this.currentTab = null;
    }

    public void creativeModeTab(RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> currentTab) {
        this.currentTab = currentTab;
    }

    public boolean isInCreativeTab(RegistryEntry<?, ?> entry,
                                   RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> tab) {
        return TAB_LOOKUP.get(entry) == tab;
    }

    public void setCreativeTab(RegistryEntry<?, ?> entry,
                               @Nullable RegistryEntry<CreativeModeTab, ? extends CreativeModeTab> tab) {
        TAB_LOOKUP.put(entry, tab);
    }

    @Override
    protected <R, T extends R> RegistryEntry<R, T> accept(String name, ResourceKey<? extends Registry<R>> type,
                                                          Builder<R, T, ?, ?> builder,
                                                          NonNullSupplier<? extends T> creator,
                                                          NonNullFunction<DeferredHolder<R, T>, ? extends RegistryEntry<R, T>> entryFactory) {
        RegistryEntry<R, T> entry = super.accept(name, type, builder, creator, entryFactory);

        if (this.currentTab != null) {
            TAB_LOOKUP.put(entry, this.currentTab);
        }

        return entry;
    }

    public <P> NoConfigBuilder<CreativeModeTab, CreativeModeTab, P> defaultCreativeTab(P parent, String name,
                                                                                       Consumer<CreativeModeTab.Builder> config) {
        return createCreativeModeTab(parent, name, config);
    }
}
