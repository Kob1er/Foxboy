package mod.foxboy.mixin;

import mod.foxboy.Foxboy;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class SkinMixin {
    // Номер скина хранится в уровне эффекта; 0 значит свой скин
    private int foxboy$index() {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (self != MinecraftClient.getInstance().player) return 0;
        StatusEffectInstance form = self.getStatusEffect(Foxboy.FORM);
        return form == null ? 0 : form.getAmplifier();
    }

    @Inject(method = "getSkinTexture", at = @At("HEAD"), cancellable = true)
    private void foxboy$skin(CallbackInfoReturnable<Identifier> cir) {
        int i = foxboy$index();
        if (i > 0) cir.setReturnValue(new Identifier("foxboy", "textures/skin/" + i + ".png"));
    }

    // Все четыре скина с тонкими руками
    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void foxboy$model(CallbackInfoReturnable<String> cir) {
        if (foxboy$index() > 0) cir.setReturnValue("slim");
    }
}
