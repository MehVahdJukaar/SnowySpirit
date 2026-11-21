package net.mehvahdjukaar.snowyspirit.client;

import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.snowyspirit.SnowySpirit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class CookieShapeProperty implements RangeSelectItemModelProperty {

    public static final Identifier ID = SnowySpirit.res("cookie_shape");
    public static final CookieShapeProperty INSTANCE = new CookieShapeProperty();
    public static final MapCodec<CookieShapeProperty> MAP_CODEC = MapCodec.unit(INSTANCE);


    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        return System.identityHashCode(stack) % 4;
    }

    @Override
    public MapCodec<CookieShapeProperty> type() {
        return MAP_CODEC;
    }
}
