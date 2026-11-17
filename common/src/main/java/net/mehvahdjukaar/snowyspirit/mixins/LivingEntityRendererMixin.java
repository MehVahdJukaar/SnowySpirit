package net.mehvahdjukaar.snowyspirit.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    //animations for sled pullers
    @WrapOperation(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;isPassenger()Z"))
    private boolean isPassenger(LivingEntity instance, Operation<Boolean> original) {
        if (instance.getVehicle() instanceof SledEntity sledEntity && sledEntity.isMyPuller(instance)) {
            return false;
        }
        return original.call(instance);
    }

}
