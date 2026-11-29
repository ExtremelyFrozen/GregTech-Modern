package com.modularmc.gtpm.api.recipe;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.capability.recipe.*;
import com.modularmc.gtpm.api.gui.SteamTexture;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.gui.texture.ProgressTexture;
import com.modularmc.gtpm.api.recipe.category.GTRecipeCategory;
import com.modularmc.gtpm.api.recipe.chance.boost.ChanceBoostFunction;
import com.modularmc.gtpm.api.recipe.lookup.RecipeAdditionHandler;
import com.modularmc.gtpm.api.recipe.lookup.RecipeDB;
import com.modularmc.gtpm.api.recipe.ui.GTRecipeTypeUI;
import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.api.registry.registrate.GTRegistrate;
import com.modularmc.gtpm.api.registry.registrate.provider.GTLanguageProvider;
import com.modularmc.gtpm.api.sound.SoundEntry;
import com.modularmc.gtpm.api.sync_system.FieldCodecs;
import com.modularmc.gtpm.common.recipe.condition.ResearchCondition;
import com.modularmc.gtpm.data.recipe.builder.GTRecipeBuilder;

import com.modularmc.mmclutils.utils.StringUtils;
import com.modularmc.registrate.localization.LocalizationDeclaration;
import com.modularmc.registrate.providers.core.ProviderType;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import it.unimi.dsi.fastutil.objects.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.*;

@Accessors(chain = true)
public class GTRecipeType implements RecipeType<GTRecipeDefinition> {

    public record Builder(GTRegistrate registrate, String name) {

        public GTRecipeType group(String group) {
            return new GTRecipeType(registrate, name, group);
        }
    }

    static {
        FieldCodecs.register(GTRecipeType.class, ResourceLocation.CODEC
                .xmap(id -> (GTRecipeType) BuiltInRegistries.RECIPE_TYPE.get(id), GTRecipeType::getRegistryName));
    }

    public static final String LANGUAGE_KEY_PATH = "recipe_type";

    private final GTRegistrate registrate;

    @Getter
    @Setter(onMethod_ = { @ApiStatus.Internal })
    public GTRecipeSerializer serializer;

    @Getter
    public final ResourceLocation registryName;
    public final String group;
    @Getter(onMethod_ = { @ApiStatus.Internal })
    private @Nullable LocalizationDeclaration localization;
    public final Object2IntSortedMap<RecipeCapability<?>> maxInputs = new Object2IntAVLTreeMap<>(
            RecipeCapability.COMPARATOR);
    public final Object2IntSortedMap<RecipeCapability<?>> maxOutputs = new Object2IntAVLTreeMap<>(
            RecipeCapability.COMPARATOR);
    @Getter
    @Setter
    private GTRecipeBuilder recipeBuilder;
    @Getter
    @Setter
    private ChanceBoostFunction chanceFunction = ChanceBoostFunction.NONE;
    @Getter
    @Setter
    private GTRecipeTypeUI recipeUI = new GTRecipeTypeUI(this);
    @Setter
    @Getter
    private GTRecipeType smallRecipeMap;
    @Setter
    @Getter
    @Nullable
    private Supplier<ItemStack> iconSupplier;
    @Nullable
    @Setter
    @Getter
    protected SoundEntry sound;
    @Getter
    protected List<Function<DataComponentMap, String>> dataInfos = new ArrayList<>();
    @Getter
    @Setter
    protected boolean isScanner;
    // Does this recipe type have a research item slot? If this is true you MUST create a custom UI.
    @Getter
    @Setter
    protected boolean hasResearchSlot;
    @Getter
    // Must be linked to keep JSON output stable.
    protected final Map<RecipeType<?>, List<RecipeHolder<GTRecipe>>> proxyRecipes = new Object2ObjectLinkedOpenHashMap<>();
    @Getter
    private final GTRecipeCategory category;
    @Getter
    private final Map<GTRecipeCategory, Set<GTRecipeDefinition>> categoryMap = new Object2ObjectOpenHashMap<>();
    private final Map<GTRecipeCategory, Set<GTRecipeDefinition>> clientCategoryMap = new Reference2ObjectOpenHashMap<>();
    /**
     * Prevents recipe-viewer reloads from appending the same synthetic display recipes to the current recipe
     * generation. The flag is reset after the client accepts a new recipe sync.
     */
    private boolean representativeRecipesBuilt;
    private final RecipeDB db = new RecipeDB();
    @ApiStatus.Internal
    @Getter
    private final RecipeAdditionHandler additionHandler = new RecipeAdditionHandler(db);
    @Setter
    @Getter
    private boolean offsetVoltageText = false;
    @Setter
    @Getter
    private int voltageTextOffset = 20;
    private final Map<String, Collection<GTRecipeDefinition>> researchEntries = new Object2ObjectOpenHashMap<>();
    private final Map<String, Collection<GTRecipeDefinition>> clientResearchEntries = new Object2ObjectOpenHashMap<>();
    @Getter
    private final List<ICustomRecipeLogic> customRecipeLogicRunners = new ArrayList<>();
    @Getter
    private int minRecipeConditions = 0;
    @Getter
    private int clientMinRecipeConditions;

