package net.mehvahdjukaar.snowyspirit.client;

import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

public class SledRenderState extends EntityRenderState {

    public float yRot;
    public float xRot;
    public float zRot;
    public double additionalY;
    public WoodType woodType = VanillaWoodTypes.OAK;
    @Nullable
    public DyeColor seatType;

}