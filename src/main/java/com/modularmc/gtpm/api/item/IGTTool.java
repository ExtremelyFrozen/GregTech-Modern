package com.modularmc.gtpm.api.item;

import com.modularmc.gtpm.api.capability.GTCapabilityHelper;
import com.modularmc.gtpm.api.data.chemical.ChemicalHelper;
import com.modularmc.gtpm.api.data.chemical.material.Material;
import com.modularmc.gtpm.api.data.chemical.material.properties.DustProperty;
import com.modularmc.gtpm.api.data.chemical.material.properties.PropertyKey;
import com.modularmc.gtpm.api.data.chemical.material.properties.ToolProperty;
import com.modularmc.gtpm.api.data.chemical.material.stack.MaterialEntry;
import com.modularmc.gtpm.api.data.tag.TagPrefix;
import com.modularmc.gtpm.api.gui.factory.HeldItemUIHolder;
import com.modularmc.gtpm.api.gui.factory.HeldItemUIProvider;
import com.modularmc.gtpm.api.item.capability.ElectricItem;
import com.modularmc.gtpm.api.item.component.ElectricStats;
import com.modularmc.gtpm.api.item.component.IComponentCapability;
import com.modularmc.gtpm.api.item.datacomponents.AoESymmetrical;
import com.modularmc.gtpm.api.item.datacomponents.GTTool;
import com.modularmc.gtpm.api.item.tool.GTToolType;
import com.modularmc.gtpm.api.item.tool.IGTToolDefinition;
import com.modularmc.gtpm.api.item.tool.TreeFellingHelper;
import com.modularmc.gtpm.api.item.tool.behavior.IToolBehavior;
import com.modularmc.gtpm.api.item.tool.behavior.IToolUIBehavior;
import com.modularmc.gtpm.api.sound.SoundEntry;
import com.modularmc.gtpm.api.tooltip.TipLine;
import com.modularmc.gtpm.api.tooltip.TipMeter;
import com.modularmc.gtpm.api.tooltip.TipRole;
import com.modularmc.gtpm.common.data.GTDataComponents;
import com.modularmc.gtpm.common.data.GTMaterials;
import com.modularmc.gtpm.common.data.GTToolBehaviors;
import com.modularmc.gtpm.config.GTPMConfigHolder;
import com.modularmc.gtpm.data.recipe.VanillaRecipeHelper;
import com.modularmc.gtpm.utils.FormattingUtil;
import com.modularmc.gtpm.utils.GTUtil;

import com.modularmc.mmclutils.utils.NumberUtils;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.annotation.TransVariants;
import com.modularmc.registrate.localization.annotation.Translation;
import com.modularmc.registrate.localization.annotation.Variant;

import com.lowdragmc.lowdraglib2.gui.ui.UI;

import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbility;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

import static com.modularmc.gtpm.api.item.tool.ToolHelper.*;

