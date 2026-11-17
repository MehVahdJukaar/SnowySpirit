package net.mehvahdjukaar.snowyspirit.client;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class ContainerHolderRenderState extends EntityRenderState {

    public float yRot;
    public float xRot;
    public float zRot;
    public final BlockModelRenderState displayBlockModel = new BlockModelRenderState();

}
