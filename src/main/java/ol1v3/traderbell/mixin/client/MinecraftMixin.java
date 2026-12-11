package ol1v3.traderbell.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import ol1v3.traderbell.client.TraderWatch;
import ol1v3.traderbell.config.AllConfigs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The trader watch runs at the end of every client tick. The outline is the game's own glowing outline, switched on
 * for announced traders on this client only: the entity gets no Glowing effect and the server knows nothing of it.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void traderbell$tick(CallbackInfo ci) {
        TraderWatch.tick((Minecraft) (Object) this);
    }

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void traderbell$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (TraderWatch.isHighlighted(entity) && AllConfigs.client().highlight.get()) cir.setReturnValue(true);
    }
}