    private GTRecipeType(GTRegistrate registrate, String name, String group) {
        this.registrate = registrate;
        this.registryName = registrate.makeResourceLocation(name);
        this.group = group;
        this.category = new GTRecipeCategory(this);
        recipeBuilder = new GTRecipeBuilder(registryName, this);
    }

    public GTRecipeType proxyRecipe(RecipeType<?> type) {
        proxyRecipes.putIfAbsent(type, new ArrayList<>());
        return this;
    }

    /** Publishes this type, its default category and its serializer through the GT registry lifecycle. */
    public GTRecipeType register() {
        GTRegistries.register(GTRegistries.RECIPE_CATEGORIES, category.registryKey, category);
        GTRegistries.register(BuiltInRegistries.RECIPE_TYPE, registryName, this);
        serializer = GTRegistries.register(BuiltInRegistries.RECIPE_SERIALIZER, registryName, new GTRecipeSerializer());
        if (GTPM.isDataGen() && localization != null) {
            registrate.addDataGeneratorFirst(ProviderType.LANG, provider -> {
                if (BuiltInRegistries.RECIPE_TYPE.get(registryName) == this) {
                    GTLanguageProvider.addLocalization(provider, registrate, getTranslationKey(), localization);
                }
            });
        }
        return this;
    }

    /** Declares the recipe browser name during recipe type registration. */
    public GTRecipeType localization(Consumer<LocalizationDeclaration.Builder> configure) {
        var text = new LocalizationDeclaration.Builder();
        configure.accept(text);
        localization = text.build();
        return this;
    }

    public GTRecipeType setMaxIOSize(int maxInputs, int maxOutputs, int maxFluidInputs, int maxFluidOutputs) {
        return setMaxSize(IO.IN, ItemRecipeCapability.CAP, maxInputs)
                .setMaxSize(IO.IN, FluidRecipeCapability.CAP, maxFluidInputs)
                .setMaxSize(IO.OUT, ItemRecipeCapability.CAP, maxOutputs)
                .setMaxSize(IO.OUT, FluidRecipeCapability.CAP, maxFluidOutputs);
    }

    public GTRecipeType setEUIO(IO io) {
        if (io.support(IO.IN)) {
            setMaxSize(IO.IN, EURecipeCapability.CAP, 1);
        }
        if (io.support(IO.OUT)) {
            setMaxSize(IO.OUT, EURecipeCapability.CAP, 1);
        }
        return this;
    }

    public GTRecipeType setMaxSize(IO io, RecipeCapability<?> cap, int max) {
        if (io == IO.IN || io == IO.BOTH) {
            maxInputs.put(cap, max);
        }
        if (io == IO.OUT || io == IO.BOTH) {
            maxOutputs.put(cap, max);
        }
        return this;
    }

    public GTRecipeType setSlotOverlay(boolean isOutput, boolean isFluid, IGuiTexture slotOverlay) {
        this.recipeUI.setSlotOverlay(isOutput, isFluid, slotOverlay);
        return this;
    }

    public GTRecipeType setSlotOverlay(boolean isOutput, boolean isFluid, boolean isLast, IGuiTexture slotOverlay) {
        this.recipeUI.setSlotOverlay(isOutput, isFluid, isLast, slotOverlay);
        return this;
    }

    public GTRecipeType setProgressBar(ProgressTexture progressBar) {
        this.recipeUI.setProgressBar(progressBar);
        return this;
    }

    public GTRecipeType setSteamProgressBar(SteamTexture progressBar, ProgressTexture.FillDirection moveType) {
        this.recipeUI.setSteamProgressBarTexture(progressBar);
        this.recipeUI.setSteamMoveType(moveType);
        return this;
    }

    public GTRecipeType setUiBuilder(BiConsumer<GTRecipeDefinition, UIElement> uiBuilder) {
        this.recipeUI.setUiBuilder((recipe, root, rootSize) -> uiBuilder.accept(recipe, root));
        return this;
    }

    public GTRecipeType setUiBuilder(GTRecipeTypeUI.RecipeUIBuilder uiBuilder) {
        this.recipeUI.setUiBuilder(uiBuilder);
        return this;
    }

    public GTRecipeType setMaxTooltips(int maxTooltips) {
        this.recipeUI.setMaxTooltips(maxTooltips);
        return this;
    }

