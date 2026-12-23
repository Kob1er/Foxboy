package mod.foxboy.mixin;

import mod.foxboy.EchoEntity;
import mod.foxboy.Foxboy;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class CharmMixin {
    // Очарование: мобы не выбирают вас целью
    @Inject(method = "canTarget(Lnet/minecraft/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void foxboy$charm(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof EchoEntity) && target.hasStatusEffect(Foxboy.FORM)) cir.setReturnValue(false);
    }
}
