package com.modularmc.gtpm.api.gui.misc;

import com.modularmc.gtpm.api.data.chemical.ChemicalHelper;
import com.modularmc.gtpm.api.data.chemical.material.Material;
import com.modularmc.gtpm.api.data.chemical.material.stack.MaterialEntry;
import com.modularmc.gtpm.api.data.tag.TagPrefix;
import com.modularmc.gtpm.api.data.worldgen.bedrockfluid.BedrockFluidVeinSavedData;
import com.modularmc.gtpm.api.data.worldgen.bedrockfluid.FluidVeinWorldEntry;
import com.modularmc.gtpm.api.data.worldgen.bedrockore.BedrockOreVeinSavedData;
import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.texture.IGuiTexture;
import com.modularmc.gtpm.api.gui.texture.ProgressTexture;
import com.modularmc.gtpm.api.gui.texture.ProspectingTexture;
import com.modularmc.gtpm.api.registry.GTRegistries;
import com.modularmc.gtpm.api.sync_system.FieldCodecs;
import com.modularmc.gtpm.common.data.GTMaterials;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.utils.FormattingUtil;
import com.modularmc.gtpm.utils.GTUtil;
import com.modularmc.gtpm.utils.TagUtil;

import com.modularmc.mmclutils.utils.ItemUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.util.DrawerHelper;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@TransVariants(keyPrefix = "metaitem.prospector.mode",
               value = {
                       @Variant(id = "bedrock_ore",
                                source = "§bBedrock Ore Prospection Mode§r",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b基岩矿石勘探模式§r")),
                       @Variant(id = "fluid",
                                source = "§bFluid Prospection Mode§r",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b流体勘探模式§r")),
                       @Variant(id = "ores",
                                source = "§aOre Prospection Mode§r",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§a矿石探勘模式§r")),
               })
public abstract class ProspectorMode<T> {

    public static ProspectorMode<String> ORE = new ProspectorMode<>("metaitem.prospector.mode.ores", 16) {

        private final Map<BlockState, String> BLOCK_CACHE = new HashMap<>();
        private final Map<String, IGuiTexture> ICON_CACHE = new HashMap<>();

        @Override
        public void scan(String[][][] storage, LevelChunk chunk) {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            var oreTag = TagUtil.createBlockTag("ores");
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = chunk.getMaxBuildHeight() - 1; y >= chunk.getMinBuildHeight(); y--) {
                        pos.set(x, y, z);
                        var state = chunk.getBlockState(pos);
                        if (state.is(oreTag)) {
                            var itemName = BLOCK_CACHE.computeIfAbsent(state, blockState -> {
                                var name = BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).toString();
                                var entry = ChemicalHelper.getMaterialEntry(blockState.getBlock());
                                if (!entry.isEmpty()) {
                                    name = "material_" + entry.material().getResourceLocation();
                                }
                                return name;
                            });
                            storage[x][z] = ArrayUtils.add(storage[x][z], itemName);
                        }
                    }
                }
            }
        }

        @Override
        public int getItemColor(String item) {
            if (item.startsWith("material_")) {
                var mat = GTMaterials.get(item.substring(9));
                if (!mat.isNull()) {
                    return mat.getMaterialRGB();
                }
            }
            return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(item)).defaultMapColor().col;
        }

        @Override
        public IGuiTexture getItemIcon(String item) {
            return ICON_CACHE.computeIfAbsent(item, name -> {
                if (name.startsWith("material_")) {
                    var mat = GTMaterials.get(name.substring(9));
                    if (!mat.isNull()) {
                        var list = new ArrayList<ItemStack>();
                        for (TagPrefix oreTag : TagPrefix.ORES.keySet()) {
                            for (var block : ChemicalHelper.getBlocks(new MaterialEntry(oreTag, mat))) {
                                list.add(new ItemStack(block));
                            }
                        }
                        return GuiTextures.itemStack(list.toArray(ItemStack[]::new)).scale(0.8f);
                    }
                }
                return GuiTextures.itemStack(new ItemStack(BuiltInRegistries.BLOCK.get(ResourceLocation.parse(name))))
                        .scale(0.8f);
            });
        }

        @Override
        public MutableComponent getDescription(String item) {
            if (item.startsWith("material_")) {
                var mat = GTMaterials.get(item.substring(9));
                if (!mat.isNull()) {
                    return mat.getLocalizedName();
                }
            }
            return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(item)).getName();
        }

        @Override
        public String getUniqueID(String item) {
            return item;
        }

        @Override
        public void serialize(String item, FriendlyByteBuf buf) {
            buf.writeUtf(item);
        }

        @Override
        public String deserialize(FriendlyByteBuf buf) {
            return buf.readUtf();
        }

        @Override
        public Class<String> getItemClass() {
            return String.class;
        }

        @Override
        public void appendTooltips(List<String[]> items, List<Component> tooltips, String selected) {
            Object2IntOpenHashMap<String> counter = new Object2IntOpenHashMap<>();
            for (var array : items) {
                for (String item : array) {
                    if (ProspectingTexture.SELECTED_ALL.equals(selected) || selected.equals(getUniqueID(item))) {
                        counter.addTo(item, 1);
                    }
                }
            }
            counter.forEach((item, count) -> tooltips.add(getDescription(item).append(" --- " + count)));
        }
    };

    @Accessors(fluent = true)
    @AllArgsConstructor
    public static final class FluidInfo {

        public static final Codec<FluidInfo> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(FluidInfo::fluid),
                Codec.INT.fieldOf("yield").forGetter(FluidInfo::yield),
                Codec.INT.fieldOf("left").forGetter(FluidInfo::left))
                .apply(instance, FluidInfo::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, FluidInfo> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.registry(BuiltInRegistries.FLUID.key()), FluidInfo::fluid,
                ByteBufCodecs.VAR_INT, FluidInfo::yield,
                ByteBufCodecs.VAR_INT, FluidInfo::left,
                FluidInfo::new);

        static {
            FieldCodecs.register(FluidInfo.class, CODEC);
            FieldCodecs.registerStream(FluidInfo.class, STREAM_CODEC);
        }

        @Getter
        private final Fluid fluid;
        @Getter
        private final int yield;
        @Getter
        @Setter
        private int left;

        public static FluidInfo fromVeinWorldEntry(@NotNull FluidVeinWorldEntry savedData) {
            if (savedData.getDefinition() == null) {
                return null;
            }
            return new FluidInfo(savedData.getDefinition().value().getStoredFluid(),
                    savedData.getFluidYield(),
                    100 * savedData.getOperationsRemaining() / BedrockFluidVeinSavedData.MAXIMUM_VEIN_OPERATIONS);
        }
    }

    public static ProspectorMode<FluidInfo> FLUID = new ProspectorMode<>("metaitem.prospector.mode.fluid", 1) {

        @Override
        public void scan(FluidInfo[][][] storage, LevelChunk chunk) {
            if (chunk.getLevel() instanceof ServerLevel serverLevel) {
                var fluidVein = BedrockFluidVeinSavedData.getOrCreate(serverLevel)
                        .getFluidVeinWorldEntry(chunk.getPos().x, chunk.getPos().z);
                if (fluidVein.getDefinition() != null) {
                    storage[0][0] = new FluidInfo[] {
                            FluidInfo.fromVeinWorldEntry(fluidVein)
                    };
                }
            }
        }

        @Override
        public int getItemColor(FluidInfo item) {
            var fluidStack = new FluidStack(item.fluid, item.yield);
            if (fluidStack.getFluid() == Fluids.LAVA) {
                return 0xFFFF7000;
            }
            return GTUtil.getFluidColor(fluidStack);
        }

        @Override
        public IGuiTexture getItemIcon(FluidInfo item) {
            return GuiTextures.itemStack(item.fluid.getBucket());
        }

        @Override
        public MutableComponent getDescription(FluidInfo item) {
            return (MutableComponent) item.fluid.getFluidType().getDescription(new FluidStack(item.fluid, item.left));
        }

        @Override
        public String getUniqueID(FluidInfo item) {
            return BuiltInRegistries.FLUID.getKey(item.fluid).toString();
        }

        @Override
        public void serialize(FluidInfo item, FriendlyByteBuf buf) {
            FluidInfo.STREAM_CODEC.encode((RegistryFriendlyByteBuf) buf, item);
        }

        @Override
        public FluidInfo deserialize(FriendlyByteBuf buf) {
            return FluidInfo.STREAM_CODEC.decode((RegistryFriendlyByteBuf) buf);
        }

        @Override
        public Class<FluidInfo> getItemClass() {
            return FluidInfo.class;
        }

        @Override
        public void appendTooltips(List<FluidInfo[]> items, List<Component> tooltips, String selected) {
            for (var array : items) {
                for (FluidInfo item : array) {
                    tooltips.add(getDescription(item).append(" --- %s (%s%%)".formatted(item.yield, item.left)));
                }
            }
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void drawSpecialGrid(GuiGraphics graphics, FluidInfo[] items, int x, int y, int width, int height) {
            if (items.length > 0) {
                var item = items[0];
                double progress = item.left * 1.0 / Math.max(Math.min(item.left, 100), 1);
                float drawnU = (float) ProgressTexture.FillDirection.DOWN_TO_UP.getDrawnU(progress);
                float drawnV = (float) ProgressTexture.FillDirection.DOWN_TO_UP.getDrawnV(progress);
                float drawnWidth = (float) ProgressTexture.FillDirection.DOWN_TO_UP.getDrawnWidth(progress);
                float drawnHeight = (float) ProgressTexture.FillDirection.DOWN_TO_UP.getDrawnHeight(progress);
                DrawerHelper.drawFluidForGui(graphics, new FluidStack(item.fluid(), item.left),
                        (int) (x + drawnU * width), (int) (y + drawnV * height), ((int) (width * drawnWidth)),
                        ((int) (height * drawnHeight)), -1);
            }
        }
    };

    public record OreInfo(Material material, int weight, int left, int yield) {

    }

    public static ProspectorMode<OreInfo> BEDROCK_ORE = new ProspectorMode<>("metaitem.prospector.mode.bedrock_ore",
            1) {

        @Override
        public void scan(OreInfo[][][] storage, LevelChunk chunk) {
            if (chunk.getLevel() instanceof ServerLevel serverLevel) {
                var oreVein = BedrockOreVeinSavedData.getOrCreate(serverLevel).getOreVeinWorldEntry(chunk.getPos().x,
                        chunk.getPos().z);
                if (oreVein.getDefinition() != null) {
                    var left = 100 * oreVein.getOperationsRemaining() / BedrockOreVeinSavedData.MAXIMUM_VEIN_OPERATIONS;
                    for (var entry : oreVein.getDefinition().value().materials()) {
                        storage[0][0] = ArrayUtils.add(storage[0][0],
                                new OreInfo(entry.material(), entry.weight(), left, oreVein.getOreYield()));
                    }
                }
            }
        }

        @Override
        public int getItemColor(OreInfo item) {
            return item.material.getMaterialRGB();
        }

        @Override
        public IGuiTexture getItemIcon(OreInfo item) {
            Material material = item.material;
            ItemStack stack = ItemUtils.firstNonEmpty(
                    ChemicalHelper.get(TagPrefix.get(GTPMConfigHolder.INSTANCE.machines.bedrockOreDropTagPrefix),
                            material),
                    ChemicalHelper.get(TagPrefix.crushed, material),
                    ChemicalHelper.get(TagPrefix.gem, material),
                    ChemicalHelper.get(TagPrefix.ore, material),
                    ChemicalHelper.get(TagPrefix.dust, material));
            return GuiTextures.itemStack(stack).scale(0.8f);
        }

        @Override
        public MutableComponent getDescription(OreInfo item) {
            return item.material.getLocalizedName();
        }

        @Override
        public String getUniqueID(OreInfo item) {
            return item.material.getName();
        }

        @Override
        public void serialize(OreInfo item, FriendlyByteBuf buf) {
            buf.writeResourceLocation(item.material.getResourceLocation());
            buf.writeVarInt(item.weight);
            buf.writeVarInt(item.left);
            buf.writeVarInt(item.yield);
        }

        @Override
        public OreInfo deserialize(FriendlyByteBuf buf) {
            ResourceLocation materialId = buf.readResourceLocation();
            return new OreInfo(
                    GTRegistries.MATERIALS.getMaterial(materialId),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
        }

        @Override
        public Class<OreInfo> getItemClass() {
            return OreInfo.class;
        }

        @Override
        public void appendTooltips(List<OreInfo[]> items, List<Component> tooltips, String selected) {
            for (var array : items) {
                int totalWeight = Arrays.stream(array).mapToInt(OreInfo::weight).sum();
                for (OreInfo item : array) {
                    float chance = (float) item.weight / totalWeight * 100;
                    tooltips.add(getDescription(item).append(" (")
                            .append(Component.translatable("gtpm.gui.content.chance_base",
                                    FormattingUtil.formatNumber2Places(chance)))
                            .append(") --- %s (%s%%)".formatted(item.yield, item.left)));
                }
            }
        }
    };

    public static int getNetworkId(ProspectorMode<?> mode) {
        if (mode == ORE) {
            return 0;
        }
        if (mode == FLUID) {
            return 1;
        }
        if (mode == BEDROCK_ORE) {
            return 2;
        }
        throw new IllegalStateException("Unknown prospector mode: " + mode.unlocalizedName);
    }

    public static ProspectorMode<?> fromNetworkId(int id) {
        return switch (id) {
            case 0 -> ORE;
            case 1 -> FLUID;
            case 2 -> BEDROCK_ORE;
            default -> throw new IllegalStateException("Unknown prospector mode id: " + id);
        };
    }

    public final String unlocalizedName;
    public final int cellSize;

    ProspectorMode(@NotNull String unlocalizedName, int cellSize) {
        this.unlocalizedName = unlocalizedName;
        this.cellSize = cellSize;
    }

    public abstract void scan(T[][][] storage, LevelChunk chunk);

    public abstract int getItemColor(T item);

    public abstract IGuiTexture getItemIcon(T item);

    public abstract MutableComponent getDescription(T item);

    public abstract String getUniqueID(T item);

    public abstract void serialize(T item, FriendlyByteBuf buf);

    public abstract T deserialize(FriendlyByteBuf buf);

    public abstract Class<T> getItemClass();

    public abstract void appendTooltips(List<T[]> items, List<Component> tooltips, String selected);

    @OnlyIn(Dist.CLIENT)
    public void drawSpecialGrid(GuiGraphics graphics, T[] items, int x, int y, int width, int height) {}
}
