package com.pineypiney.voxel_editor

import com.pineypiney.voxel_editor.networking.VoxelColourC2SPayload
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.component.DataComponentTypes
import net.minecraft.component.type.CustomModelDataComponent

object ModPayloads {

	fun registerPayloads(){
		PayloadTypeRegistry.playC2S().register(VoxelColourC2SPayload.ID, VoxelColourC2SPayload.CODEC)

		ServerPlayNetworking.registerGlobalReceiver(VoxelColourC2SPayload.ID){ payload, ctx ->
			val stack = ctx.player().mainHandStack

			if(stack.components.contains(DataComponentTypes.CUSTOM_MODEL_DATA)) stack.set(DataComponentTypes.CUSTOM_MODEL_DATA,
				CustomModelDataComponent(emptyList(), emptyList(), emptyList(), listOf(payload.colour, payload.colour, payload.colour, payload.colour, payload.colour, payload.colour))
			)
		}
	}
}