package com.pineypiney.voxel_editor.mixin.client;

import com.pineypiney.voxel_editor.SelectionArea;
import com.pineypiney.voxel_editor.VoxelEditor;
import com.pineypiney.voxel_editor.export_options.VoxelExportOptions;
import com.pineypiney.voxel_editor.interfaces.client.IClient;
import com.pineypiney.voxel_editor.rendering.RenderSystemPlus;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin implements IClient {

	@Unique
    VoxelExportOptions exportOptions = new VoxelExportOptions();

	@Unique SelectionArea selectionArea = new SelectionArea();

	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;initRenderer(JIZLjava/util/function/BiFunction;Z)V", shift = At.Shift.AFTER))
	private void initRenderSystemPlus(RunArgs args, CallbackInfo ci){
		RenderSystemPlus.INSTANCE.initRenderer();
	}

	@Inject(at = @At("HEAD"), method = "run")
	private void init(CallbackInfo info) {
		VoxelEditor.INSTANCE.getLogger().info("Mixed in to Minecraft Client");
	}

	@Override
	public VoxelExportOptions voxelEditor$getExportOptions() {
		return exportOptions;
	}

	@Override
	public SelectionArea voxelEditor$getSelectionArea() {
		return selectionArea;
	}
}