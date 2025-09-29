package com.pineypiney.voxel_editor

import com.mojang.blaze3d.buffers.GpuBuffer
import com.mojang.blaze3d.systems.RenderPass.RenderObject
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer
import com.mojang.blaze3d.textures.GpuTextureView
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gl.RenderPipelines
import net.minecraft.client.render.BufferBuilder
import net.minecraft.client.render.VertexFormats
import net.minecraft.client.util.BufferAllocator
import net.minecraft.util.Identifier
import net.minecraft.util.Util
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.MathHelper
import net.minecraft.util.math.Vec3d
import org.joml.Matrix4f
import org.joml.Vector3f
import org.joml.Vector4f
import java.util.*
import kotlin.math.max
import kotlin.math.min

class SelectionAreaRendering {

	val FORCEFIELD: Identifier = Identifier.ofVanilla("textures/misc/forcefield.png")
	private var forceRefreshBuffers = true
	private var lastUploadedBoundWest = 0.0
	private var lastUploadedBoundNorth = 0.0
	private var lastXMin = 0.0
	private var lastXMax = 0.0
	private var lastZMin = 0.0
	private var lastZMax = 0.0
	private val vertexBuffer: GpuBuffer = RenderSystem.getDevice()
		.createBuffer(
			{ "Selection Area vertex buffer" },
			40,
			24 * VertexFormats.POSITION_TEXTURE.vertexSize
		)
	private val indexBuffer: ShapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS)


	private fun refreshDirectionBuffer(minPos: BlockPos, maxPos: BlockPos, viewDistanceBlocks: Double, z: Double, x: Double, vMin: Float, vMax: Float) {
		BufferAllocator.method_72201(VertexFormats.POSITION_TEXTURE.vertexSize * 4 * 6).use { bufferAllocator ->
			val d = minPos.x.toDouble()
			val e = maxPos.x.toDouble() + 1.0
			val f = minPos.z.toDouble()
			val g = maxPos.z.toDouble() + 1.0
			val h = max(MathHelper.floor(z - viewDistanceBlocks).toDouble(), f)
			val i = min(MathHelper.ceil(z + viewDistanceBlocks).toDouble(), g)
			val j = (MathHelper.floor(h) and 1) * 0.5f
			val k = (i - h).toFloat() / 2.0f
			val l = max(MathHelper.floor(x - viewDistanceBlocks).toDouble(), d)
			val m = min(MathHelper.ceil(x + viewDistanceBlocks).toDouble(), e)
			val n = (MathHelper.floor(l) and 1) * 0.5f
			val o = (m - l).toFloat() / 2.0f

			val minY = minPos.y.toFloat()
			val maxY = maxPos.y.toFloat() + 1f

			val bufferBuilder = BufferBuilder(bufferAllocator, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE)
			bufferBuilder.vertex(0.0f, minY, (g - h).toFloat()).texture(n, vMin)
			bufferBuilder.vertex((m - l).toFloat(), minY, (g - h).toFloat()).texture(o + n, vMin)
			bufferBuilder.vertex((m - l).toFloat(), maxY, (g - h).toFloat()).texture(o + n, vMax)
			bufferBuilder.vertex(0.0f, maxY, (g - h).toFloat()).texture(n, vMax)

			bufferBuilder.vertex(0.0f, minY, 0.0f).texture(j, vMin)
			bufferBuilder.vertex(0.0f, minY, (i - h).toFloat()).texture(k + j, vMin)
			bufferBuilder.vertex(0.0f, maxY, (i - h).toFloat()).texture(k + j, vMax)
			bufferBuilder.vertex(0.0f, maxY, 0.0f).texture(j, vMax)

			bufferBuilder.vertex((m - l).toFloat(), minY, 0.0f).texture(n, vMin)
			bufferBuilder.vertex(0.0f, minY, 0.0f).texture(o + n, vMin)
			bufferBuilder.vertex(0.0f, maxY, 0.0f).texture(o + n, vMax)
			bufferBuilder.vertex((m - l).toFloat(), maxY, 0.0f).texture(n, vMax)

			bufferBuilder.vertex((e - l).toFloat(), minY, (i - h).toFloat()).texture(j, vMin)
			bufferBuilder.vertex((e - l).toFloat(), minY, 0.0f).texture(k + j, vMin)
			bufferBuilder.vertex((e - l).toFloat(), maxY, 0.0f).texture(k + j, vMax)
			bufferBuilder.vertex((e - l).toFloat(), maxY, (i - h).toFloat()).texture(j, vMax)


			bufferBuilder.vertex(0.0f, minY, (g - h).toFloat()).texture(n, vMin)
			bufferBuilder.vertex((m - l).toFloat(), minY, (g - h).toFloat()).texture(o + n, vMin)
			bufferBuilder.vertex((m - l).toFloat(), minY, 0.0f).texture(o + n, vMax)
			bufferBuilder.vertex(0.0f, minY, 0.0f).texture(n, vMax)

			bufferBuilder.vertex((m - l).toFloat(), maxY, (g - h).toFloat()).texture(o + n, vMin)
			bufferBuilder.vertex(0.0f, maxY, (g - h).toFloat()).texture(n, vMin)
			bufferBuilder.vertex(0.0f, maxY, 0.0f).texture(n, vMax)
			bufferBuilder.vertex((m - l).toFloat(), maxY, 0f).texture(o + n, vMax)

			bufferBuilder.end().use { builtBuffer ->
				RenderSystem.getDevice().createCommandEncoder()
					.writeToBuffer(this.vertexBuffer.slice(), builtBuffer.getBuffer())
			}
			this.lastXMin = d
			this.lastXMax = e
			this.lastZMin = f
			this.lastZMax = g
			this.lastUploadedBoundWest = l
			this.lastUploadedBoundNorth = h
			this.forceRefreshBuffers = false
		}
	}

	fun render(area: SelectionArea, cameraPos: Vec3d, viewDistanceBlocks: Double) {
		val (minPos, maxPos) = area.minAndMax() ?: return
		val d = minPos.x.toDouble()
		val e = maxPos.x.toDouble() + 1.0
		val f = minPos.z.toDouble()
		val g = maxPos.z.toDouble() + 1.0
		if (
			(!(cameraPos.x < e - viewDistanceBlocks) || !(cameraPos.x > d + viewDistanceBlocks) || !(cameraPos.z < g - viewDistanceBlocks) || !(cameraPos.z > f + viewDistanceBlocks)) &&
			!(cameraPos.x < d - viewDistanceBlocks) && !(cameraPos.x > e + viewDistanceBlocks) && !(cameraPos.z < f - viewDistanceBlocks) && !(cameraPos.z > g + viewDistanceBlocks)
		) {
			val i = cameraPos.x
			val j = cameraPos.z
			val p = (Util.getMeasuringTimeMs() % 3000L).toFloat() / 3000.0f
			if (this.shouldRefreshBuffers(area)) {
				this.refreshDirectionBuffer(minPos, maxPos, viewDistanceBlocks, j, i, minPos.y.toFloat(), maxPos.y.toFloat())
			}

			val textureManager = MinecraftClient.getInstance().textureManager
			val abstractTexture = textureManager.getTexture(FORCEFIELD)
			abstractTexture.setUseMipmaps(false)
			val renderPipeline = RenderPipelines.RENDERTYPE_WORLD_BORDER
			val framebuffer = MinecraftClient.getInstance().framebuffer
			val framebuffer2 = MinecraftClient.getInstance().worldRenderer.weatherFramebuffer
			val gpuTextureView: GpuTextureView?
			val gpuTextureView2: GpuTextureView?
			if (framebuffer2 != null) {
				gpuTextureView = framebuffer2.getColorAttachmentView()
				gpuTextureView2 = framebuffer2.getDepthAttachmentView()
			} else {
				gpuTextureView = framebuffer.getColorAttachmentView()
				gpuTextureView2 = framebuffer.getDepthAttachmentView()
			}

			val gpuBuffer = this.indexBuffer.getIndexBuffer(6)
			val gpuBufferSlice = RenderSystem.getDynamicUniforms()
				.write(
					RenderSystem.getModelViewMatrix(),
					Vector4f(.078f, .354f, .627f, 1f),
					Vector3f(
						(this.lastUploadedBoundWest - i).toFloat(),
						(-cameraPos.y).toFloat(),
						(this.lastUploadedBoundNorth - j).toFloat()
					),
					Matrix4f().translation(p, p, 0.0f),
					0.0f
				)

			RenderSystem.getDevice()
				.createCommandEncoder()
				.createRenderPass({ "World border" }, gpuTextureView, OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty())
				.use { renderPass ->
					renderPass.setPipeline(renderPipeline)
					RenderSystem.bindDefaultUniforms(renderPass)
					renderPass.setUniform("DynamicTransforms", gpuBufferSlice)
					renderPass.setIndexBuffer(gpuBuffer, this.indexBuffer.indexType)
					renderPass.bindSampler("Sampler0", abstractTexture.getGlTextureView())
					renderPass.setVertexBuffer(0, this.vertexBuffer)
					val arrayList: ArrayList<RenderObject<SelectionAreaRendering>> = ArrayList()
					for (s in 0..5) {
						arrayList.add(RenderObject(0, this.vertexBuffer, gpuBuffer, this.indexBuffer.indexType, 6 * s, 6))
					}

					renderPass.drawMultipleIndexed(arrayList, null, null, mutableListOf<String?>(), this)
				}
		}
	}

	private fun shouldRefreshBuffers(area: SelectionArea): Boolean {
		val (min, max) = area.minAndMax() ?: return false
		return this.forceRefreshBuffers || min.x.toDouble() != this.lastXMin || min.z.toDouble() != this.lastZMin || max.x.toDouble() != this.lastXMax || max.z.toDouble() != this.lastZMax
	}
}