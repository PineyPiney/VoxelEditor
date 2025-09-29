package com.pineypiney.voxel_editor.export_options

enum class ColourStorage(val key: String) {

	VERTEX_COLOURS("options.pve.colourStorage.vertexColours"),
	TEXTURE("options.pve.colourStorage.texture");

	companion object {
		fun byOrdinal(ordinal: Int) = entries[ordinal]
	}
}