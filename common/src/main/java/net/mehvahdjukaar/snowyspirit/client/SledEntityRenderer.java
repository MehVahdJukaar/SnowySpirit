package net.mehvahdjukaar.snowyspirit.client;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.snowyspirit.SnowySpirit;
import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import net.mehvahdjukaar.snowyspirit.reg.ClientRegistry;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Stream;

public class SledEntityRenderer extends EntityRenderer<SledEntity, SledRenderState> {

    private final Map<WoodType, Identifier> textures;
    private final Map<DyeColor, Identifier> quiltTextures;
    private final SledModel model;
    private final SledModel modelBamboo;
    private final QuiltModel quiltModel;

    public SledEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.8F;
        this.model = new SledModel(context.bakeLayer(ClientRegistry.SLED_MODEL));
        this.modelBamboo = new SledModel(context.bakeLayer(ClientRegistry.SLED_MODEL_BAMBOO));
        this.quiltModel = new QuiltModel(context.bakeLayer(ClientRegistry.QUILT_MODEL));
        this.textures = WoodTypeRegistry.INSTANCE.getValues().stream().collect(ImmutableMap.toImmutableMap((e) -> e,
                (t) -> SnowySpirit.res("textures/entity/sled/" + t.getTexturePath() + ".png")));
        this.quiltTextures = Stream.of(DyeColor.values()).collect(ImmutableMap.toImmutableMap((e) -> e,
                (t) -> SnowySpirit.res("textures/entity/sled/quilt/" + t.getName() + ".png")));
    }

    @Override
    public SledRenderState createRenderState() {
        return new SledRenderState();
    }

    @Override
    public void extractRenderState(SledEntity sled, SledRenderState state, float partialTicks) {
        super.extractRenderState(sled, state, partialTicks);
        state.yRot = sled.getViewYRot(partialTicks);
        //same stuff that happens to yRot when its created
        state.xRot = sled.getViewXRot(partialTicks);
        state.additionalY = Mth.lerp(partialTicks, sled.prevAdditionalY, sled.cachedAdditionalY);

        float hurtTme = (float) sled.getHurtTime() - partialTicks;
        float damage = sled.getDamage() - partialTicks;
        if (damage < 0.0F) {
            damage = 0.0F;
        }
        state.zRot = 0;
        if (hurtTme > 0.0F) {
            state.zRot = Mth.sin(hurtTme) * hurtTme * damage / 10.0F * (float) sled.getHurtDir();
        }

        state.woodType = sled.getWoodType();
        state.seatType = sled.getSeatType();

        this.extractLeash(sled, state, partialTicks,
                (float) Math.toRadians(90 + state.yRot),
                (float) Math.toRadians(state.xRot),
                (float) Math.toRadians(state.zRot));
    }

    @Override
    public void submit(SledRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();

        poseStack.translate(0.0D, 0.375D + state.additionalY, 0.0D);

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.yRot));
        poseStack.mulPose(Axis.XN.rotationDegrees(state.xRot));
        if (state.zRot != 0) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(state.zRot));
        }

        poseStack.scale(-1.0F, -1.0F, 1.0F);

        collector.submitModel(this.getModel(state), state, poseStack, this.textures.get(state.woodType),
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);

        DyeColor color = state.seatType;
        if (color != null) {
            collector.submitModel(quiltModel, state, poseStack, this.quiltTextures.get(color),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        }

        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }

    public SledModel getModel(SledRenderState state) {
        return state.woodType.isBambooLike() ? modelBamboo : model;
    }

    private void extractLeash(SledEntity sled, SledRenderState state, float pPartialTicks,
                              float yRot, float xRot, float zRot) {
        Animal wolf = sled.getSledPuller();
        if (wolf != null) {
            boolean bear = Utils.getID(wolf.getType()).getPath().equals("grizzly_bear");
            Vec3 wolfPos = wolf.getRopeHoldPosition(pPartialTicks).add(0, wolf.isBaby() ? 0.1 : 0.25, 0);

            float bbw = wolf.getBbWidth() / (2.875f + (bear ? 1.5f : 0));
            Vec3 sledOffset = new Vec3(0.4125f, 0, 0.95f);
            Vec3 ropeOffset = new Vec3(bbw, 0, 0);

            //yaw
            float cos = Mth.cos(yRot);
            float sin = Mth.sin(yRot);

            //slope
            float pCos = Mth.cos(xRot);
            float pSin = Mth.sin(xRot);


            //wobble
            float wSin = Mth.sin(zRot);

            Vec3 sledPos = sled.getPosition(pPartialTicks);

            BlockPos sledEyePos = BlockPos.containing(sled.getEyePosition(pPartialTicks));
            BlockPos wolfEyePos = BlockPos.containing(wolf.getEyePosition(pPartialTicks));

            Level level = wolf.level();
            int blockLight0 = this.getBlockLightLevel(sled, sledEyePos);
            int blockLight1 = wolf.isOnFire() ? 15 : level.getBrightness(LightLayer.BLOCK, wolfEyePos);
            int skyLight0 = level.getBrightness(LightLayer.SKY, sledEyePos);
            int skyLight1 = level.getBrightness(LightLayer.SKY, wolfEyePos);

            state.leashStates = new ArrayList<>(2);
            for (int rope = -1; rope <= 1; rope += 2) {

                double wolfOffsetX = cos * ropeOffset.z + sin * ropeOffset.x * rope;
                double wolfOffsetZ = sin * ropeOffset.z - cos * ropeOffset.x * rope;
                double offsetX = (cos * sledOffset.z + sin * sledOffset.x * rope) * pCos;
                double offsetZ = (sin * sledOffset.z - cos * sledOffset.x * rope) * pCos;
                double offsetY = -pSin * sledOffset.length() + 0.25 + state.additionalY -
                        sledOffset.x * wSin * rope;


                var leash = new EntityRenderState.LeashState();
                leash.offset = new Vec3(offsetX, offsetY, offsetZ);
                leash.start = sledPos.add(leash.offset);
                leash.end = wolfPos.add(wolfOffsetX, 0, wolfOffsetZ);
                leash.startBlockLight = blockLight0;
                leash.endBlockLight = blockLight1;
                leash.startSkyLight = skyLight0;

                leash.endSkyLight = skyLight1;
                state.leashStates.add(leash);
            }
        }
    }

}
