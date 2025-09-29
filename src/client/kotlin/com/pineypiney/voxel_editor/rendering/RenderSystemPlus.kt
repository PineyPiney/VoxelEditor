package com.pineypiney.voxel_editor.rendering

import com.pineypiney.voxel_editor.screens.HSVUniforms
import org.joml.Vector2f
import org.joml.Vector3f

object RenderSystemPlus {

	private var HSVUniforms: HSVUniforms? = null
	private val hsv: Vector3f = Vector3f()
	private val mouse: Vector2f = Vector2f()

	fun initRenderer() {
		HSVUniforms = HSVUniforms()
	}

	fun getHSVUniforms(): HSVUniforms {
		checkNotNull(HSVUniforms != null) { "Can't getSelectionUniforms() before device was initialized" }
		return HSVUniforms!!
	}

	fun getHSV(): Vector3f {
		return hsv
	}

	fun getMouse(): Vector2f {
		return mouse
	}
}