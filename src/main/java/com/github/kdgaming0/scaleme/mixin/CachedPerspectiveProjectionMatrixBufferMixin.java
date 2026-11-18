package com.github.kdgaming0.scaleme.mixin;

//? if >=1.21.10 <26.1 {
/*import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewViewport;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.CachedPerspectiveProjectionMatrixBuffer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// The hands' projection before 26.1. It is cached by window size and FOV, so a viewport change forces a rebuild.
@Mixin(CachedPerspectiveProjectionMatrixBuffer.class)
public abstract class CachedPerspectiveProjectionMatrixBufferMixin {
    @Shadow
    private int width;

    @Unique
    private int scaleme$viewportGeneration;

    @CompatHook(MenuPreview.VIEW_HOOK)
    @Inject(require = 0, method = "getBuffer", at = @At("HEAD"))
    private void scaleme$rebuildOnViewportChange(int width, int height, float fov, CallbackInfoReturnable<GpuBufferSlice> cir) {
        int generation = PreviewViewport.generation();
        if (scaleme$viewportGeneration == generation) return;
        scaleme$viewportGeneration = generation;
        this.width = -1;
    }

    @CompatHook(MenuPreview.VIEW_HOOK)
    @WrapOperation(require = 0,
            method = "createProjectionMatrix",
            at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;perspective(FFFF)Lorg/joml/Matrix4f;")
    )
    private Matrix4f scaleme$fitHandsToPreview(Matrix4f matrix, float fovy, float aspect, float zNear, float zFar, Operation<Matrix4f> original) {
        Matrix4f perspective = original.call(matrix, fovy, aspect, zNear, zFar);
        return PreviewViewport.active() && PreviewViewport.isHandProjection(this) ? PreviewViewport.fitHands(perspective) : perspective;
    }
}
*///?}
