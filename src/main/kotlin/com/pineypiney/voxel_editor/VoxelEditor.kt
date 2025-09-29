package com.pineypiney.voxel_editor

import com.pineypiney.voxel_editor.blocks.ModBlocks
import com.pineypiney.voxel_editor.blocks.VoxelBlockEntity
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents
import net.minecraft.component.DataComponentTypes
import net.minecraft.item.ItemStack
import net.minecraft.registry.Registry
import net.minecraft.registry.RegistryKey
import net.minecraft.util.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object VoxelEditor : ModInitializer {

    const val MOD_ID = "pve"
    val logger: Logger = LoggerFactory.getLogger("Piney's Voxel Editor")

	override fun onInitialize() {
        ModBlocks.registerBlocks()
		ModChunkGenerators.registerChunkGenerator()
		ModPayloads.registerPayloads()

		// When middle-clicking VoxelBlock copy colours to ItemStack
		PlayerPickItemEvents.BLOCK.register { player, pos, state, _ ->
			if(state.block == ModBlocks.VOXEL){
				val entity = player.world.getBlockEntity(pos) as? VoxelBlockEntity
				val stack = ItemStack(ModBlocks.VOXEL)
				if(entity != null) stack.set(DataComponentTypes.CUSTOM_MODEL_DATA, entity.getCustomModelData())
				stack
			}
			else null
		}
	}

    fun id(path: String): Identifier = Identifier.of(MOD_ID, path)
    fun <T> key(registry: RegistryKey<out Registry<T>>, path: String): RegistryKey<T> = RegistryKey.of(registry, id(path))
}