    public GTRecipeType setXEIVisible(boolean XEIVisible) {
        this.category.setXEIVisible(XEIVisible);
        return this;
    }

    public GTRecipeType addDataInfo(Function<DataComponentMap, String> dataInfo) {
        this.dataInfos.add(dataInfo);
        return this;
    }

    public void setMinRecipeConditions(int n) {
        minRecipeConditions = Math.max(minRecipeConditions, n);
    }

    /**
     *
     * @param recipeLogic A function which is passed the normal findRecipe() result. Returns null if no valid recipe for
     *                    the custom logic is found.
     */
    public GTRecipeType addCustomRecipeLogic(ICustomRecipeLogic recipeLogic) {
        this.customRecipeLogicRunners.add(recipeLogic);
        return this;
    }

    @Override
    public String toString() {
        return registryName.toString();
    }

    public @NotNull Iterator<GTRecipe> searchRecipe(IRecipeCapabilityHolder holder, Predicate<GTRecipe> canHandle) {
        if (!holder.hasCapabilityProxies()) return Collections.emptyIterator();
        var iterator = db.iterator(holder, canHandle);
        if (iterator == null) {
            return Collections.emptyIterator();
        }
        boolean any = false;
        while (iterator.hasNext()) {
            GTRecipe recipe = iterator.next();
            if (recipe == null) continue;
            any = true;
            break;
        }

        if (any) {
            iterator.reset();
            return iterator;
        }

        for (ICustomRecipeLogic logic : customRecipeLogicRunners) {
            GTRecipe recipe = logic.createCustomRecipe(holder);
            if (recipe != null && canHandle.test(recipe)) return Collections.singleton(recipe).iterator();
        }
        return Collections.emptyIterator();
    }

    public int getMaxInputs(RecipeCapability<?> cap) {
        return maxInputs.getOrDefault(cap, 0);
    }

    public int getMaxOutputs(RecipeCapability<?> cap) {
        return maxOutputs.getOrDefault(cap, 0);
    }

    //////////////////////////////////////
    // ***** Recipe Builder ******//
    //////////////////////////////////////

    public GTRecipeType prepareBuilder(Consumer<GTRecipeBuilder> onPrepare) {
        onPrepare.accept(recipeBuilder);
        return this;
    }

    public GTRecipeBuilder recipeBuilder(ResourceLocation id) {
        return recipeBuilder.copy(id);
    }

    public GTRecipeBuilder recipeBuilder(ResourceLocation id, Object... append) {
        if (append.length > 0) {
            String toAppend = Arrays.stream(append)
                    .map(Object::toString)
                    .map(StringUtils::toLowerUnderscore)
                    .reduce("", (a, b) -> a + "_" + b);
            id = id.withSuffix(toAppend);
        }
        return recipeBuilder(id);
    }

    public GTRecipeBuilder recipeBuilder(String id) {
        return recipeBuilder(GTPM.id(id));
    }

    public GTRecipeBuilder recipeBuilder(String id, Object... append) {
        return recipeBuilder(GTPM.id(id), append);
    }

    public GTRecipeBuilder copyFrom(GTRecipeBuilder builder) {
        return recipeBuilder.copyFrom(builder);
    }

    public GTRecipeType onRecipeBuild(BiConsumer<GTRecipeBuilder, RecipeOutput> onBuild) {
        recipeBuilder.onSave(onBuild);
        return this;
    }

    public void addDataStickEntry(@NotNull String researchId, @NotNull GTRecipeDefinition recipe) {
        researchEntries.computeIfAbsent(researchId, id -> new ObjectOpenHashSet<>()).add(recipe);
    }

    @Nullable
    public Collection<GTRecipeDefinition> getDataStickEntry(@NotNull String researchId) {
        return researchEntries.get(researchId);
    }

    @Nullable
    public Collection<GTRecipeDefinition> getClientDataStickEntry(String researchId) {
        return clientResearchEntries.get(researchId);
    }

    public boolean removeDataStickEntry(@NotNull String researchId, @NotNull GTRecipeDefinition recipe) {
        Collection<GTRecipeDefinition> collection = researchEntries.get(researchId);
        if (collection == null) return false;
        if (collection.remove(recipe)) {
            if (collection.isEmpty()) {
                return researchEntries.remove(researchId) != null;
            }
            return true;
        }
        return false;
    }

