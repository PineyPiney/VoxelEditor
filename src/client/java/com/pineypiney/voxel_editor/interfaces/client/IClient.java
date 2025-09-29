package com.pineypiney.voxel_editor.interfaces.client;

import com.pineypiney.voxel_editor.SelectionArea;
import com.pineypiney.voxel_editor.export_options.VoxelExportOptions;

public interface IClient {

    VoxelExportOptions voxelEditor$getExportOptions();
    SelectionArea voxelEditor$getSelectionArea();
}
