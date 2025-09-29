package com.pineypiney.voxel_editor.blocks

import net.minecraft.block.BlockState
import net.minecraft.block.entity.BlockEntity
import net.minecraft.component.type.CustomModelDataComponent
import net.minecraft.nbt.NbtCompound
import net.minecraft.registry.RegistryWrapper
import net.minecraft.storage.ReadView
import net.minecraft.storage.WriteView
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.Vec3i
import kotlin.jvm.optionals.getOrNull

class VoxelBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(ModBlocks.VOXEL_ENTITY, pos, state) {

	var upColour: Int = colourToInt(255, 0, 0)
	var downColour: Int = colourToInt(255, 255, 0)
	var northColour: Int = colourToInt(0, 255, 0)
	var eastColour: Int = colourToInt(0, 255, 255)
	var southColour: Int = colourToInt(0, 0, 255)
	var westColour: Int = colourToInt(255, 0, 255)

	fun setColours(colour: Int){
		upColour = colour
		downColour = colour
		northColour = colour
		eastColour = colour
		southColour = colour
		westColour = colour
	}

	fun setColours(list: List<Int>){
		upColour = list.getOrNull(0) ?: return
		downColour = list.getOrNull(1) ?: return
		northColour = list.getOrNull(2) ?: return
		eastColour = list.getOrNull(3) ?: return
		southColour = list.getOrNull(4) ?: return
		westColour = list.getOrNull(5) ?: return
	}

	override fun writeData(view: WriteView) {
		view.putIntArray("colours", intArrayOf(upColour, downColour, northColour, eastColour, southColour, westColour))
	}

	override fun readData(view: ReadView) {
		val colours = view.getOptionalIntArray("colours").getOrNull() ?: return
		upColour = colours[0]
		downColour = colours[1]
		northColour = colours[2]
		eastColour = colours[3]
		southColour = colours[4]
		westColour = colours[5]
	}

	override fun toInitialChunkDataNbt(registries: RegistryWrapper.WrapperLookup): NbtCompound {
		return createNbt(registries)
	}

	fun getCustomModelData() = CustomModelDataComponent(emptyList(), emptyList(), emptyList(), listOf(upColour, downColour, northColour, eastColour, southColour, westColour))

	companion object {

		fun colourToInt(r: Int, g: Int, b: Int) = (255 shl 24) or (r shl 16) or (g shl 8) or b
		fun intToRGB(int: Int) = Vec3i((int shr 16) and 255, (int shr 8) and 255, int and 255)

		val WHITE = -1
	}
}