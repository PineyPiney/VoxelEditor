package com.pineypiney.voxel_editor.screens

import com.pineypiney.voxel_editor.VoxelEditor
import com.pineypiney.voxel_editor.export_options.VoxelExportOptions
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.screen.Screen
import net.minecraft.client.gui.screen.option.GameOptionsScreen
import net.minecraft.client.gui.widget.ButtonWidget
import net.minecraft.client.gui.widget.OptionListWidget
import net.minecraft.client.gui.widget.TextFieldWidget
import net.minecraft.client.option.GameOptions
import net.minecraft.screen.ScreenTexts
import net.minecraft.text.Text
import java.io.File

class ExportOptionsScreen(parent: Screen, options: GameOptions) : GameOptionsScreen(parent, options, Text.translatable("options.pve.title")) {

	constructor(parent: Screen): this(parent, MinecraftClient.getInstance().options)

	lateinit var textField: TextFieldWidget

	val exportOptions: VoxelExportOptions by lazy {
		client?.`voxelEditor$getExportOptions`()!!
	}

	override fun addOptions() {
		body?.addAll(exportOptions.exportType, exportOptions.colourStorage, exportOptions.includeNormals, exportOptions.includeTangents)
	}

	override fun init() {
		textField = addDrawableChild(TextFieldWidget(textRenderer, 200, 20, Text.translatable("options.pve.saveLocation")))
		super.init()
	}

	override fun initFooter() {
		val list = layout.addFooter(OptionListWidget(client, width, this))
		list.addWidgetEntry(
			ButtonWidget.builder(ScreenTexts.DONE){ _ -> close() }.build(),
			ButtonWidget.builder(Text.translatable("options.pve.export")){
				val file = File("voxel-exports/${textField.text}.${exportOptions.exportType.value.extension}")
				if(!file.exists()) {
					file.parentFile.mkdirs()
					file.createNewFile()
				}
				export(file)
			}.build(),
		)
	}

	fun export(file: File){
		val world = client?.world ?: return
		val area = client!!.`voxelEditor$getSelectionArea`() ?: return
		try {
			exportOptions.exportType.value.export(file, world, area, exportOptions)
		}
		catch (e: NullPointerException){
			VoxelEditor.logger.warn("Failed to export model: ${e.message}")
		}
	}
}