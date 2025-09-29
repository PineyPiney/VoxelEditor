package com.pineypiney.voxel_editor.export_options

import com.pineypiney.voxel_editor.SelectionArea
import com.pineypiney.voxel_editor.blocks.ModBlocks
import com.pineypiney.voxel_editor.blocks.VoxelBlockEntity
import com.pineypiney.voxel_editor.serialising.MeshBuilder
import com.pineypiney.voxel_editor.serialising.VertexDataType
import com.pineypiney.voxel_editor.util.write
import com.pineypiney.voxel_editor.util.writeInt
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import net.minecraft.client.world.ClientWorld
import org.joml.Vector3f
import org.joml.Vector4f
import org.lwjgl.glfw.GLFW
import org.lwjgl.opengl.GL11C
import org.lwjgl.opengl.GL15C
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.collections.contains

enum class ExportFileType(val key: String, val extension: String) {

	OBJ("options.pve.exportType.obj", "obj"){
		override fun export(file: File, world: ClientWorld, area: SelectionArea, options: VoxelExportOptions) {
			exportOBJ(file, world, area, options)
		}
	},
	GLB("options.pve.exportType.glb", "glb"){
		override fun export(file: File, world: ClientWorld, area: SelectionArea, options: VoxelExportOptions) {
			exportGLTF(file, world, area, options)
		}
	};

	abstract fun export(file: File, world: ClientWorld, area: SelectionArea, options: VoxelExportOptions)

