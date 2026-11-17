package net.mehvahdjukaar.snowyspirit.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.snowyspirit.SnowySpirit;
import net.mehvahdjukaar.snowyspirit.common.entity.GingyEntity;
import net.mehvahdjukaar.snowyspirit.reg.ClientRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GingyEntityRenderer extends HumanoidMobRenderer<GingyEntity, GingyRenderState, GingyModel> {

    private static final Map<DyeColor, Identifier> GINGY_TEXTURES =
            Arrays.stream(DyeColor.values()).collect(Collectors.toMap(Function.identity(), d ->
                    SnowySpirit.res("textures/entity/gingerbread_golem/" + d.getName() + ".png")));

    private final float scale;

    public GingyEntityRenderer(EntityRendererProvider.Context context, float scale) {
        super(context, new GingyModel(context.bakeLayer(ClientRegistry.GINGY_MODEL), scale), 0.25f * scale);
        this.scale = scale;
    }

    @Override
    public GingyRenderState createRenderState() {
        return new GingyRenderState();
    }

    @Override
    public void extractRenderState(GingyEntity entity, GingyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.color = entity.getColor();
        state.bodyIntegrity = entity.getBodyIntegrity().ordinal();
        state.cartwheelProgress = entity.getCartwheelProgress(partialTicks);
        state.cartwheelRight = entity.isCartwheelRight();
        state.cartwheelSpinCount = entity.getCartwheelSpinCount();
        state.forwardDeathAnim = entity.isForwardDeathAnim();
        state.orderedToSit = entity.isOrderedToSit();
    }

    @Override
    protected void scale(GingyRenderState state, PoseStack poseStack) {
        poseStack.scale(this.scale, this.scale, this.scale);
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(GingyRenderState state) {
        return GINGY_TEXTURES.get(state.color);
    }

    @Override
    protected void setupRotations(GingyRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
        super.setupRotations(state, poseStack, bodyRot, this.scale);

        // dealth anim
        if (state.deathTime > 0) {
            float f = (state.deathTime - 1.0F) / 20.0F * 1.6F;
            f = Mth.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }
            int deg = state.forwardDeathAnim ? -90 : 90;
            poseStack.mulPose(Axis.XP.rotationDegrees(f * deg));
        }

        float cartwheel = state.cartwheelProgress;
        if (cartwheel > 0) {
            float spin = (1 - Mth.cos(Mth.PI * cartwheel)) / 2;
            float angle = (state.cartwheelRight ? -Mth.TWO_PI : Mth.TWO_PI) * state.cartwheelSpinCount * spin;
            float center = 9 / 16f;
            // splayed legs sit it a bit lower
            float pivot = Mth.lerp(GingyModel.cartwheelPoseWeight(cartwheel), center, GingyEntity.CARTWHEEL_RADIUS);
            poseStack.translate(0, pivot * this.scale, 0);
            poseStack.mulPose(Axis.ZP.rotation(angle));
            poseStack.translate(0, -center * this.scale, 0);
        }

        float period = GingyEntity.walkCyclePeriod(entityScale);
        float limbSwingAmount = 0.0F;
        float walkAnim = 0.0F;
        boolean orderedToSit = state.orderedToSit;
        if (orderedToSit) {
            poseStack.translate(0, -0.25, 0);
        }
        if (!orderedToSit) {
            limbSwingAmount = state.walkAnimationSpeed;
            walkAnim = state.walkAnimationPos;
            if (state.isBaby) {
                walkAnim *= 3.0F;
            }

            // cap limb swing
            // this looks wonky at higher values and can grow a lot, so we just use for smooth in and out of anim
            float maxLimbSwing = 1;
            if (limbSwingAmount > maxLimbSwing) {
                limbSwingAmount = maxLimbSwing;
            }
        }

        if (limbSwingAmount > 0.001) {
            float angle = walkAnim * (Mth.TWO_PI / period);
            float notCartwheeling = 1 - GingyModel.cartwheelPoseWeight(cartwheel);

            float hop = GingyModel.hopWeight(limbSwingAmount, this.scale);
            float hopAngle = state.ageInTicks * (Mth.PI / GingyModel.HOP_TICKS);
            float hopHeight = 2.5f / 16 * this.scale * hop * notCartwheeling;
            poseStack.translate(0, Mth.abs(Mth.sin(hopAngle)) * hopHeight, 0);

            float swayPower = 20 / this.scale * notCartwheeling * (1 - 0.5f * hop);
            float s = Mth.lerp(hop, Mth.cos(angle), Mth.cos(hopAngle));
            poseStack.mulPose(Axis.ZP.rotationDegrees(s * swayPower * limbSwingAmount));
        }
    }
}