@TransVariants(keyPrefix = "item.gtpm.tool",
               value = {
                       @Variant(id = "aoe.columns",
                                source = "Columns",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "列")),
                       @Variant(id = "aoe.layers",
                                source = "Layers",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "层")),
                       @Variant(id = "aoe.rows",
                                source = "Rows",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "行")),
                       @Variant(id = "behavior.aoe_mining",
                                source = "§5Area-of-Effect: §f%sx%sx%s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§5作用范围：§f%sx%sx%s")),
                       @Variant(id = "behavior.block_rotation",
                                source = "§2Mechanic: §fRotates Blocks",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§2精械师傅：§f旋转方块")),
                       @Variant(id = "behavior.crop_harvesting",
                                source = "§aHarvester: §fHarvests Crops",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§a庄稼收割：§f收获成熟的作物")),
                       @Variant(id = "behavior.damage_boost",
                                source = "§4Damage Boost: §fExtra damage against %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§4伤害增益：§f对%s造成额外伤害")),
                       @Variant(id = "behavior.dowse_campfire",
                                source = "§1Firefighter: §fDowses Campfires",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§1消防战士：§f扑灭营火")),
                       @Variant(id = "behavior.grass_path",
                                source = "§eLandscaper: §fCreates Grass Paths",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e园林策划：§f制造草径")),
                       @Variant(id = "behavior.ground_tilling",
                                source = "§eFarmer: §fTills Ground",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e耕地农夫：§f耕耘土地")),
                       @Variant(id = "behavior.plunger",
                                source = "§9Plumber: §fDrains Fluids",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§9水管工人：§f清除流体")),
                       @Variant(id = "behavior.prospecting.air",
                                source = "Found an air pocket",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "找到个空腔")),
                       @Variant(id = "behavior.prospecting.changing",
                                source = "Detected material change",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "探测到材质有所改变")),
                       @Variant(id = "behavior.rail_rotation",
                                source = "§eRailroad Engineer: §fRotates Rails",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e铁路技工：§f旋转轨道")),
                       @Variant(id = "behavior.relocate_mining",
                                source = "§2Magnetic: §fRelocates Mined Blocks and Mob Drops",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§2磁力吸引：§f吸入采掘的方块与生物掉落物")),
                       @Variant(id = "behavior.remove_wax",
                                source = "§6Cleaner: §fRemoves Wax",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§6清洁试剂：§f脱蜡")),
                       @Variant(id = "behavior.scrape",
                                source = "§bPolisher: §fRemoves Oxidation",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b抛光工艺：§f除锈")),
                       @Variant(id = "behavior.shield_disable",
                                source = "§cBrute: §fDisables Shields",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§c野兽蛮攻：§f无视盾牌")),
                       @Variant(id = "behavior.silk_ice",
                                source = "§bIce Cutter: §fSilk Harvests Ice",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b切冰利刃：§f精准采集冰块")),
                       @Variant(id = "behavior.strip_log",
                                source = "§5Artisan: §fStrips Logs",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§5林业工匠：§f剥去原木的表皮")),
                       @Variant(id = "behavior.torch_place",
                                source = "§eSpelunker: §fPlaces Torches on Right-Click",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e洞窟探客：§f右击放置火把")),
                       @Variant(id = "behavior.tree_felling",
                                source = "§4Lumberjack: §fTree Felling",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§4伐木好手：§f连锁砍树")),
                       @Variant(id = "butchery_knife.tooltip",
                                source = "§8Has a slow Attack Rate",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8攻击速度较慢")),
                       @Variant(id = "crowbar.tooltip",
                                source = "§8Dismounts Covers",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8卸下覆盖板")),
                       @Variant(id = "hammer.tooltip",
                                source = "§8Crushes Blocks when harvesting them",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8锤碎而非采掘方块")),
                       @Variant(id = "harvest_level.0",
                                source = "§8Wood",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8木")),
                       @Variant(id = "harvest_level.1",
                                source = "§7Stone",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7石头")),
                       @Variant(id = "harvest_level.2",
                                source = "§aIron",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§a铁")),
                       @Variant(id = "harvest_level.3",
                                source = "§bDiamond",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b钻石")),
                       @Variant(id = "harvest_level.4",
                                source = "§dNetherite",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§d下界合金")),
                       @Variant(id = "harvest_level.5",
                                source = "§9Duranium",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§9铿铀")),
                       @Variant(id = "harvest_level.6",
                                source = "§cNeutronium",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§c中子素")),
                       @Variant(id = "hv_screwdriver.tooltip",
                                source = "§8Adjusts Covers and Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8调整覆盖板和机器")),
                       @Variant(id = "hv_wrench.tooltip",
                                source = "§8Hold left click to dismantle Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8按住左键以拆卸机器")),
                       @Variant(id = "iv_screwdriver.tooltip",
                                source = "§8Adjusts Covers and Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8调整覆盖板和机器")),
                       @Variant(id = "iv_wrench.tooltip",
                                source = "§8Hold left click to dismantle Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8按住左键以拆卸机器")),
                       @Variant(id = "lighter.platinum.tooltip",
                                source = "§7A known Prank Master is engraved on it",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7上面刻着一位知名的恶作剧大师")),
                       @Variant(id = "lv_buzzsaw.tooltip",
                                source = "§8Not suitable for harvesting Blocks",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8并不适合用来采掘方块")),
                       @Variant(id = "lv_screwdriver.tooltip",
                                source = "§8Adjusts Covers and Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8调整覆盖板和机器")),
                       @Variant(id = "lv_wrench.tooltip",
                                source = "§8Hold left click to dismantle Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8按住左键以拆卸机器")),
                       @Variant(id = "mallet.tooltip.0",
                                source = "§8Sneak to Pause Machine After Current Recipe.",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§8潜行以在当前配方完成后暂停机器。")),
                       @Variant(id = "mallet.tooltip.1",
                                source = "§8Stops/Starts Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8关/开机")),
                       @Variant(id = "matchbox.tooltip",
                                source = "§7This is not a Car",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§7别把它当成玩具车了")),
                       @Variant(id = "mining_hammer.tooltip",
                                source = "§8Mines a large area at once (unless you're crouching)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§8一次性开采大片区域（除非你蹲下）")),
                       @Variant(id = "mv_chainsaw",
                                source = "%s Chainsaw (MV)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s链锯（§bMV§r）")),
                       @Variant(id = "plunger.tooltip",
                                source = "§8Removes Fluids from Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8从机器中抽除流体")),
                       @Variant(id = "replace_tool_head",
                                source = "Craft with a new Tool Head to replace it",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "在合成栏用新的工具头替换")),
                       @Variant(id = "rolling_pin",
                                source = "%s Rolling Pin",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "%s擀面杖")),
                       @Variant(id = "screwdriver.tooltip",
                                source = "§8Adjusts Covers and Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8调整覆盖板和机器")),
                       @Variant(id = "scythe.tooltip",
                                source = "§8Because a Scythe doesn't make Sense",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§8因为镰刀（scythe）没有意义（sense）")),
                       @Variant(id = "spade.tooltip",
                                source = "§8Mines a large area at once (unless you're crouching)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§8一次性开采大片区域（除非你蹲下）")),
                       @Variant(id = "tooltip.attack_damage",
                                source = "%s §cAttack Damage",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§c攻击伤害§r：%s")),
                       @Variant(id = "tooltip.attack_speed",
                                source = "%s §9Attack Speed",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§9攻击速度§r：%s")),
                       @Variant(id = "tooltip.crafting_uses",
                                source = "%s §aCrafting Uses",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§a合成耐久度§r：%s")),
                       @Variant(id = "tooltip.general_uses",
                                source = "%s §bDurability",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§b耐久度§r：%s")),
                       @Variant(id = "tooltip.harvest_level",
                                source = "§eHarvest Level %s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e采掘等级：%s")),
                       @Variant(id = "tooltip.harvest_level_extra",
                                source = "§eHarvest Level %s §f(%s§f)",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN,
                                                            text = "§e采掘等级：%s§f（%s§f）")),
                       @Variant(id = "tooltip.innate_enchantments",
                                source = "§5Innate Enchantments:",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§5自带附魔：")),
                       @Variant(id = "tooltip.max_uses",
                                source = "%s §eTotal Durability",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§e最大耐久度§r：%s")),
                       @Variant(id = "tooltip.mining_speed",
                                source = "%s §dMining Speed",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§d采掘速度§r：%s")),
                       @Variant(id = "tooltip.repair_info",
                                source = "§8Hold SHIFT to show Repair Info",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8按住SHIFT显示修复详情")),
                       @Variant(id = "tooltip.repair_material",
                                source = "§8Repair with: §f§a%s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8修复材料§r：§f§a%s")),
                       @Variant(id = "usable_as",
                                source = "§8Usable as: §f%s",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8可用作§r：§f%s")),
                       @Variant(id = "wrench.tooltip",
                                source = "§8Hold left click to dismantle Machines",
                                translations = @Translation(locale = MinecraftLocale.ZH_CN, text = "§8按住左键以拆卸机器")),
               })
public interface IGTTool extends HeldItemUIProvider, ItemLike {

    GTToolType getToolType();

    Material getMaterial();

    boolean isElectric();

    int getElectricTier();

    Tier getTier();

    IGTToolDefinition getToolStats();

    @Nullable
    SoundEntry getSound();

    boolean playSoundOnBlockDestroy();

    @NotNull
    default Item asItem() {
        return (Item) this;
    }

    default ItemStack getRaw() {
        ItemStack stack = new ItemStack(asItem());
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        stack.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        stack.remove(DataComponents.MAX_DAMAGE);
        stack.remove(DataComponents.DAMAGE);
        stack.remove(DataComponents.UNBREAKABLE);
        stack.remove(GTDataComponents.GT_TOOL);
        stack.remove(GTDataComponents.AOE);
        stack.remove(GTDataComponents.RELOCATE_MINED_BLOCKS);
        stack.remove(GTDataComponents.RELOCATE_MOB_DROPS);
        stack.remove(GTDataComponents.INNATE_ENCHANTMENTS);
        return stack;
    }

    private <T> void seTypedComponent(TypedDataComponent<T> component, PatchedDataComponentMap map) {
        component.applyTo(map);
    }

    default ItemStack get() {
        return new ItemStack(asItem());
    }

    default ItemStack get(long defaultCharge, long defaultMaxCharge) {
        ItemStack stack = get();
        if (isElectric()) {
            ElectricItem electricItem = (ElectricItem) GTCapabilityHelper.getElectricItem(stack);
            if (electricItem != null) {
                electricItem.setMaxChargeOverride(defaultMaxCharge);
                electricItem.setCharge(defaultCharge);
            }
        }
        return stack;
    }

    default ItemStack get(long defaultMaxCharge) {
        return get(defaultMaxCharge, defaultMaxCharge);
    }

    default Material getToolMaterial(ItemStack stack) {
        if (stack.getItem() instanceof IGTTool tool) {
            return tool.getMaterial();
        }

        return GTMaterials.Iron;
    }

    default @Nullable ToolProperty getToolProperty() {
        return getMaterial().getProperty(PropertyKey.TOOL);
    }

    default @Nullable DustProperty getDustProperty(ItemStack stack) {
        return getToolMaterial(stack).getProperty(PropertyKey.DUST);
    }

    default float getMaterialToolSpeed() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0F : toolProperty.getHarvestSpeed();
    }

    default float getMaterialAttackDamage() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0F : toolProperty.getAttackDamage();
    }

    default float getMaterialAttackSpeed() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0F : toolProperty.getAttackSpeed();
    }

    default int getMaterialDurability() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0 : toolProperty.getDurability() * toolProperty.getDurabilityMultiplier();
    }

    default int getMaterialEnchantability() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0 : toolProperty.getEnchantability();
    }

    default int getMaterialHarvestLevel() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 0 : toolProperty.getHarvestLevel();
    }

    default int getProspectingDepth() {
        ToolProperty toolProperty = getToolProperty();
        return toolProperty == null ? 1 : toolProperty.getProspectingDepth();
    }

    @SuppressWarnings("DataFlowIssue")
    default long getMaxCharge(ItemStack stack) {
        if (isElectric()) {
            if (stack.has(GTDataComponents.ENERGY_CONTENT)) {
                return stack.get(GTDataComponents.ENERGY_CONTENT).maxCharge();
            }
        }
        return -1L;
    }

    @SuppressWarnings("DataFlowIssue")
    default long getCharge(ItemStack stack) {
        if (isElectric()) {
            if (stack.has(GTDataComponents.ENERGY_CONTENT)) {
                return stack.get(GTDataComponents.ENERGY_CONTENT).charge();
            }
        }
        return -1L;
    }

    default float getTotalToolSpeed() {
        return getToolStats().getEfficiencyMultiplier() * getMaterialToolSpeed() +
                getToolStats().getBaseEfficiency();
    }

    default float getTotalAttackDamage() {
        float baseDamage = getToolStats().getBaseDamage();
        final float attackDamage;
        // represents a tool that should always have an attack damage value of 0
        // formatted like this to have attackDamage be final for the lambda.
        if (baseDamage != Float.MIN_VALUE) {
            attackDamage = getMaterialAttackDamage() + baseDamage;
        } else {
            attackDamage = 0;
        }
        return attackDamage;
    }

    default float getTotalAttackSpeed() {
        return getMaterialAttackSpeed() + getToolStats().getAttackSpeed();
    }

    @SuppressWarnings("DataFlowIssue")
    default int getTotalMaxDurability(ItemStack stack) {
        if (stack.has(DataComponents.MAX_DAMAGE)) {
            return stack.get(DataComponents.MAX_DAMAGE);
        }

        IGTToolDefinition toolStats = getToolStats();
        int maxDurability = getMaterialDurability();
        int builderDurability = (int) (toolStats.getBaseDurability() * toolStats.getDurabilityMultiplier());

        // If there is no durability set in the tool builder, multiply the builder AOE multiplier to the material
        // durability
        maxDurability = builderDurability == 0 ? (int) (maxDurability * toolStats.getDurabilityMultiplier()) :
                maxDurability + builderDurability;
        stack.set(DataComponents.MAX_DAMAGE, maxDurability);
        return maxDurability;
    }

    @SuppressWarnings("DataFlowIssue")
    default int getTotalEnchantability(ItemStack stack) {
        if (stack.has(GTDataComponents.GT_TOOL) && stack.get(GTDataComponents.GT_TOOL).enchantability().isPresent()) {
            return stack.get(GTDataComponents.GT_TOOL).enchantability().get();
        }
        int enchantability = getMaterialEnchantability();
        stack.update(GTDataComponents.GT_TOOL, GTTool.EMPTY, tool -> tool.setEnchantability(enchantability));
        return enchantability;
    }

    default int getTotalHarvestLevel() {
        return getMaterialHarvestLevel() + getToolStats().getBaseQuality();
    }

    default boolean definition$hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        getBehaviorsComponent(stack).behaviors()
                .forEach((key, behavior) -> behavior.hitEntity(stack, target, attacker));
        damageItem(stack, attacker, getToolStats().getToolDamagePerAttack(stack));
        return true;
    }

    default void definition$onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (player.isShiftKeyDown()) return;

        getBehaviorsComponent(stack).behaviors()
                .forEach((type, behavior) -> behavior.onBlockStartBreak(stack, pos, player));

        // prevent exploits with instantly breakable blocks
        BlockState state = player.level().getBlockState(pos);

        if (!isToolEffective(stack, state)) {
            return;
        }
        if (!areaOfEffectBlockBreakRoutine(stack, serverPlayer, pos)) {
            var behavior = getBehaviorsComponent(stack).getBehavior(GTToolBehaviors.TREE_FELLING);
            if (behavior != null && behavior.isEnabled() && state.is(BlockTags.LOGS)) {
                TreeFellingHelper.fellTree(stack, player.level(), state, pos, player);
            }
        }
        if (playSoundOnBlockDestroy()) {
            playSound(player);
        }
    }

    default void definition$mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos,
                                      LivingEntity entity) {
        if (level.isClientSide) {
            return;
        }
        getToolStats().getBehaviors()
                .forEach(behavior -> behavior.onBlockDestroyed(stack, level, state, pos, entity));

        if (state.getDestroySpeed(level, pos) != 0.0) {
            damageItem(stack, entity, getToolStats().getToolDamagePerBlockBreak(stack));
        }
        if (entity instanceof Player player && playSoundOnBlockDestroy()) {
            // sneaking disables AOE, which means it is okay to play the sound
            // not checking this means the sound will play for every AOE broken block, which is very loud
            if (entity.isShiftKeyDown()) {
                playSound(player);
            }
        }
    }

    default boolean definition$isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        // full durability tools in the left slot are not repairable
        // this is needed so enchantment merging works when both tools are full durability
        if (toRepair.getDamageValue() == 0) return false;
        if (repair.getItem() instanceof IGTTool gtTool) {
            return getToolMaterial(toRepair) == gtTool.getToolMaterial(repair);
        }
        MaterialEntry entry = ChemicalHelper.getMaterialEntry(repair.getItem());
        if (entry.isEmpty()) return false;
        if (entry.material() == getToolMaterial(toRepair)) {
            // special case wood to allow Wood Planks
            if (VanillaRecipeHelper.isMaterialWood(entry.material())) {
                return entry.tagPrefix() == TagPrefix.planks;
            }
            // Gems can use gem and plate, Ingots can use ingot and plate
            if (entry.tagPrefix() == TagPrefix.plate) {
                return true;
            }
            if (entry.material().hasProperty(PropertyKey.INGOT)) {
                return entry.tagPrefix() == TagPrefix.ingot;
            }
            if (entry.material().hasProperty(PropertyKey.GEM)) {
                return entry.tagPrefix() == TagPrefix.gem;
            }
        }
        return false;
    }

    default ItemEnchantments definition$getAllEnchantments(ItemStack stack,
                                                           HolderLookup.RegistryLookup<Enchantment> lookup) {
        ItemEnchantments existing = stack.getOrDefault(GTDataComponents.INNATE_ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (!existing.isEmpty()) {
            return IGTTool.joinEnchants(stack, existing);
        }

        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        ToolProperty toolProperty = this.getMaterial().getProperty(PropertyKey.TOOL);

        // Set tool and material enchantments
        Object2IntMap<ResourceKey<Enchantment>> innateEnchantments = new Object2IntOpenHashMap<>();
        innateEnchantments.putAll(getToolStats().getDefaultEnchantments());
        innateEnchantments.putAll(toolProperty.getEnchantments());

        if (innateEnchantments.isEmpty()) {
            return stack.getTagEnchantments();
        }
        innateEnchantments.forEach((enchantKey, level) -> {
            lookup.get(enchantKey).ifPresent(enchant -> enchantments.upgrade(enchant, level));
        });
        existing = enchantments.toImmutable();
        stack.set(GTDataComponents.INNATE_ENCHANTMENTS, existing);
        return IGTTool.joinEnchants(stack, existing);
    }

    private static ItemEnchantments joinEnchants(ItemStack stackWithEnchants, ItemEnchantments additional) {
        ItemEnchantments original = stackWithEnchants.getTagEnchantments();
        if (additional.isEmpty()) {
            return original;
        }
        ItemEnchantments.Mutable joined = new ItemEnchantments.Mutable(original);
        for (var entry : additional.entrySet()) {
            joined.upgrade(entry.getKey(), entry.getIntValue());
        }
        return joined.toImmutable();
    }

    default int definition$getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        HolderLookup.RegistryLookup<Enchantment> lookup = enchantment.unwrapLookup();
        if (lookup == null) {
            return stack.getTagEnchantments().getLevel(enchantment);
        }
        return definition$getAllEnchantments(stack, lookup).getLevel(enchantment);
    }

    default int definition$getHarvestLevel(ItemStack stack, GTToolType toolClass, @Nullable Player player,
                                           @Nullable BlockState blockState) {
        return getToolClasses(stack).contains(toolClass) ? getTotalHarvestLevel() : -1;
    }

    default boolean definition$canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity,
                                                LivingEntity attacker) {
        return getBehaviorsComponent(stack).behaviors().values().stream()
                .anyMatch(behavior -> behavior.canDisableShield(stack, shield, entity, attacker));
    }

    default boolean definition$doesSneakBypassUse(ItemStack stack, BlockGetter world, BlockPos pos, Player player) {
        return getToolStats().doesSneakBypassUse();
    }

    default boolean definition$shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        if (!newStack.is(oldStack.getItem()))
            return true;

        if (!newStack.isDamageableItem() || !oldStack.isDamageableItem())
            return !ItemStack.isSameItemSameComponents(newStack, oldStack);

        DataComponentMap newComponents = newStack.getComponents();
        DataComponentMap oldComponents = oldStack.getComponents();

        if (newComponents.isEmpty() || oldComponents.isEmpty())
            return !(newComponents.isEmpty() && oldComponents.isEmpty());

        Set<DataComponentType<?>> newKeys = new HashSet<>(newComponents.keySet());
        Set<DataComponentType<?>> oldKeys = new HashSet<>(oldComponents.keySet());

        newKeys.remove(DataComponents.DAMAGE);
        oldKeys.remove(DataComponents.DAMAGE);
        newKeys.remove(GTDataComponents.ENERGY_CONTENT.get());
        oldKeys.remove(GTDataComponents.ENERGY_CONTENT.get());

        if (!newKeys.equals(oldKeys))
            return true;

        return !newKeys.stream().allMatch(key -> Objects.equals(newComponents.get(key), oldComponents.get(key)));
    }

    default boolean definition$hasCraftingRemainingItem(ItemStack stack) {
        return !stack.has(GTDataComponents.DISALLOW_CONTAINER_ITEM);
    }

    default ItemStack definition$getCraftingRemainingItem(ItemStack stack) {
        // Sanity-check, callers should really validate with hasContainerItem themselves...
        if (!definition$hasCraftingRemainingItem(stack)) {
            return ItemStack.EMPTY;
        }
        stack = stack.copy();
        Player player = CommonHooks.getCraftingPlayer();
        damageItemWhenCrafting(stack, player);
        playCraftingSound(player, stack);
        // We cannot simply return the copied stack here because Forge's bug
        // Introduced here: https://github.com/MinecraftForge/MinecraftForge/pull/3388
        // Causing PlayerDestroyItemEvent to never be fired under correct circumstances.
        // While preliminarily fixing ItemStack being null in CommonHooks#getContainerItem in the PR
        // The semantics was misunderstood, any stack that are "broken" (damaged beyond maxDamage)
        // Will be "empty" ItemStacks (while not == ItemStack.EMPTY, but isEmpty() == true)
        // PlayerDestroyItemEvent will not be fired correctly because of this oversight.
        if (stack.isEmpty()) { // Equal to listening to PlayerDestroyItemEvent
            return getToolStats().getBrokenStack();
        }
        return stack;
    }

    default boolean definition$shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack,
                                                           boolean slotChanged) {
        if (getCharge(oldStack) != getCharge(newStack)) {
            return slotChanged;
        }
        return !oldStack.equals(newStack);
    }

    default boolean definition$onEntitySwing(LivingEntity entityLiving, ItemStack stack) {
        getToolStats().getBehaviors().forEach(behavior -> behavior.onEntitySwing(entityLiving, stack));
        return false;
    }

    default boolean definition$canDestroyBlockInCreative(Level world, BlockPos pos, ItemStack stack, Player player) {
        return true;
    }

    default double definition$getDurabilityForDisplay(ItemStack stack) {
        int damage = stack.getDamageValue();
        int maxDamage = stack.getMaxDamage();
        if (damage == 0) return 1.0;
        return (double) (maxDamage - damage) / (double) maxDamage;
    }

    default void definition$init() {
        getToolStats().getBehaviors().forEach(behavior -> behavior.init(this));
    }

    default boolean definition$canPerformAction(@NotNull ItemStack stack, @NotNull ItemAbility action) {
        if (getToolType().defaultAbilities.contains(action)) {
            return true;
        }
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (behavior.canPerformAction(stack, action)) {
                return true;
            }
        }

        return false;
    }

    default InteractionResult definition$onItemUseFirst(ItemStack stack, UseOnContext context) {
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            InteractionResult result = behavior.onItemUseFirst(stack, context);
            if (result.consumesAction()) {
                return result;
            }
        }

        return InteractionResult.PASS;
    }

    default InteractionResult definition$onItemUse(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (behavior.onItemUse(context) == InteractionResult.SUCCESS) {
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    default InteractionResultHolder<ItemStack> definition$use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // TODO: relocate to keybind action when keybind PR happens
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (behavior.onItemRightClick(world, player, hand).getResult() == InteractionResult.SUCCESS) {
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.pass(stack);
    }

    default boolean definition$shouldOpenUIAfterUse(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        for (IToolBehavior<?> behavior : getBehaviorsComponent(stack).behaviors().values()) {
            if (!behavior.shouldOpenUIAfterUse(context)) {
                return false;
            }
        }

        return true;
    }

    default void definition$fillItemCategory(CreativeModeTab category, NonNullList<ItemStack> items) {
        if (isElectric()) {
            items.add(get(Integer.MAX_VALUE));
        } else {
            items.add(get());
        }
    }

    default void definition$appendHoverText(ItemStack stack, Item.TooltipContext context,
                                            List<Component> tooltip, TooltipFlag flag) {
        if (!(stack.getItem() instanceof IGTTool tool)) return;

        IGTToolDefinition toolStats = tool.getToolStats();

        // electric info
        if (this.isElectric()) {
            ElectricStats.addCurrentChargeTooltip(tooltip, getCharge(stack), getMaxCharge(stack), getElectricTier(),
                    false);
        }

        // durability info
        if (!stack.has(DataComponents.UNBREAKABLE)) {
            // Plus 1 to match vanilla behavior where tools can still be used once at zero durability. We want to not
            // show this
            int durability = tool.getTotalMaxDurability(stack);
            int damageRemaining = durability - stack.getDamageValue() + 1;
            if (toolStats.isSuitableForCrafting(stack)) {
                tooltip.add(Component.translatable("item.gtpm.tool.tooltip.crafting_uses",
                        NumberUtils
                                .formatGrouped(damageRemaining / Math.max(1, toolStats.getToolDamagePerCraft(stack)))));
            }
            tooltip.add(Component.translatable("item.gtpm.tool.tooltip.max_uses",
                    NumberUtils.formatGrouped(durability)));
            tooltip.add(new TipLine(Component.translatable("item.gtpm.tool.tooltip.general_uses",
                    NumberUtils.formatGrouped(damageRemaining)), TipRole.STAT,
                    TipMeter.of(damageRemaining, durability + 1L, TipMeter.DURABILITY_START, TipMeter.DURABILITY_END)));
        }

        // attack info
        if (toolStats.isSuitableForAttacking(stack)) {
            tooltip.add(Component.translatable("item.gtpm.tool.tooltip.attack_damage",
                    NumberUtils.formatGrouped(2 + tool.getTotalAttackDamage())));
            tooltip.add(Component.translatable("item.gtpm.tool.tooltip.attack_speed",
                    NumberUtils.formatGrouped(4 + tool.getTotalAttackSpeed())));
        }

        // mining info
        if (toolStats.isSuitableForBlockBreak(stack)) {
            tooltip.add(Component.translatable("item.gtpm.tool.tooltip.mining_speed",
                    NumberUtils.formatGrouped(tool.getTotalToolSpeed())));

            int harvestLevel = tool.getTotalHarvestLevel();
            String harvestName = "item.gtpm.tool.harvest_level." + harvestLevel;
            if (Language.getInstance().has(harvestName)) { // if there's a defined name for the harvest level, use it
                tooltip.add(Component.translatable("item.gtpm.tool.tooltip.harvest_level_extra", harvestLevel,
                        Component.translatable(harvestName)));
            } else {
                tooltip.add(Component.translatable("item.gtpm.tool.tooltip.harvest_level", harvestLevel));
            }
        }

        // behaviors
        boolean addedBehaviorNewLine = false;
        AoESymmetrical aoeDefinition = getAoEDefinition(stack);

        if (!aoeDefinition.isZero()) {
            addedBehaviorNewLine = tooltip.add(CommonComponents.EMPTY);
            tooltip.add(Component.translatable("item.gtpm.tool.behavior.aoe_mining",
                    aoeDefinition.column() * 2 + 1, aoeDefinition.row() * 2 + 1, aoeDefinition.layer() + 1));
        }

        if (stack.has(GTDataComponents.RELOCATE_MINED_BLOCKS)) {
            if (!addedBehaviorNewLine) {
                addedBehaviorNewLine = tooltip.add(CommonComponents.EMPTY);
            }
            tooltip.add(Component.translatable("item.gtpm.tool.behavior.relocate_mining"));
        }

        if (!toolStats.getBehaviors().isEmpty()) {
            if (!addedBehaviorNewLine) {
                tooltip.add(CommonComponents.EMPTY);
            }
            toolStats.getBehaviors().forEach(behavior -> behavior.addInformation(stack, context, tooltip, flag));
        }

        // unique tooltip
        String uniqueTooltip = this.getToolType().getUnlocalizedName() + ".tooltip";
        if (Language.getInstance().has(uniqueTooltip)) {
            tooltip.add(CommonComponents.EMPTY);
            tooltip.add(Component.translatable(uniqueTooltip));
        }

        // innate enchantments
        if (stack.has(GTDataComponents.INNATE_ENCHANTMENTS)) {
            tooltip.add(CommonComponents.EMPTY);

            tooltip.add(Component.translatable("item.gtpm.tool.tooltip.innate_enchantments"));
            stack.addToTooltip(GTDataComponents.INNATE_ENCHANTMENTS, context, tooltip::add, flag);
        }

        tooltip.add(CommonComponents.EMPTY);

        // valid tools
        tooltip.add(Component.translatable("item.gtpm.tool.usable_as",
                getToolClassNames(stack).stream()
                        .filter(s -> Language.getInstance().has("gtpm.tool.class." + s))
                        .map(s -> Component.translatable("gtpm.tool.class." + s))
                        .collect(Component::empty, FormattingUtil::combineComponents,
                                FormattingUtil::combineComponents)));

        // repair info
        if (!stack.has(DataComponents.UNBREAKABLE)) {
            if (GTUtil.isShiftDown()) {
                Material material = getToolMaterial(stack);

                var repairItems = new ObjectArrayList<Component>(2);
                if (!VanillaRecipeHelper.isMaterialWood(material)) {
                    if (material.hasProperty(PropertyKey.INGOT)) {
                        repairItems.add(TagPrefix.ingot.getLocalizedName(material));
                    } else if (material.hasProperty(PropertyKey.GEM)) {
                        repairItems.add(TagPrefix.gem.getLocalizedName(material));
                    }
                }
                if (!ChemicalHelper.get(TagPrefix.plate, material).isEmpty()) {
                    repairItems.add(TagPrefix.plate.getLocalizedName(material));
                }
                if (!repairItems.isEmpty()) {
                    var joined = Component.empty();
                    for (Component item : repairItems) FormattingUtil.combineComponents(joined, item);
                    tooltip.add(Component.translatable("item.gtpm.tool.tooltip.repair_material", joined));
                }
            } else {
                tooltip.add(Component.translatable("item.gtpm.tool.tooltip.repair_info"));
            }
        }
        if (this.isElectric()) {
            tooltip.add(Component.translatable("item.gtpm.tool.replace_tool_head"));
        }
    }

    // Sound Playing
    default void playCraftingSound(@Nullable Player player, ItemStack stack) {
        // player null check for things like auto-crafters
        if (GTPMConfigHolder.INSTANCE.client.toolCraftingSounds && getSound() != null && player != null) {
            if (canPlaySound(stack)) {
                setLastCraftingSoundTime(stack);
                playSound(player);
            }
        }
    }

    default void setLastCraftingSoundTime(ItemStack stack) {
        stack.update(GTDataComponents.GT_TOOL, GTTool.EMPTY,
                tool -> tool.setLastCraftingUse((int) System.currentTimeMillis()));
    }

    default boolean canPlaySound(ItemStack stack) {
        int lastUse = stack.getOrDefault(GTDataComponents.GT_TOOL, GTTool.EMPTY).lastCraftingUse();
        return Math.abs((int) System.currentTimeMillis() - lastUse) > 1000;
    }

    default void playSound(Player player) {
        if (GTPMConfigHolder.INSTANCE.client.toolUseSounds && getSound() != null) {
            player.level().playSound(null, player, getSound().getMainEvent(), SoundSource.PLAYERS, 1F, 1F);
        }
    }

    @Override
    default boolean canCreateUI(Player player, HeldItemUIHolder holder) {
        for (var behavior : getToolStats().getBehaviors()) {
            if (behavior instanceof IToolUIBehavior<?> uiBehavior) {
                if (uiBehavior.canCreateUI(player, holder)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    default UI createUI(Player player, HeldItemUIHolder holder) {
        for (var behavior : getToolStats().getBehaviors()) {
            if (!(behavior instanceof IToolUIBehavior<?> uiBehavior)) {
                continue;
            }
            if (!uiBehavior.canCreateUI(player, holder)) {
                continue;
            }
            return uiBehavior.createUI(player, holder);
        }
        throw new IllegalStateException("No tool behavior exposes an LDLib2 UI for the opened stack.");
    }

    @Override
    default boolean isUIStillValid(Player player, HeldItemUIHolder holder) {
        for (var behavior : getToolStats().getBehaviors()) {
            if (behavior instanceof IToolUIBehavior<?> uiBehavior) {
                if (uiBehavior.canCreateUI(player, holder)) {
                    return uiBehavior.isUIStillValid(player, holder);
                }
            }
        }
        return HeldItemUIProvider.super.isUIStillValid(player, holder);
    }

    default Set<GTToolType> getToolClasses(ItemStack stack) {
        return new HashSet<>(getToolType().toolClasses);
    }

    default Set<String> getToolClassNames(ItemStack stack) {
        return getToolClasses(stack).stream().flatMap(type -> type.toolClassNames.stream()).collect(Collectors.toSet());
    }

    default void attachCapabilities(RegisterCapabilitiesEvent event) {
        for (IToolBehavior<?> behavior : getToolStats().getBehaviors()) {
            if (behavior instanceof IComponentCapability componentCapability) {
                componentCapability.attachCapabilities(event, this.asItem());
            }
        }
        if (this.isElectric()) {
            ElectricStats item = ElectricStats.createElectricItem(0L, getElectricTier());
            item.attachCapabilities(event, this.asItem());
        }
    }

    static int tintColor(ItemStack stack, int index) {
        if (stack.getItem() instanceof IGTTool item) {
            Material material = item.getMaterial();
            // TODO switch around main and secondary color once new textures are added
            return switch (index) {
                case 0, -101 -> {
                    if (item.getToolClasses(stack).contains(GTToolType.CROWBAR)) {
                        if (stack.has(DataComponents.DYED_COLOR)) {
                            // noinspection DataFlowIssue
                            yield stack.get(DataComponents.DYED_COLOR).rgb();
                        }
                    }
                    yield -1;
                }
                case 1, -111 -> material.getMaterialARGB();
                case 2, -121 -> {
                    if (material.getMaterialSecondaryARGB() != -1) {
                        yield material.getMaterialSecondaryARGB();
                    } else {
                        yield material.getMaterialARGB();
                    }
                }
                default -> -1;
            };
        }
        return -1;
    }
}
