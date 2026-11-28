package com.dika.framesentry.mixin;

import com.dika.framesentry.BlockEntityRenderDistancePolicy;
import com.dika.framesentry.FrameSentryClient;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Shadow public Camera camera;
    @Shadow public HitResult crosshairTarget;

    @Inject(method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"), cancellable = true)
    private void framesentry$cullDistantBlockEntity(BlockEntity blockEntity, float tickDelta,
                                                    MatrixStack matrices,
                                                    VertexConsumerProvider vertexConsumers,
                                                    CallbackInfo callbackInfo) {
        int maximumDistance = FrameSentryClient.blockEntityRenderCullDistance();
        if (maximumDistance <= 0 || camera == null) return;
        if (crosshairTarget instanceof BlockHitResult hit
                && hit.getBlockPos().equals(blockEntity.getPos())) {
            return;
        }

        Vec3d cameraPosition = camera.getPos();
        BlockPos blockPosition = blockEntity.getPos();
        double dx = blockPosition.getX() + 0.5 - cameraPosition.x;
        double dy = blockPosition.getY() + 0.5 - cameraPosition.y;
        double dz = blockPosition.getZ() + 0.5 - cameraPosition.z;
        if (BlockEntityRenderDistancePolicy.shouldCull(dx * dx + dy * dy + dz * dz, maximumDistance)) {
            callbackInfo.cancel();
        }
    }
}
