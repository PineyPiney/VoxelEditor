package com.pineypiney.voxel_editor

import com.pineypiney.voxel_editor.VoxelEditor.key
import com.pineypiney.voxel_editor.blocks.VoxelBlockEntity
import net.minecraft.block.Block
import net.minecraft.component.DataComponentTypes
import net.minecraft.component.type.CustomModelDataComponent
import net.minecraft.item.BlockItem
import net.minecraft.item.ItemPlacementContext
import net.minecraft.item.ItemUsageContext
import net.minecraft.registry.RegistryKeys
import net.minecraft.util.ActionResult
import kotlin.random.Random

class VoxelItem(block: Block) : BlockItem(block, Settings().registryKey(key(RegistryKeys.ITEM, "voxel"))) {

	override fun useOnBlock(context: ItemUsageContext): ActionResult {
		if(context.player?.isSneaking != true) {
			val ret = super.useOnBlock(context)
			if(ret.isAccepted){
				val colours = context.stack.get(DataComponentTypes.CUSTOM_MODEL_DATA) ?: return ret
				val placeCtx = ItemPlacementContext(context)
				val entity = context.world.getBlockEntity(placeCtx.blockPos) as? VoxelBlockEntity ?: return ret
				entity.setColours(colours.colors)
			}
			return ret
		}

		context.stack.set(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelDataComponent(emptyList(), emptyList(), emptyList(), List(6){ Random.nextInt(-16777216, -1) }))

		context.player

		return ActionResult.PASS
	}
}