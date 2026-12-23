package mod.foxboy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class EchoRenderer extends BipedEntityRenderer<EchoEntity, BipedEntityModel<EchoEntity>> {
    private static final Identifier BODY = new Identifier("foxboy", "textures/entity/echo.png");
    private static final Identifier FUR = new Identifier("foxboy", "textures/entity/echo_fur.png");
    private static final Identifier EYES = new Identifier("foxboy", "textures/entity/echo_eyes.png");

    public EchoRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0F);
        ModelPart ears = FoxFeature.buildEars();
        ModelPart tail = FoxFeature.buildTail();
        addFeature(new FeatureRenderer<EchoEntity, BipedEntityModel<EchoEntity>>(this) {
            @Override
            public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, EchoEntity echo,
                               float limbAngle, float limbDistance, float tickDelta, float age,
                               float headYaw, float headPitch) {
                int overlay = LivingEntityRenderer.getOverlay(echo, 0F);
                VertexConsumer fur = consumers.getBuffer(RenderLayer.getEntityTranslucent(FUR));
                matrices.push();
                getContextModel().head.rotate(matrices);
                ears.render(matrices, fur, light, overlay);
                matrices.pop();
                matrices.push();
                getContextModel().body.rotate(matrices);
                tail.render(matrices, fur, light, overlay);
                matrices.pop();
                getContextModel().render(matrices, consumers.getBuffer(RenderLayer.getEyes(EYES)),
                        0xF00000, OverlayTexture.DEFAULT_UV, 1F, 1F, 1F, 1F);
            }
        });
    }

    @Override
    public void render(EchoEntity echo, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light) {
        // В темноте Эхо видит только лис
        ClientPlayerEntity viewer = MinecraftClient.getInstance().player;
        if (viewer != null && !viewer.hasStatusEffect(Foxboy.FORM)
                && echo.getWorld().getLightLevel(echo.getBlockPos()) < 6) return;
        super.render(echo, yaw, tickDelta, matrices, consumers, light);
    }

    @Override
    protected RenderLayer getRenderLayer(EchoEntity echo, boolean showBody, boolean translucent, boolean showOutline) {
        return RenderLayer.getEntityTranslucent(BODY);
    }

    @Override
    public Identifier getTexture(EchoEntity echo) {
        return BODY;
    }
}
