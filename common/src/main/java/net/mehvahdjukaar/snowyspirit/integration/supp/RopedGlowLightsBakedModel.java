package net.mehvahdjukaar.snowyspirit.integration.supp;

import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class RopedGlowLightsBakedModel implements CustomBlockModel {
    private final BlockStateModel overlay;


    public RopedGlowLightsBakedModel(BlockStateModel overlay) {
        this.overlay = overlay;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos,
                          @Nullable BlockState state, RandomSource rand, ExtraModelData extraData) {
        emitter.ambientOcclusion(false);
        if (state != null) {
            try {
                BlockState rope = SuppCompat.glowLightsToRope(state);
                emitter.emitBlock(rope, level, pos, rand);
            } catch (Exception ignored) {
            }
        }
        emitter.emitAll(this.overlay, level, pos, state, rand);
    }

    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        return this.overlay.particleMaterial().sprite();
    }
}
