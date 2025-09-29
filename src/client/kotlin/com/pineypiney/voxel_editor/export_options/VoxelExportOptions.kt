package com.pineypiney.voxel_editor.export_options

import com.mojang.serialization.Codec
import net.minecraft.client.option.SimpleOption
import net.minecraft.screen.ScreenTexts
import net.minecraft.text.Text

class VoxelExportOptions {

	val exportType = SimpleOption(
		"options.pve.exportType",
		SimpleOption.emptyTooltip(),
		{ _: Text, it: ExportFileType -> Text.translatable(it.key) },
		SimpleOption.AlternateValuesSupportingCyclingCallbacks(ExportFileType.entries, emptyList<ExportFileType>(), { false },  { option, method -> option.value = method}, Codec.INT.xmap(ExportFileType::byOrdinal, ExportFileType::ordinal)),
		ExportFileType.OBJ,
	) { }

	val colourStorage = SimpleOption(
		"options.pve.colourStorage",
		SimpleOption.emptyTooltip(),
		{ _: Text, it: ColourStorage -> Text.translatable(it.key) },
		SimpleOption.AlternateValuesSupportingCyclingCallbacks(ColourStorage.entries, emptyList<ColourStorage>(), { false },  { option, method -> option.value = method}, Codec.INT.xmap(ColourStorage::byOrdinal, ColourStorage::ordinal)),
		ColourStorage.VERTEX_COLOURS,
	) { }

	val includeNormals = yesNoOption("includeNormals", false)

	val includeTangents = yesNoOption("includeTangents", false)

	companion object {
		fun yesNoOption(key: String, default: Boolean): SimpleOption<Boolean>{
			return SimpleOption(
				"options.pve.$key",
				SimpleOption.emptyTooltip(),
				{ _, it -> if(it) ScreenTexts.YES else ScreenTexts.NO },
				SimpleOption.BOOLEAN,
				default
			) { }
		}
	}
}