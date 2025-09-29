package com.pineypiney.voxel_editor

import com.pineypiney.voxel_editor.screens.ColourPickerScreen
import com.pineypiney.voxel_editor.screens.ExportOptionsScreen
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.minecraft.client.gui.screen.GameMenuScreen
import net.minecraft.client.option.KeyBinding
import net.minecraft.util.hit.BlockHitResult
import net.minecraft.util.hit.HitResult
import org.lwjgl.glfw.GLFW

object ModKeybinds {

	val AREA_SELECTION = KeyBindingHelper.registerKeyBinding(KeyBinding("key.pve.area_selection", GLFW.GLFW_KEY_M, "key.category.pve"))
	val CLEAR_SELECTION = KeyBindingHelper.registerKeyBinding(KeyBinding("key.pve.clear_selection", GLFW.GLFW_KEY_N, "key.category.pve"))
	val OPEN_COLOUR_PICKER = KeyBindingHelper.registerKeyBinding(KeyBinding("key.pve.open_colour_picker", GLFW.GLFW_KEY_B, "key.category.pve"))
	val EXPORT_MODEL = KeyBindingHelper.registerKeyBinding(KeyBinding("key.pve.export_model", GLFW.GLFW_KEY_V, "key.category.pve"))

	fun registerKeybinds(){
		ClientTickEvents.END_CLIENT_TICK.register { client ->
			while(AREA_SELECTION.wasPressed()) {
				val hit = client.player?.raycast(5.0, 0f, false) ?: continue
				if(hit is BlockHitResult && hit.type == HitResult.Type.BLOCK){
					client.`voxelEditor$getSelectionArea`()?.selectPos(hit.blockPos)
				}
			}
			while(CLEAR_SELECTION.wasPressed()) {
				client.`voxelEditor$getSelectionArea`()?.clearSelection()
			}
			while(OPEN_COLOUR_PICKER.wasPressed()){
				client.setScreen(ColourPickerScreen())
			}
			while(EXPORT_MODEL.wasPressed()){
				client.setScreen(ExportOptionsScreen(GameMenuScreen(true)))
			}
		}
	}
}