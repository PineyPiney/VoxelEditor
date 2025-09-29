package com.pineypiney.voxel_editor.screens

import com.pineypiney.voxel_editor.ShadedQuadGuiElementRenderState
import com.pineypiney.voxel_editor.rendering.RenderSystemPlus
import net.minecraft.client.gui.DrawContext
import org.joml.Vector2d
import org.joml.Vector2f
import org.joml.Vector2i
import org.joml.plus
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos

enum class ColourPickerType(val key: String, val render: ColourPickerWidget.(DrawContext) -> Unit, val selectPart: (Double, Double) -> Int, val onMouseMove: (Int, Double, Double) -> Unit) {

	PROCREATE("procreate", { context ->
		context.state.addSimpleElement(ShadedQuadGuiElementRenderState(ColourPickerWidget.PROCREATE_PIPELINE, context, x, y, 100, 100))
		context.state.addSimpleElement(ShadedQuadGuiElementRenderState(ColourPickerWidget.HUE_BAR_PIPELINE, context, x + 120, y + 10, 100, 5, Vector2i(0, 0)))
		context.state.addSimpleElement(ShadedQuadGuiElementRenderState(ColourPickerWidget.HUE_BAR_PIPELINE, context, x + 120, y + 20, 100, 5, Vector2i(1, 0)))
		context.state.addSimpleElement(ShadedQuadGuiElementRenderState(ColourPickerWidget.HUE_BAR_PIPELINE, context, x + 120, y + 30, 100, 5, Vector2i(2, 0)))
		context.state.addSimpleElement(ShadedQuadGuiElementRenderState(ColourPickerWidget.HUE_BAR_PIPELINE, context, x + 120, y + 45, 100, 5, Vector2i(3, 0)))
		context.state.addSimpleElement(ShadedQuadGuiElementRenderState(ColourPickerWidget.HUE_BAR_PIPELINE, context, x + 120, y + 55, 100, 5, Vector2i(4, 0)))
		context.state.addSimpleElement(ShadedQuadGuiElementRenderState(ColourPickerWidget.HUE_BAR_PIPELINE, context, x + 120, y + 65, 100, 5, Vector2i(5, 0)))
	}, { x, y ->
		val rad = Vector2d(x - .5, y - .5).length()
		if(rad <= .29) 1
		else if(rad in .34.. .5) 0
		else -1
	}, { part, x, y ->
		val mouse = RenderSystemPlus.getMouse()
		val centredX = x.toFloat() - .5f
		val centredY = .5f - y.toFloat()
		val dist = Vector2f.length(centredX, centredY)
		if(part == 1) {
			val mult = if(dist > .29f) .29f / dist else 1f
			mouse.x = centredX * mult
			mouse.y = centredY * mult
		}
		when(part){
			0 -> {
				val angle = (atan2(0.5 - y, x - 0.5) + PI * 2.0) % (PI * 2.0)
				RenderSystemPlus.getHSV().x = (angle / (2*PI)).toFloat()
			}
			1 -> {
				val sv = getProcreateSV(mouse)
				RenderSystemPlus.getHSV().y = sv.x
				RenderSystemPlus.getHSV().z = sv.y
			}
		}
	});

	fun cycle() = entries[(ordinal + 1) % entries.size]

	companion object {
		fun getProcreateSV(mouse: Vector2f): Vector2f{
			val angle: Float = (atan2(mouse.y, mouse.x) + PI.toFloat()) % 1.5707964f
			val div: Float = (if (angle < 0.7853982f) cos(angle) else cos(1.5707964f - angle)) * 2 * .29f
			return Vector2f(0.5f) + (mouse.div(div, Vector2f()))
		}
	}
}