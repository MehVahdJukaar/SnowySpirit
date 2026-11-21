package net.mehvahdjukaar.snowyspirit.mixins;

import net.mehvahdjukaar.snowyspirit.common.wreath.WreathHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.class)
public class DoorBlockMixin {

    @Inject(method = "affectNeighborsAfterRemoval", at = @At("RETURN"))
    private void snowySpirit$removeWreaths(BlockState oldState,
                                ServerLevel level,
                                BlockPos pos,
                                boolean movedByPiston,
                                CallbackInfo ci) {
        if (WreathHandler.canHoldWreath(oldState) &&
                !WreathHandler.canHoldWreath(level.getBlockState(pos))) {
            WreathHandler.removeWreathAt(pos, level);
        }
    }
}
