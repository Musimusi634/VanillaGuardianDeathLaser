package io.github.musimusi634.guardiandeathlaser.mixin;

import io.github.musimusi634.guardiandeathlaser.LaserBeam;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Guardian;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Guardian.GuardianAttackGoal.class)
public abstract class GuardianAttackGoalMixin extends Goal {
    @Final
    @Shadow
    private Guardian guardian;

    @Unique
    @Nullable private LaserBeam vanillaGuardianDeathLaser$beam = null;

    @Inject(method = "tick",at = @At("HEAD"),cancellable = true)
    private void onTick(CallbackInfo ci) {
        LivingEntity livingentity = this.guardian.getTarget();
        if (livingentity != null) {
            this.guardian.getNavigation().stop();
            this.guardian.getLookControl().setLookAt(livingentity, 90.0F, 90.0F);
            if (vanillaGuardianDeathLaser$beam == null) {
                vanillaGuardianDeathLaser$beam = new LaserBeam(livingentity,this.guardian);
                this.guardian.setActiveAttackTarget(livingentity.getId());
                if (!this.guardian.isSilent()) {
                    this.guardian.level().broadcastEntityEvent(this.guardian, (byte)21);
                }
            }
            vanillaGuardianDeathLaser$beam.tick();
            if (!vanillaGuardianDeathLaser$beam.isActive()) {
                vanillaGuardianDeathLaser$beam = null;
                this.guardian.setTarget(null);
                this.guardian.setActiveAttackTarget(0);
                LaserBeam.sendStopPacket(this.guardian);
            }
            super.tick();
        }
        ci.cancel();
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void onStop(CallbackInfo ci) {
        vanillaGuardianDeathLaser$beam = null;
        LaserBeam.sendStopPacket(this.guardian);
    }
}
