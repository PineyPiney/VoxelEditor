package com.pineypiney.voxel_editor.mixin.client;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.pineypiney.voxel_editor.SelectionArea;
import com.pineypiney.voxel_editor.SelectionAreaRendering;
import com.pineypiney.voxel_editor.interfaces.client.IClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Unique
    private final SelectionAreaRendering selectionAreaRendering = new SelectionAreaRendering();

    @Shadow
    @Final
    private MinecraftClient client;

    // Name of the synthetic function generated from the lambda
    @Inject(method = "method_62216", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldBorderRendering;render(Lnet/minecraft/world/border/WorldBorder;Lnet/minecraft/util/math/Vec3d;DD)V"))
    private void renderSelectionArea(GpuBufferSlice fog, float tickProgress, Vec3d cameraPos, int viewDistance, float farPlaneDistance, CallbackInfo ci){
        SelectionArea area = ((IClient)(client)).voxelEditor$getSelectionArea();
        selectionAreaRendering.render(area, cameraPos, viewDistance);
    }
}
