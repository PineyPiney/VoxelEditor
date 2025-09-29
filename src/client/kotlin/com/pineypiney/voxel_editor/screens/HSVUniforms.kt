package com.pineypiney.voxel_editor.screens

import com.mojang.blaze3d.buffers.GpuBufferSlice
import com.mojang.blaze3d.buffers.Std140Builder
import com.mojang.blaze3d.buffers.Std140SizeCalculator
import net.minecraft.client.gl.DynamicUniformStorage
import org.joml.Vector2f
import org.joml.Vector2fc
import org.joml.Vector3f
import org.joml.Vector3fc
import java.nio.ByteBuffer

class HSVUniforms : AutoCloseable {

	val SIZE = Std140SizeCalculator().putVec3().putVec2().get()
	private val storage = DynamicUniformStorage<UniformValue>("HSV Colour UBO", SIZE, 2)

	fun clear() = this.storage.clear()
	override fun close() = this.storage.close()

	fun write(hsv: Vector3fc, mouse: Vector2fc): GpuBufferSlice = this.storage.write(UniformValue(Vector3f(hsv), Vector2f(mouse)))

	class UniformValue(val hsv: Vector3f, val mouse: Vector2f) : DynamicUniformStorage.Uploadable{
		override fun write(buffer: ByteBuffer) {
			Std140Builder.intoBuffer(buffer).putVec2(mouse).putFloat(hsv.x).putFloat(hsv.y).putFloat(hsv.z)
		}
	}
}