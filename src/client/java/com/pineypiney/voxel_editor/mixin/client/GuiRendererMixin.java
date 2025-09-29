package com.pineypiney.voxel_editor.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pineypiney.voxel_editor.rendering.RenderSystemPlus;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(GuiRenderer.class)
public class GuiRendererMixin {

    @Unique
    GpuBufferSlice hsvBufferSlice = null;

    @Inject(method = "renderPreparedDraws", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getDynamicUniforms()Lnet/minecraft/client/gl/DynamicUniforms;", shift = At.Shift.AFTER))
    private void prepareHsvUniform(GpuBufferSlice fogBuffer, CallbackInfo ci){
        hsvBufferSlice = RenderSystemPlus.INSTANCE.getHSVUniforms().write(RenderSystemPlus.INSTANCE.getHSV(), RenderSystemPlus.INSTANCE.getMouse());
    }

    @Inject(method = "render(Ljava/util/function/Supplier;Lnet/minecraft/client/gl/Framebuffer;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;II)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", ordinal = 1, shift = At.Shift.AFTER))
    private void setHsvUniform(Supplier<String> nameSupplier, Framebuffer framebuffer, GpuBufferSlice fogBuffer, GpuBufferSlice dynamicTransformsBuffer, GpuBuffer buffer, VertexFormat.IndexType indexType, int from, int _to, CallbackInfo ci, @Local RenderPass pass){
        if(hsvBufferSlice != null) pass.setUniform("Selections", hsvBufferSlice);
    }
}
