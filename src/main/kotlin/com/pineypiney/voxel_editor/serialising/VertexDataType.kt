package com.pineypiney.voxel_editor.serialising

import org.joml.Vector2f
import org.joml.Vector3f
import org.joml.Vector3i
import org.joml.Vector4f
import java.nio.ByteBuffer

abstract class VertexDataType(val bytes: Int) {

	abstract fun stringify(separator: String = " "): String
	abstract fun bytify(buffer: ByteBuffer)

	class Vec2Data(val vec: Vector2f): VertexDataType(8){
		override fun stringify(separator: String) = "${vec.x}$separator${vec.y}"
		override fun bytify(buffer: ByteBuffer){
			buffer.putFloat(vec.x)
			buffer.putFloat(vec.y)
		}

		override fun equals(other: Any?): Boolean {
			return other is Vec2Data && vec == other.vec
		}

		override fun hashCode(): Int {
			return vec.hashCode()
		}
	}
	class Vec3Data(val vec: Vector3f): VertexDataType(12){
		override fun stringify(separator: String) = "${vec.x}$separator${vec.y}$separator${vec.z}"

		override fun bytify(buffer: ByteBuffer){
			buffer.putFloat(vec.x)
			buffer.putFloat(vec.y)
			buffer.putFloat(vec.z)
		}

		override fun equals(other: Any?): Boolean {
			return other is Vec3Data && vec == other.vec
		}

		override fun hashCode(): Int {
			return vec.hashCode()
		}
	}
	class Vec3iData(val vec: Vector3i): VertexDataType(12){
		override fun stringify(separator: String) = "${vec.x}$separator${vec.y}$separator${vec.z}"

		override fun bytify(buffer: ByteBuffer){
			buffer.putInt(vec.x)
			buffer.putInt(vec.y)
			buffer.putInt(vec.z)
		}

		override fun equals(other: Any?): Boolean {
			return other is Vec3Data && vec == other.vec
		}

		override fun hashCode(): Int {
			return vec.hashCode()
		}
	}
	class Vec3bData(val b1: Byte, val b2: Byte, val b3: Byte): VertexDataType(3){

		constructor(int: Int): this(((int shr 16) and 255).toByte(), ((int shr 8) and 255).toByte(), (int and 255).toByte())
		override fun stringify(separator: String) = "$b1$separator$b2$separator$b3"

		override fun bytify(buffer: ByteBuffer){
			buffer.put(b1)
			buffer.put(b2)
			buffer.put(b3)
		}

		override fun equals(other: Any?): Boolean {
			return other is Vec3bData && b1 == other.b1 && b2 == other.b2 && b3 == other.b3
		}

		override fun hashCode(): Int {
			return b1.hashCode() + b2.hashCode() * 31 + b3.hashCode() * 961
		}
	}
	class Vec4Data(val vec: Vector4f): VertexDataType(16){
		override fun stringify(separator: String) = "${vec.x}$separator${vec.y}$separator${vec.z}$separator${vec.w}"

		override fun bytify(buffer: ByteBuffer){
			buffer.putFloat(vec.x)
			buffer.putFloat(vec.y)
			buffer.putFloat(vec.z)
		}

		override fun equals(other: Any?): Boolean {
			return other is Vec4Data && vec == other.vec
		}

		override fun hashCode(): Int {
			return vec.hashCode()
		}
	}
}