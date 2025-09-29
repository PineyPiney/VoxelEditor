package com.pineypiney.voxel_editor.blocks

import com.pineypiney.voxel_editor.VoxelEditor.id
import com.pineypiney.voxel_editor.VoxelEditor.key
import com.pineypiney.voxel_editor.VoxelItem
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents
import net.fabricmc.fabric.api.`object`.builder.v1.block.entity.FabricBlockEntityTypeBuilder
import net.minecraft.block.AbstractBlock
import net.minecraft.block.Block
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.item.BlockItem
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.text.Text

object ModBlocks {

	val VOXEL = VoxelBlock()
	val VOXEL_ENTITY: BlockEntityType<VoxelBlockEntity> = FabricBlockEntityTypeBuilder.create(::VoxelBlockEntity, VOXEL).build()
	val VOXEL_ITEM = VoxelItem(VOXEL)

	val NOXEL = Block(AbstractBlock.Settings.create().breakInstantly().dropsNothing().registryKey(key(RegistryKeys.BLOCK, "noxel")))
	val NOXEL_ITEM = BlockItem(NOXEL, Item.Settings().registryKey(key(RegistryKeys.ITEM, "noxel")))

	val GROUP_KEY = RegistryKey.of(Registries.ITEM_GROUP.getKey(), id("voxels"))
	val VOXEL_ITEM_GROUP = FabricItemGroup.builder()
		.icon{ ItemStack(VOXEL_ITEM) }
		.displayName(Text.translatable("itemGroup.voxels"))
		.build()

	fun registerBlocks(){
		Registry.register(Registries.BLOCK, id("voxel"), VOXEL)
		Registry.register(Registries.BLOCK_ENTITY_TYPE, id("voxel"), VOXEL_ENTITY)
		Registry.register(Registries.ITEM, id("voxel"), VOXEL_ITEM)
		Registry.register(Registries.BLOCK, id("noxel"), NOXEL)
		Registry.register(Registries.ITEM, id("noxel"), NOXEL_ITEM)

		Registry.register(Registries.ITEM_GROUP, GROUP_KEY, VOXEL_ITEM_GROUP)
		ItemGroupEvents.modifyEntriesEvent(GROUP_KEY).register { group ->
			group.add(VOXEL_ITEM)
			group.add(NOXEL_ITEM)
		}
	}
}