package com.pineypiney.voxel_editor.serialising

import org.joml.Vector3f
import org.joml.Vector4f
import java.nio.ByteBuffer
import java.nio.ByteOrder

class MeshBuilder(val parts: Set<String>) : Iterable<Triple<MeshBuilder.Vertex, MeshBuilder.Vertex, MeshBuilder.Vertex>> {

	constructor(vararg parts: String?): this(parts.filterNotNull().toSet())
	val faces = mutableListOf<Triple<Vertex, Vertex, Vertex>>()

	fun add(pos1: Vector3f, pos2: Vector3f, pos3: Vector3f): MeshBuilder{
		faces.add(Triple(Vertex(pos1), Vertex(pos2), Vertex(pos3)))
		return this
	}

	fun normals(normal: Vector3f): MeshBuilder{
		if(parts.contains("normals")) {
			val face = faces.last()
			face.first["normal"] = VertexDataType.Vec3Data(normal)
			face.second["normal"] = VertexDataType.Vec3Data(normal)
			face.third["normal"] = VertexDataType.Vec3Data(normal)
		}
		return this
	}

	fun tangents(tangent: Vector4f): MeshBuilder{
		if(parts.contains("tangents")) {
			val face = faces.last()
			face.first["tangent"] = VertexDataType.Vec4Data(tangent)
			face.second["tangent"] = VertexDataType.Vec4Data(tangent)
			face.third["tangent"] = VertexDataType.Vec4Data(tangent)
		}
		return this
	}

	fun colours(colour: Int): MeshBuilder{
		if(parts.contains("colours")) {
			val face = faces.last()
			face.first["colour"] = VertexDataType.Vec3bData(colour)
			face.second["colour"] = VertexDataType.Vec3bData(colour)
			face.third["colour"] = VertexDataType.Vec3bData(colour)
		}
		return this
	}

	override fun iterator(): Iterator<Triple<Vertex, Vertex, Vertex>> = faces.iterator()

	class Vertex(val pos: Vector3f){
		val parts = mutableMapOf<String, VertexDataType>()

		operator fun set(key: String, value: VertexDataType){
			parts[key] = value
		}

		fun putParts(data: MutableMap<String, ByteBuffer>, numVertices: Int){
			for((name, part) in parts){
				val buffer = data[name] ?: ByteBuffer.allocate(numVertices * part.bytes).also { data[name] = it }.order(ByteOrder.LITTLE_ENDIAN)
				part.bytify(buffer)
			}
		}

		override fun equals(other: Any?): Boolean {
			return other is Vertex && pos == other.pos && parts.all { (key, value) -> value == other.parts[key] }
		}

		override fun hashCode(): Int {
			return (31 * pos.hashCode()) + parts.hashCode()
		}
	}
}