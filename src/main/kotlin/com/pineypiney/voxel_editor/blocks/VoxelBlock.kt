package com.pineypiney.voxel_editor.blocks

import com.mojang.serialization.MapCodec
import com.pineypiney.voxel_editor.VoxelEditor.key
import net.minecraft.block.BlockState
import net.minecraft.block.BlockWithEntity
import net.minecraft.block.entity.BlockEntity
import net.minecraft.entity.LivingEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.ItemStack
import net.minecraft.registry.RegistryKeys
import net.minecraft.util.math.BlockPos
import net.minecraft.world.World

class VoxelBlock() : BlockWithEntity(Settings.create().breakInstantly().dropsNothing().registryKey(key(RegistryKeys.BLOCK, "voxel"))) {

	constructor(settings: Settings): this()

	override fun onPlaced(world: World, pos: BlockPos, state: BlockState, placer: LivingEntity?, itemStack: ItemStack) {
		if(placer !is PlayerEntity) return

	}

	override fun createBlockEntity(pos: BlockPos, state: BlockState): BlockEntity {
		return VoxelBlockEntity(pos, state)
	}

	override fun getCodec(): MapCodec<out BlockWithEntity> {
		return createCodec(::VoxelBlock)
	}
}