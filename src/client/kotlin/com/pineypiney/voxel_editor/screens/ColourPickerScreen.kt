package com.pineypiney.voxel_editor.screens

import com.pineypiney.voxel_editor.networking.VoxelColourC2SPayload
import com.pineypiney.voxel_editor.rendering.RenderSystemPlus
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.widget.ButtonWidget
import net.minecraft.text.Text
import kotlin.jvm.optionals.getOrNull

class ColourPickerScreen : Screen(Text.translatable("colourPickerScreen.title")) {

	override fun init() {
		val x = this.width / 2
		val y = this.height / 2

		addDrawableChild(ColourPickerWidget(x - 50, y - 50, 100, 100))
		addDrawableChild(ButtonWidget.builder(Text.translatable("picker.pve.done")) { _ ->
			val rgb = ColourPickerWidget.hsvToRgb(RenderSystemPlus.getHSV())
			val payload = VoxelColourC2SPayload((rgb.x shl 16) or (rgb.y shl 8) or rgb.z)
			ClientPlayNetworking.send(payload)
		}.dimensions(x - 40, y + 60, 80, 20).build())
	}

	override fun mouseMoved(mouseX: Double, mouseY: Double) {
		val element = hoveredElement(mouseX, mouseY).getOrNull() ?: return
		element.mouseMoved(mouseX, mouseY)
	}
}