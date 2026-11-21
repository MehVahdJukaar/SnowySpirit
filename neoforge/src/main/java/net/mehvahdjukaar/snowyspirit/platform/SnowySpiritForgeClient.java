package net.mehvahdjukaar.snowyspirit.platform;

import net.mehvahdjukaar.snowyspirit.SnowySpirit;
import net.mehvahdjukaar.snowyspirit.client.CookieShapeProperty;
import net.mehvahdjukaar.snowyspirit.client.WreathRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;

@EventBusSubscriber(modid = SnowySpirit.MOD_ID, value = Dist.CLIENT)
public class SnowySpiritForgeClient {


    @SubscribeEvent
    public static void registerItemProperties(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(CookieShapeProperty.ID, CookieShapeProperty.MAP_CODEC);
    }

    @SubscribeEvent
    public static void addWreathsGeometry(AddSectionGeometryEvent event) {
        Level level = event.getLevel();
        BlockPos origin = new BlockPos(event.getSectionOrigin());
        ChunkAccess chunk = level.getChunk(origin);
        if (WreathRenderer.hasWreathsInChunk(chunk, origin)) {
            event.addRenderer(context -> {
                WreathRenderer.renderWreathsInChunk(chunk,origin, context.getRegion(), context.getBlockRenderer(),
                        context::getOrCreateChunkBuffer);
            });
        }
    }


}