package com.pineypiney.voxel_editor

import com.mojang.blaze3d.pipeline.RenderPipeline
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.ScreenRect
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
import net.minecraft.client.render.VertexConsumer
import net.minecraft.client.texture.TextureSetup
import org.joml.Matrix3x2f
import org.joml.Vector2i

data class ShadedQuadGuiElementRenderState(
	val pipeline: RenderPipeline, val textureSetup: TextureSetup, val pose: Matrix3x2f,
	val x1: Int, val y1: Int, val x2: Int, val y2: Int,
	val u1: Float, val u2: Float, val v1: Float, val v2: Float,
	val overlay: Vector2i?, val scissorArea: ScreenRect?) : SimpleGuiElementRenderState {

	constructor(pipeline: RenderPipeline, context: DrawContext, x: Int, y: Int, w: Int, h: Int, overlay: Vector2i? = null):
			this(pipeline, TextureSetup.empty(), Matrix3x2f(context.matrices), x, y, x + w, y + h, 0f, 1f, 0f, 1f, overlay, context.scissorStack.peekLast())

	val bounds = createBounds(x1, y1, x2, y2, pose, scissorArea)

	override fun setupVertices(vertices: VertexConsumer, depth: Float) {
		if(overlay != null) {
			// Encodes the pixel measurements of the quad, along with other overlay data, in the vertices,
			// this is weird, but I can't set uniforms per draw call without creating individual RenderPasses
			val w = x2 - x1
			val h = y2 - y1
			val overlayX = w + ((overlay.x and 15) shl 12)
			val overlayY = h + ((overlay.y and 15) shl 12)
			vertices.vertex(this.pose, this.x1.toFloat(), this.y1.toFloat(), depth).texture(this.u1, this.v1).overlay(overlayX, overlayY)
			vertices.vertex(this.pose, this.x1.toFloat(), this.y2.toFloat(), depth).texture(this.u1, this.v2).overlay(overlayX, overlayY)
			vertices.vertex(this.pose, this.x2.toFloat(), this.y2.toFloat(), depth).texture(this.u2, this.v2).overlay(overlayX, overlayY)
			vertices.vertex(this.pose, this.x2.toFloat(), this.y1.toFloat(), depth).texture(this.u2, this.v1).overlay(overlayX, overlayY)
		}
		else {
			vertices.vertex(this.pose, this.x1.toFloat(), this.y1.toFloat(), depth).texture(this.u1, this.v1)
			vertices.vertex(this.pose, this.x1.toFloat(), this.y2.toFloat(), depth).texture(this.u1, this.v2)
			vertices.vertex(this.pose, this.x2.toFloat(), this.y2.toFloat(), depth).texture(this.u2, this.v2)
			vertices.vertex(this.pose, this.x2.toFloat(), this.y1.toFloat(), depth).texture(this.u2, this.v1)
		}
	}

	override fun pipeline(): RenderPipeline = pipeline
	override fun textureSetup(): TextureSetup = textureSetup
	override fun scissorArea(): ScreenRect? = scissorArea
	override fun bounds(): ScreenRect? = bounds


	private fun createBounds(x0: Int, y0: Int, x1: Int, y1: Int, pose: Matrix3x2f, scissorArea: ScreenRect?): ScreenRect? {
		val screenRect = ScreenRect(x0, y0, x1 - x0, y1 - y0).transformEachVertex(pose)
		return if (scissorArea != null) scissorArea.intersection(screenRect) else screenRect
	}
}