package com.github.kdgaming0.scaleme.mixin;

//? if >=26.1 {
import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewViewport;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.Projection;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projection.class)
public abstract class ProjectionMixin {
    @Shadow
    private boolean isMatrixDirty;

    @Unique
    private int scaleme$viewportGeneration;

    @CompatHook(MenuPreview.VIEW_HOOK)
    @Inject(require = 0, method = "setupPerspective(FFFFF)V", at = @At("HEAD"))
    private void scaleme$rebuildOnViewportChange(float zNear, float zFar, float fov, float width, float height, CallbackInfo ci) {
        int generation = PreviewViewport.generation();
        if (scaleme$viewportGeneration == generation) return;
        scaleme$viewportGeneration = generation;
        isMatrixDirty = true;
    }

    @CompatHook(MenuPreview.VIEW_HOOK)
    @WrapOperation(require = 0,
            method = "getMatrix(Lorg/joml/Matrix4f;)Lorg/joml/Matrix4f;",
            at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;setPerspective(FFFFZ)Lorg/joml/Matrix4f;")
    )
    private Matrix4f scaleme$fitToViewport(Matrix4f matrix, float fovy, float aspect, float zNear, float zFar,
                                           boolean zZeroToOne, Operation<Matrix4f> original) {
        if (!PreviewViewport.active()) return original.call(matrix, fovy, aspect, zNear, zFar, zZeroToOne);

        if (PreviewViewport.isHandProjection(this)) {
            return PreviewViewport.fitHands(original.call(matrix, fovy, aspect, zNear, zFar, zZeroToOne));
        }
        return PreviewViewport.fitView(original.call(matrix, fovy, aspect * PreviewViewport.widthFraction(), zNear, zFar, zZeroToOne));
    }
}
//?}
