package ol1v3.traderbell.mixin.client;

import net.minecraft.world.entity.Entity;
import ol1v3.traderbell.client.TraderWatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The outline color of an announced trader, unless a scoreboard team already gives it one. */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void traderbell$outlineColor(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity) (Object) this;
        if (self.getTeam() == null && self.level() instanceof net.minecraft.client.multiplayer.ClientLevel && TraderWatch.isHighlighted(self))
            cir.setReturnValue(TraderWatch.highlightColor());
    }
}
