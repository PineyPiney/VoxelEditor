package com.pineypiney.voxel_editor.networking

import com.pineypiney.voxel_editor.VoxelEditor.id
import net.minecraft.network.codec.PacketCodecs
import net.minecraft.network.packet.CustomPayload

class VoxelColourC2SPayload(val colour: Int) : CustomPayload {

	override fun getId(): CustomPayload.Id<out CustomPayload> = ID

	companion object {
		val VOXEL_COLOUR_PAYLOAD_ID = id("voxel_colour")
		val ID = CustomPayload.Id<VoxelColourC2SPayload>(VOXEL_COLOUR_PAYLOAD_ID)
		val CODEC = PacketCodecs.INTEGER.xmap<VoxelColourC2SPayload>(::VoxelColourC2SPayload, VoxelColourC2SPayload::colour)
	}
}