    public RecipeHolder<GTRecipe> toGTRecipe(RecipeHolder<?> holder) {
        var builder = recipeBuilder(holder.id());
        Recipe<?> recipe = holder.value();
        for (var ingredient : recipe.getIngredients()) {
            builder.inputItems(new SizedIngredient(ingredient, 1));
        }
        builder.outputItems(recipe.getResultItem(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)));
        if (recipe instanceof SmeltingRecipe smeltingRecipe) {
            builder.duration(smeltingRecipe.getCookingTime());
        }
        GTRecipe built = builder.build();
        return new RecipeHolder<>(built.id, built);
    }

    public synchronized void buildRepresentativeRecipes() {
        if (representativeRecipesBuilt) {
            return;
        }
        for (ICustomRecipeLogic logic : customRecipeLogicRunners) {
            logic.buildRepresentativeRecipes();
        }
        representativeRecipesBuilt = true;
    }

    /** Adds a representative recipe for the client recipe viewer. */
    public void addToMainCategory(GTRecipeDefinition recipe) {
        addToClientCategory(category, recipe);
    }

    public void addToCategoryMap(GTRecipeCategory category, GTRecipeDefinition recipe) {
        setMinRecipeConditions(recipe.conditions.size());
        categoryMap.computeIfAbsent(category, k -> new ObjectLinkedOpenHashSet<>()).add(recipe);
    }

    public Set<GTRecipeCategory> getCategories() {
        return Collections.unmodifiableSet(categoryMap.keySet());
    }

    public Set<GTRecipeDefinition> getRecipesInCategory(GTRecipeCategory category) {
        return Collections.unmodifiableSet(categoryMap.getOrDefault(category, Set.of()));
    }

    public Set<GTRecipeCategory> getClientCategories() {
        return Collections.unmodifiableSet(clientCategoryMap.keySet());
    }

    public Set<GTRecipeDefinition> getClientRecipesInCategory(GTRecipeCategory category) {
        return Collections.unmodifiableSet(clientCategoryMap.getOrDefault(category, Set.of()));
    }

    public String getTranslationKey() {
        return this.registryName.toLanguageKey(LANGUAGE_KEY_PATH);
    }

    public Component getName() {
        return Component.translatable(getTranslationKey());
    }

    public @NotNull RecipeDB db() {
        return db;
    }

    @ApiStatus.Internal
    public synchronized void beginStagingRecipes() {
        additionHandler.beginStaging();
        categoryMap.clear();
        researchEntries.clear();
        minRecipeConditions = 0;
    }

    /**
     * Replaces the active lookup database with the recipes collected for the current reload.
     */
    @ApiStatus.Internal
    public synchronized void completeStagingRecipes() {
        additionHandler.completeStaging();
        for (Set<GTRecipeDefinition> recipes : categoryMap.values()) {
            for (GTRecipeDefinition recipe : recipes) {
                addResearchEntries(researchEntries, recipe);
            }
        }
    }

    /**
     * Rebuilds the client-side recipe-viewer generation from the recipes that were accepted by the current
     * {@link net.minecraft.world.item.crafting.RecipeManager}. This removes decoded recipes from prior server syncs
     * before recipe-viewer preload data is generated.
     */
    @ApiStatus.Internal
    public synchronized void replaceClientRecipes(Iterable<GTRecipeDefinition> recipes) {
        clientCategoryMap.clear();
        clientResearchEntries.clear();
        representativeRecipesBuilt = false;
        clientMinRecipeConditions = 0;
        for (GTRecipeDefinition recipe : recipes) {
            addClientRecipe(recipe);
        }
    }

    @ApiStatus.Internal
    void addClientRecipe(GTRecipeDefinition recipe) {
        addToClientCategory(recipe.recipeCategory, recipe);
        addResearchEntries(clientResearchEntries, recipe);
    }

    private void addToClientCategory(GTRecipeCategory category, GTRecipeDefinition recipe) {
        clientMinRecipeConditions = Math.max(clientMinRecipeConditions, recipe.conditions.size());
        clientCategoryMap.computeIfAbsent(category, key -> new ObjectLinkedOpenHashSet<>()).add(recipe);
    }

    private static void addResearchEntries(Map<String, Collection<GTRecipeDefinition>> index,
                                           GTRecipeDefinition recipe) {
        for (RecipeCondition<?> condition : recipe.conditions) {
            if (condition instanceof ResearchCondition researchCondition) {
                for (ResearchData.ResearchEntry entry : researchCondition.data) {
                    index.computeIfAbsent(entry.researchId(), id -> new ObjectOpenHashSet<>()).add(recipe);
                }
            }
        }
    }

    public interface ICustomRecipeLogic {

        /**
         * @return A custom recipe to run given the current holder's inputs. Will be called only if a registered
         *         recipe is not found to run. Return null if no recipe should be run by your logic.
         */
        @Nullable
        GTRecipe createCustomRecipe(IRecipeCapabilityHolder holder);

        /**
         * Build all representative recipes in this method, then add them to the appropriate recipe category.
         * These are added to XEI to demonstrate the custom logic.
         * Not required, can NOOP if unneeded.
         */
        default void buildRepresentativeRecipes() {}
    }
}
