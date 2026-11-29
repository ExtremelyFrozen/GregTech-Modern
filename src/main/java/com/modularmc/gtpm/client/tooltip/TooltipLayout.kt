package com.modularmc.gtpm.client.tooltip

import com.modularmc.gtpm.GTPM
import com.modularmc.gtpm.api.tooltip.TipLine
import com.modularmc.gtpm.api.tooltip.TipRole

import net.minecraft.client.Minecraft
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderTooltipEvent

import com.mojang.datafixers.util.Either

@EventBusSubscriber(modid = GTPM.MOD_ID, value = [Dist.CLIENT])
object TooltipLayout {
	@JvmRecord
	data class Row(val line: TipLine, val topPadding: Int, val maxWidth: Int) : TooltipComponent

	@JvmStatic
	@SubscribeEvent
	fun gather(event: RenderTooltipEvent.GatherComponents) {
		val elements = event.tooltipElements
		val screenWidth = minOf(event.screenWidth, Minecraft.getInstance().window.guiScaledWidth)
		val preferred = (screenWidth / 2).coerceIn(48, 264)
		val width = if (event.maxWidth > 0) minOf(preferred, event.maxWidth) else preferred
		var previousIndented = false
		var previousRole: TipRole? = null
		for (index in elements.indices) {
			val line = elements[index].left().orElse(null) as? TipLine
			if (line == null) {
				previousIndented = false
				previousRole = null
				continue
			}
			val role = line.role()
			val indented = ClientTipLine.indent(role) != 0
			val startsGroup = role == TipRole.HEADING || role == TipRole.EXPAND ||
				(previousIndented && !indented) || (role == TipRole.LORE && previousRole != TipRole.LORE)
			val padding = if (index > 1 && startsGroup) 4 else 0
			elements[index] = Either.right(Row(line, padding, width))
			previousIndented = indented
			previousRole = role
		}
	}
}
