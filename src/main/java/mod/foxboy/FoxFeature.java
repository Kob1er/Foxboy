package mod.foxboy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class FoxFeature extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static Identifier texture(String name) {
        return new Identifier("foxboy", "textures/entity/" + name + ".png");
    }

    private final ModelPart ears;
    private final ModelPart tail;
    private final ModelPart horns = buildHorns();
    private final ModelPart wings = buildWings();
    private final PlayerEntityModel<AbstractClientPlayerEntity> wide = outfitModel(false);
    private final PlayerEntityModel<AbstractClientPlayerEntity> slim = outfitModel(true);

    public FoxFeature(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
        ears = buildEars();
        tail = buildTail();
    }

    // Наряд: копия модели игрока, чуть толще скина, но тоньше брони
    private static PlayerEntityModel<AbstractClientPlayerEntity> outfitModel(boolean thin) {
        ModelData data = PlayerEntityModel.getTexturedModelData(new Dilation(0.3F), thin);
        return new PlayerEntityModel<>(TexturedModelData.of(data, 64, 64).createModel(), thin);
    }

    static ModelPart buildEars() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        for (int side : new int[]{-1, 1}) {
            float x = side * 2.5F;
            root.addChild("ear" + side, ModelPartBuilder.create()
                    .uv(0, 0).cuboid(-1.5F, -2F, -0.5F, 3, 2, 1)        // основание
                    .uv(0, 32).cuboid(-0.5F, -4F, -0.5F, 1, 2, 1)       // тёмный кончик
                    .uv(32, 32).cuboid(-0.5F, -2F, -0.7F, 1, 2, 1),     // розовая серединка
                    ModelTransform.of(x, -8.5F, -1F, 0F, 0F, side * 0.15F));
        }
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    private static ModelPart buildHorns() {
        ModelData data = new ModelData();
        for (int side : new int[]{-1, 1}) {
            data.getRoot().addChild("horn" + side, ModelPartBuilder.create()
                    .uv(16, 48).cuboid(-0.5F, -2F, -0.5F, 1, 2, 1)
                    .uv(16, 48).cuboid(-0.5F, -3F, 0.3F, 1, 1, 1),
                    ModelTransform.of(side * 1.2F, -8F, -3F, -0.2F, 0F, side * 0.3F));
        }
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    private static ModelPart buildWings() {
        ModelData data = new ModelData();
        for (int side : new int[]{-1, 1}) {
            data.getRoot().addChild("wing" + side, ModelPartBuilder.create()
                    .uv(0, 48).cuboid(side < 0 ? -8F : 0F, -1F, 0F, 8, 1, 1)
                    .uv(48, 48).cuboid(side < 0 ? -8F : 1F, 0F, 0F, 7, 5, 1),
                    ModelTransform.pivot(side * 1F, 2F, 2.4F));
        }
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    static ModelPart buildTail() {
        ModelData data = new ModelData();
        ModelPartData first = data.getRoot().addChild("first",
                ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, -1.5F, 0F, 3, 3, 4),
                ModelTransform.pivot(0F, 10F, 2F));
        ModelPartData second = first.addChild("second",
                ModelPartBuilder.create().uv(0, 0).cuboid(-2F, -2F, 0F, 4, 4, 5),
                ModelTransform.pivot(0F, 0F, 3.5F));
        second.addChild("tip",
                ModelPartBuilder.create().uv(32, 0).cuboid(-1.5F, -1.5F, 0F, 3, 3, 4),
                ModelTransform.pivot(0F, 0F, 4.5F));
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float age, float headYaw, float headPitch) {
        // Только ваш персонаж
        if (player != MinecraftClient.getInstance().player || player.isInvisible()
                || !player.hasStatusEffect(Foxboy.FORM)) return;

        int overlay = LivingEntityRenderer.getOverlay(player, 0F);
        boolean thin = "slim".equals(player.getModel());

        PlayerEntityModel<AbstractClientPlayerEntity> outfit = thin ? slim : wide;
        getContextModel().copyBipedStateTo(outfit);
        outfit.setVisible(false);
        int skin = player.getStatusEffect(Foxboy.FORM).getAmplifier();
        outfit.body.visible = true;
        outfit.leftArm.visible = true;
        outfit.rightArm.visible = true;
        outfit.leftLeg.visible = true;
        outfit.rightLeg.visible = true;
        if (skin == 0) {
        VertexConsumer cloth = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture(thin ? "outfit_slim" : "outfit")));
        outfit.render(matrices, cloth, light, overlay, 1F, 1F, 1F, 1F);
        }

        VertexConsumer fur = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture(skin == 0 ? "fur" : "fur_white")));

        matrices.push();
        getContextModel().head.rotate(matrices);
        ears.render(matrices, fur, light, overlay);
        horns.render(matrices, fur, light, overlay);
        matrices.pop();

        // Хвост: покачивается всегда, сильнее при ходьбе
        float swing = MathHelper.sin(age * 0.1F) * 0.2F + MathHelper.sin(limbAngle * 0.6662F) * 0.4F * limbDistance;
        ModelPart activeTail = tail;
        ModelPart first = activeTail.getChild("first");
        ModelPart second = first.getChild("second");
        ModelPart tip = second.getChild("tip");
        first.yaw = swing;
        first.pitch = -0.7F + limbDistance * 0.4F;
        second.yaw = swing * 0.7F;
        second.pitch = 0.3F;
        tip.yaw = swing * 0.5F;
        tip.pitch = 0.4F;

        matrices.push();
        getContextModel().body.rotate(matrices);
        activeTail.render(matrices, fur, light, overlay);
        float flap = 0.5F + MathHelper.sin(age * 0.12F) * 0.2F;
        wings.getChild("wing-1").yaw = flap;
        wings.getChild("wing1").yaw = -flap;
        wings.render(matrices, fur, light, overlay);
        matrices.pop();
    }
}
