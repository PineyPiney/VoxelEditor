package com.pineypiney.voxel_editor

import com.pineypiney.voxel_editor.screens.ExportOptionsScreen
import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi

class ModMenuApiImpl : ModMenuApi {

	override fun getModConfigScreenFactory(): ConfigScreenFactory<ExportOptionsScreen> {
		return ConfigScreenFactory<ExportOptionsScreen>(::ExportOptionsScreen)
	}
}