package com.pineypiney.voxel_editor

import com.pineypiney.voxel_editor.VoxelEditor.id
import com.pineypiney.voxel_editor.world_gen.EditorChunkGenerator
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry

object ModChunkGenerators {

	fun registerChunkGenerator(){
		Registry.register(Registries.CHUNK_GENERATOR, id("editor"), EditorChunkGenerator.CODEC)

		VoxelEditor.logger.info("Registered Chunk Generator")
	}
}