package net.mehvahdjukaar.snowyspirit.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.snowyspirit.common.entity.ContainerHolderEntity;
import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.AbstractMinecartRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;

public class ContainerHolderEntityRenderer<T extends ContainerHolderEntity> extends EntityRenderer<T, ContainerHolderRenderState> {

    private final BlockModelResolver blockModelResolver;

    public ContainerHolderEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.4F;
        this.blockModelResolver = context.getBlockModelResolver();
    }

    @Override
    public ContainerHolderRenderState createRenderState() {
        return new ContainerHolderRenderState();
    }

    @Override
    public boolean shouldRender(T entity, Frustum culler, double camX, double camY, double camZ) {
        Entity vehicle = entity.getVehicle();
        if (vehicle == null || (vehicle.isLocalInstanceAuthoritative()
                && Minecraft.getInstance().options.getCameraType().isFirstPerson())) return false;
        return super.shouldRender(entity, culler, camX, camY, camZ);
    }

    @Override
    public void extractRenderState(T entity, ContainerHolderRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        Entity vehicle = entity.getVehicle();
        if (vehicle == null) return;

        //hack cause I can't get the rotation to align. god darn. I spent so much time trying to get it to work so this wil have to do
        state.xRot = vehicle.getViewXRot(partialTicks);
        state.yRot = vehicle.getViewYRot(partialTicks);

        float hurtTime = (float) entity.getHurtTime() - partialTicks;
        float damage = entity.getDamage() - partialTicks;
        int dir = 1;

        if (vehicle instanceof SledEntity se) {
            var sledHurt = se.getHurtTime() - partialTicks;
            if (sledHurt > hurtTime) {
                hurtTime = sledHurt;
                damage = se.getDamage() - partialTicks;
                dir = se.getHurtDir();
            }
        }

        state.zRot = 0;
        if (hurtTime > 0.0F) {
            if (damage < 0.0F) {
                damage = 0.0F;
            }
            state.zRot = Mth.sin(hurtTime) * hurtTime * damage / 10.0F * dir;
        }

        this.blockModelResolver.update(state.displayBlockModel, entity.getDisplayState(), AbstractMinecartRenderer.BLOCK_DISPLAY_CONTEXT);
    }

    @Override
    public void submit(ContainerHolderRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yRot));
        poseStack.mulPose(Axis.XN.rotationDegrees(state.xRot));
        if (state.zRot != 0) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(state.zRot));
        }

        if (!state.displayBlockModel.isEmpty()) {
            poseStack.pushPose();
            float scale = 0.75F;

            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5D, 0, -0.5D);
            state.displayBlockModel.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }

}
