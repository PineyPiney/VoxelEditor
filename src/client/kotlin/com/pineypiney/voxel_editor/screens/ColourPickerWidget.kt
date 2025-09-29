package com.pineypiney.voxel_editor.screens

import com.mojang.blaze3d.pipeline.BlendFunction
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.blaze3d.vertex.VertexFormatElement
import com.pineypiney.voxel_editor.VoxelEditor.id
import net.minecraft.client.gl.RenderPipelines
import net.minecraft.client.gl.UniformType
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder
import net.minecraft.client.gui.widget.ClickableWidget
import net.minecraft.client.render.VertexFormats
import net.minecraft.text.Text
import org.joml.Vector3f
import org.joml.Vector3i

class ColourPickerWidget(x: Int, y: Int, width: Int, height: Int) : ClickableWidget(x, y, width, height, Text.literal("")) {

	var type = ColourPickerType.PROCREATE
	var selectedPart = -1

	override fun renderWidget(context: DrawContext, mouseX: Int, mouseY: Int, deltaTicks: Float) {
		type.render(this, context)
	}

	override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
		selectedPart = type.selectPart((mouseX - x) / width, (mouseY - y) / height)
		type.onMouseMove(selectedPart, (mouseX - x) / width, (mouseY - y) / height)
		return super.mouseClicked(mouseX, mouseY, button)
	}

	override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
		selectedPart = -1
		return super.mouseReleased(mouseX, mouseY, button)
	}

	override fun mouseMoved(mouseX: Double, mouseY: Double) {
		type.onMouseMove(selectedPart, (mouseX - x) / width, (mouseY - y) / height)
	}

	override fun appendClickableNarrations(builder: NarrationMessageBuilder?) {

	}

	companion object {

		fun hsvToRgb(hsv: Vector3f): Vector3i{
			val h = (hsv.x * 6).toInt()
			val f: Float = hsv.x * 6f - h
			val p: Int = ((hsv.z * (1 - hsv.y)) * 255f).toInt()
			val q: Int = ((hsv.z * (1 - f * hsv.y)) * 255f).toInt()
			val t: Int = ((hsv.z * (1 - (1 - f) * hsv.y)) * 255f).toInt()

			val value = (hsv.z * 255).toInt()
			return when (h) {
				0 -> Vector3i(value, t, p)
				1 -> Vector3i(q, value, p)
				2 -> Vector3i(p, value, t)
				3 -> Vector3i(p, q, value)
				4 -> Vector3i(t, p, value)
				5 -> Vector3i(value, p, q)
				else -> throw IllegalArgumentException("Could not convert HSV value $hsv to RGB")
			}
		}
		val POSITION_TEXTURE_OVERLAY: VertexFormat = VertexFormat.builder()
			.add("Position", VertexFormatElement.POSITION)
			.add("UV0", VertexFormatElement.UV0)
			.add("UV1", VertexFormatElement.UV1)
			.build()

		val COLOUR_PICKER_SNIPPET: RenderPipeline.Snippet = RenderPipeline.builder(RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET)
			.withUniform("Selections", UniformType.UNIFORM_BUFFER)
			.withVertexShader("core/position_tex")
			.withBlend(BlendFunction.TRANSLUCENT)
			.withVertexFormat(VertexFormats.POSITION_TEXTURE, VertexFormat.DrawMode.QUADS)
			.buildSnippet()

		val PROCREATE_PIPELINE: RenderPipeline = RenderPipeline.builder(COLOUR_PICKER_SNIPPET)
			.withFragmentShader(id("colour_picker_procreate"))
			.withLocation(id("pipeline/colour_picker_procreate"))
			.build()

		val HUE_BAR_PIPELINE: RenderPipeline = RenderPipeline.builder(COLOUR_PICKER_SNIPPET)
			.withVertexShader(id("hue_bar"))
			.withFragmentShader(id("hue_bar"))
			.withVertexFormat(POSITION_TEXTURE_OVERLAY, VertexFormat.DrawMode.QUADS)
			.withLocation(id("pipeline/hue_bar"))
			.build()
	}
}