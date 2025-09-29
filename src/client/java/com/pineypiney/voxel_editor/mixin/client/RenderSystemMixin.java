package com.pineypiney.voxel_editor.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.pineypiney.voxel_editor.rendering.RenderSystemPlus;
import net.minecraft.client.util.tracy.TracyFrameCapturer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public class RenderSystemMixin {

    @Inject(method = "flipFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gl/DynamicUniforms;clear()V", shift = At.Shift.AFTER))
    private static void flipFrame(long window, TracyFrameCapturer capturer, CallbackInfo ci){
        RenderSystemPlus.INSTANCE.getHSVUniforms().clear();
    }
}
