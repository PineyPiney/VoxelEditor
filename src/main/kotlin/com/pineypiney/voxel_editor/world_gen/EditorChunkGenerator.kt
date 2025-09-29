package com.pineypiney.voxel_editor.world_gen

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.pineypiney.voxel_editor.blocks.ModBlocks
import net.minecraft.block.Blocks
import net.minecraft.registry.RegistryWrapper
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.structure.StructureSet
import net.minecraft.util.math.BlockPos
import net.minecraft.world.ChunkRegion
import net.minecraft.world.HeightLimitView
import net.minecraft.world.Heightmap
import net.minecraft.world.biome.Biome
import net.minecraft.world.biome.source.BiomeAccess
import net.minecraft.world.biome.source.FixedBiomeSource
import net.minecraft.world.chunk.Chunk
import net.minecraft.world.gen.StructureAccessor
import net.minecraft.world.gen.chunk.Blender
import net.minecraft.world.gen.chunk.ChunkGenerator
import net.minecraft.world.gen.chunk.VerticalBlockSample
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator
import net.minecraft.world.gen.noise.NoiseConfig
import java.util.concurrent.CompletableFuture
import java.util.stream.Stream

class EditorChunkGenerator(val biome: RegistryEntry<Biome>) : ChunkGenerator(FixedBiomeSource(biome)) {

	override fun carve(chunkRegion: ChunkRegion, seed: Long, noiseConfig: NoiseConfig, biomeAccess: BiomeAccess, structureAccessor: StructureAccessor, chunk: Chunk) {

	}

	override fun buildSurface(region: ChunkRegion, structures: StructureAccessor, noiseConfig: NoiseConfig, chunk: Chunk) {

	}

	override fun populateEntities(region: ChunkRegion) {

	}

	override fun populateNoise(blender: Blender, noiseConfig: NoiseConfig, structureAccessor: StructureAccessor, chunk: Chunk): CompletableFuture<Chunk> {

		val heightmap = chunk.getHeightmap(Heightmap.Type.WORLD_SURFACE_WG)
		val state = ModBlocks.NOXEL.defaultState

		for(i in 0..15){
			for(j in 0..15){
				chunk.setBlockState(BlockPos(i, -1, j), state)
				heightmap.trackUpdate(i, -1, j, state)
			}
		}
		return CompletableFuture.completedFuture(chunk)
	}

	override fun getMinimumY(): Int {
		return -2032
	}

	override fun getSeaLevel(): Int {
		return minimumY
	}

	override fun getWorldHeight(): Int {
		return 4064
	}

	override fun getHeight(x: Int, z: Int, heightmap: Heightmap.Type, world: HeightLimitView, noiseConfig: NoiseConfig): Int {
		return minimumY
	}

	override fun getColumnSample(x: Int, z: Int, world: HeightLimitView, noiseConfig: NoiseConfig): VerticalBlockSample {
		val array = Array(64){ Blocks.AIR.defaultState }
		array[63] = ModBlocks.NOXEL.defaultState
		return VerticalBlockSample(minimumY, array)
	}

	override fun createStructurePlacementCalculator(structureSetRegistry: RegistryWrapper<StructureSet>, noiseConfig: NoiseConfig, seed: Long): StructurePlacementCalculator {
		return StructurePlacementCalculator.create(noiseConfig, seed, biomeSource, Stream.empty())
	}

	override fun appendDebugHudText(text: List<String>, noiseConfig: NoiseConfig, pos: BlockPos) {

	}

	override fun getCodec(): MapCodec<out ChunkGenerator> {
		return CODEC
	}

	companion object {
		val CODEC: MapCodec<EditorChunkGenerator> = RecordCodecBuilder.mapCodec { instance ->
			instance.group(
				Biome.REGISTRY_CODEC.fieldOf("biome").forGetter(EditorChunkGenerator::biome)
			).apply(instance, ::EditorChunkGenerator)
		}
	}
}