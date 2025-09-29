package com.pineypiney.voxel_editor

import com.pineypiney.voxel_editor.blocks.ModBlocks
import com.pineypiney.voxel_editor.blocks.VoxelBlockEntity
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry
import net.minecraft.util.Colors

object VoxelEditorClient : ClientModInitializer {
	override fun onInitializeClient() {

		ModKeybinds.registerKeybinds()

		ColorProviderRegistry.BLOCK.register({ _, view, pos, tint ->
			val entity = view?.getBlockEntity(pos) as? VoxelBlockEntity ?: return@register VoxelBlockEntity.WHITE
			when(tint){
				0 -> entity.upColour
				1 -> entity.downColour
				2 -> entity.northColour
				3 -> entity.eastColour
				4 -> entity.southColour
				5 -> entity.westColour
				else -> entity.upColour
			}
		}, ModBlocks.VOXEL)

		ColorProviderRegistry.BLOCK.register({ _, _, pos, _ ->
			if(pos != null && pos.y == -1 && (pos.x == 0 || pos.z == 0)) Colors.RED
			else Colors.GRAY
		}, ModBlocks.NOXEL)

	}
}