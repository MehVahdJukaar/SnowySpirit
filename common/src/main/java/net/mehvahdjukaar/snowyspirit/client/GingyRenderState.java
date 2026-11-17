package net.mehvahdjukaar.snowyspirit.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.DyeColor;

public class GingyRenderState extends HumanoidRenderState {

    public DyeColor color = DyeColor.WHITE;
    public int bodyIntegrity;
    public float cartwheelProgress;
    public boolean cartwheelRight;
    public int cartwheelSpinCount;
    public boolean forwardDeathAnim;
    public boolean orderedToSit;

}
