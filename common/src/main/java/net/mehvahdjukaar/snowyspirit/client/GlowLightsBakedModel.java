package net.mehvahdjukaar.snowyspirit.client;

import net.mehvahdjukaar.moonlight.api.client.model.CustomBlockModel;
import net.mehvahdjukaar.moonlight.api.client.model.ExtraModelData;
import net.mehvahdjukaar.moonlight.api.client.model.QuadEmitter;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.snowyspirit.common.block.GlowLightsBlock;
import net.mehvahdjukaar.snowyspirit.common.block.GlowLightsBlockTile;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GlowLightsBakedModel implements CustomBlockModel {
    private final BlockStateModel overlay;

    public GlowLightsBakedModel(BlockStateModel overlay) {
        this.overlay = overlay;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos,
                          @Nullable BlockState state, RandomSource rand, ExtraModelData extraData) {

        if (state != null) {
            //always cutout
            try {
                BlockState mimic = extraData.get(GlowLightsBlockTile.MIMIC_KEY);
                if (mimic != null && !mimic.isAir()) {
                    emitter.emitBlock(mimic, level, pos, rand);
                   // BakedQuadBuilder builder = BakedQuadBuilder.create();
                 //   for(var q : qu){
                    //} //TODO: fabric emissive
                }
            } catch (Exception ignored) {
            }

            //need to be added later so they go ontop

            List<BlockStateModelPart> p = new ArrayList<>();
            ClientHelper.collectModelParts(this.overlay, level, pos, state, rand, p);
            for (var part : p) {
                for (Direction side : Direction.values()) {
                    if (GlowLightsBlock.hasSide(state, side)) {
                        emitter.cullFace(side);
                        emitter.emitAll(part.getQuads(side));
                    }
                }
                emitter.cullFace(null);
                emitter.emitAll(part.getQuads(null));
            }
        }
    }


    @Override
    public TextureAtlasSprite getParticle(ExtraModelData data) {
        BlockState mimic = data.get(GlowLightsBlockTile.MIMIC_KEY);
        if (mimic != null && !mimic.isAir()) {

            BlockStateModel model = RenderUtil.getBlockModel(mimic);
            try {
                return model.particleMaterial().sprite();
            } catch (Exception ignored) {
            }
        }
        return RenderUtil.getBlockModel(Blocks.OAK_LEAVES.defaultBlockState()).particleMaterial().sprite();
    }
}