	companion object {
		fun byOrdinal(ordinal: Int) = ExportFileType.entries[ordinal]

		fun getMeshData(world: ClientWorld, area: SelectionArea, options: VoxelExportOptions): MeshBuilder{

			val faces = MeshBuilder(
				if(options.includeNormals.value) "normals" else null,
				if(options.includeTangents.value) "tangents" else null,
				if(options.colourStorage.value == ColourStorage.VERTEX_COLOURS) "colours" else null,
			)

			for(pos in area.iterator() ?: return faces) {
				if(world.getBlockState(pos).block != ModBlocks.VOXEL) continue
				val entity = world.getBlockEntity(pos) as? VoxelBlockEntity ?: continue

				val x = pos.x.toFloat()
				val y = pos.y.toFloat()
				val z = pos.z.toFloat()

				val p0 = Vector3f(x, y, z)
				val p1 = Vector3f(x, y, z + 1)
				val p2 = Vector3f(x, y + 1, z)
				val p3 = Vector3f(x, y + 1, z + 1)
				val p4 = Vector3f(x + 1, y, z)
				val p5 = Vector3f(x + 1, y, z + 1)
				val p6 = Vector3f(x + 1, y + 1, z)
				val p7 = Vector3f(x + 1, y + 1, z + 1)

				faces.add(p0, p4, p5).normals(Vector3f(0f, -1f, 0f)).tangents(Vector4f(1f, 0f, 0f, 1f)).colours(entity.downColour)
				faces.add(p5, p1, p0).normals(Vector3f(0f, -1f, 0f)).tangents(Vector4f(1f, 0f, 0f, 1f)).colours(entity.downColour)
				faces.add(p2, p3, p7).normals(Vector3f(0f, 1f, 0f)).tangents(Vector4f(1f, 0f, 0f, 1f)).colours(entity.upColour)
				faces.add(p7, p6, p2).normals(Vector3f(0f, 1f, 0f)).tangents(Vector4f(1f, 0f, 0f, 1f)).colours(entity.upColour)
				faces.add(p0, p2, p6).normals(Vector3f(0f, 0f, -1f)).tangents(Vector4f(-1f, 0f, 0f, 1f)).colours(entity.northColour)
				faces.add(p6, p4, p0).normals(Vector3f(0f, 0f, -1f)).tangents(Vector4f(-1f, 0f, 0f, 1f)).colours(entity.northColour)
				faces.add(p1, p5, p7).normals(Vector3f(0f, 0f, 1f)).tangents(Vector4f(1f, 0f, 0f, 1f)).colours(entity.southColour)
				faces.add(p7, p3, p1).normals(Vector3f(0f, 0f, 1f)).tangents(Vector4f(1f, 0f, 0f, 1f)).colours(entity.southColour)
				faces.add(p0, p1, p3).normals(Vector3f(-1f, 0f, 0f)).tangents(Vector4f(0f, 0f, 1f, 1f)).colours(entity.westColour)
				faces.add(p3, p2, p0).normals(Vector3f(-1f, 0f, 0f)).tangents(Vector4f(0f, 0f, 1f, 1f)).colours(entity.westColour)
				faces.add(p4, p6, p7).normals(Vector3f(1f, 0f, 0f)).tangents(Vector4f(0f, 0f, -1f, 1f)).colours(entity.eastColour)
				faces.add(p7, p5, p4).normals(Vector3f(1f, 0f, 0f)).tangents(Vector4f(0f, 0f, -1f, 1f)).colours(entity.eastColour)
			}

			return faces
		}

		fun <E> indexOfOrAdd(collection: MutableCollection<E>, value: E): Int{
			val index = collection.indexOf(value)
			if(index != -1) return index
			collection.add(value)
			return collection.size - 1
		}

		fun objFormat(vertex: MeshBuilder.Vertex, positions: MutableSet<Vector3f>, data: Map<String, MutableList<VertexDataType>>): String{
			val str = StringBuilder((indexOfOrAdd(positions, vertex.pos) + 1).toString())
			if(data.isNotEmpty()) str.append('/')
			if(data.contains("tex") && vertex.parts.contains("tex")) str.append(indexOfOrAdd(data["tex"]!!, vertex.parts["tex"]!!) + 1)
			if(data.contains("normals") && vertex.parts.contains("normal")) str.append("/${indexOfOrAdd(data["normals"]!!, vertex.parts["normal"]!!) + 1}")

			return str.toString()
		}

		fun exportOBJ(file: File, world: ClientWorld, area: SelectionArea, options: VoxelExportOptions){
			val positions = mutableSetOf<Vector3f>()

			val indices = mutableListOf<String>()

			val faces = getMeshData(world, area, options)
			val data = faces.parts.associateWith { mutableListOf<VertexDataType>() }
			for((v1, v2, v3) in faces){
				indices.add(objFormat(v1, positions, data) + " " +
						objFormat(v2, positions, data) + " " +
						objFormat(v3, positions, data))
			}


			val stream = file.outputStream()
			val writer = stream.writer()
			for(pos in positions) writer.appendLine("v ${pos.x} ${pos.y} ${pos.z}")
			writer.appendLine()

			val texData = data["tex"]
			if(texData != null) {
				for (tex in texData) writer.appendLine("vt ${tex.stringify()}")
				writer.appendLine()
			}

			val normalData = data["normals"]
			if(normalData != null) {
				for (tex in normalData) writer.appendLine("vn ${tex.stringify()}")
				writer.appendLine()
			}

			for(face in indices) writer.appendLine("f $face")

			stream.close()
			writer.close()
		}

		fun exportGLTF(file: File, world: ClientWorld, area: SelectionArea, options: VoxelExportOptions){

			val buffers = mutableListOf<ByteBuffer>()
			val accessors = mutableListOf<JsonObject>()
			var bufferOffset = 0
			val bufferViews = mutableListOf<JsonObject>()

			fun addAccessor(compType: Int, type: String, size: Int, minMax: Pair<Vector3f, Vector3f>? = null){
				accessors.add(buildJsonObject {
					put("bufferView", bufferViews.size)
					put("componentType", compType)
					put("count", size)
					if(minMax != null) {
						putJsonArray("min") {
							add(minMax.first.x)
							add(minMax.first.y)
							add(minMax.first.z)
						}
						putJsonArray("max") {
							add(minMax.second.x)
							add(minMax.second.y)
							add(minMax.second.z)
						}
					}
					put("type", type)
				})
			}

			fun addBufferView(buffer: ByteBuffer, target: Int){
				bufferViews.add(buildJsonObject {
					put("buffer", 0)
					put("byteLength", buffer.capacity())
					put("byteOffset", bufferOffset)
					put("target", target)
				})
				buffers.add(buffer)
				bufferOffset += buffer.capacity()
			}

			val mesh = getMeshData(world, area, options)
			val vertices = mutableListOf<MeshBuilder.Vertex>()
			val indicesType = if(mesh.faces.size < 21845) GL11C.GL_UNSIGNED_SHORT else GL11C.GL_UNSIGNED_INT

			val indices = ByteBuffer.allocate(mesh.faces.size * if(indicesType == GL11C.GL_UNSIGNED_INT) 12 else 6).order(ByteOrder.LITTLE_ENDIAN)

			if(indicesType == GL11C.GL_UNSIGNED_INT) {
				for ((v1, v2, v3) in mesh) {
					indices.putInt(indexOfOrAdd(vertices, v1))
					indices.putInt(indexOfOrAdd(vertices, v2))
					indices.putInt(indexOfOrAdd(vertices, v3))
				}
			}
			else {
				for ((v1, v2, v3) in mesh) {
					indices.putShort(indexOfOrAdd(vertices, v1).toShort())
					indices.putShort(indexOfOrAdd(vertices, v2).toShort())
					indices.putShort(indexOfOrAdd(vertices, v3).toShort())
				}
			}

			val json = buildJsonObject{
				putJsonObject("asset"){
					put("generator", "Piney's Voxel Editor")
					put("version", "2.0")
				}
				put("scene", 0)
				putJsonArray("scenes"){
					addJsonObject {
						put("name", "Scene")
						putJsonArray("nodes"){
							if(mesh.faces.isNotEmpty()) add(0)
						}
					}
				}
				putJsonArray("nodes"){
					if(mesh.faces.isEmpty()) return@putJsonArray
					addJsonObject {
						put("name", "Voxel Object")
						put("mesh", 0)
					}
				}
				putJsonArray("meshes"){
					if(mesh.faces.isEmpty()) return@putJsonArray
					addJsonObject {
						put("name", "Voxel Object")
						putJsonArray("primitives"){
							addJsonObject {
								putJsonObject("attributes"){
									put("POSITION", accessors.size)
									val posData = ByteBuffer.allocate(vertices.size * 12).order(ByteOrder.LITTLE_ENDIAN)
									val otherData = mutableMapOf<String, ByteBuffer>()

									val minPos = Vector3f(vertices.first().pos)
									val maxPos = Vector3f(vertices.first().pos)
									for(vertex in vertices){
										posData.putFloat(vertex.pos.x)
										posData.putFloat(vertex.pos.y)
										posData.putFloat(vertex.pos.z)

										vertex.putParts(otherData, vertices.size)

										minPos.min(vertex.pos)
										maxPos.max(vertex.pos)
									}

									addAccessor(GL11C.GL_FLOAT, "VEC3", vertices.size, minPos to maxPos)
									addBufferView(posData, GL15C.GL_ARRAY_BUFFER)

									otherData["tex"]?.let {
										put("TEXCOORD_0", accessors.size)
										addAccessor(GL11C.GL_FLOAT, "VEC2", vertices.size)
										addBufferView(it, GL15C.GL_ARRAY_BUFFER)
									}
									otherData["colour"]?.let {
										put("COLOR_0", accessors.size)
										addAccessor(GL11C.GL_UNSIGNED_BYTE, "VEC3", vertices.size)
										addBufferView(it, GL15C.GL_ARRAY_BUFFER)
									}

									otherData["normal"]?.let {
										put("NORMAL", accessors.size)
										addAccessor(GL11C.GL_FLOAT, "VEC3", vertices.size)
										addBufferView(it, GL15C.GL_ARRAY_BUFFER)
									}
									otherData["tangent"]?.let {
										put("TANGENT", accessors.size)
										addAccessor(GL11C.GL_FLOAT, "VEC4", vertices.size)
										addBufferView(it, GL15C.GL_ARRAY_BUFFER)
									}
								}
								GLFW.GLFW_KEY_T
								put("indices", accessors.size)
								addAccessor(indicesType, "SCALAR", mesh.faces.size * 3)
								addBufferView(indices, GL15C.GL_ELEMENT_ARRAY_BUFFER)
							}
						}
					}
				}
				if(options.colourStorage.value == ColourStorage.TEXTURE){
					putJsonArray("textures"){
						addJsonObject {
							put("samplers", 0)
							put("source", 0)
						}
					}
					putJsonArray("images"){
						addJsonObject {
							put("bufferView", bufferViews.size)
							put("mimeType", "image/png")
							put("name", "voxel_image")
						}
					}
					putJsonArray("samplers"){
						addJsonObject {
							put("magFilter", GL11C.GL_LINEAR)
							put("minFilter", GL11C.GL_LINEAR_MIPMAP_LINEAR)
						}
					}
					addBufferView(ByteBuffer.allocate(0), 0)
				}

				putJsonArray("accessors"){
					for(accessor in accessors) add(accessor)
				}
				putJsonArray("bufferViews"){
					for(bufferView in bufferViews) add(bufferView)
				}
				putJsonArray("buffers"){
					addJsonObject {
						put("byteLength", buffers.sumOf { it.capacity() })
					}
				}
			}

			val jsonData = json.toString()

			val jsonSize = jsonData.length
			val binSize = buffers.sumOf { it.capacity() }

			val stream = file.outputStream()

			// Header
			stream.write("glTF")
			stream.writeInt(2)
			stream.writeInt(jsonSize + binSize + 28)

			// Json
			stream.writeInt(jsonSize)
			stream.write("JSON")
			stream.write(jsonData)

			// Bin
			stream.writeInt(binSize)
			stream.write("BIN\u0000")
			for(buffer in buffers){
				stream.write(buffer.array())
			}

			stream.close()
		}
	}
}