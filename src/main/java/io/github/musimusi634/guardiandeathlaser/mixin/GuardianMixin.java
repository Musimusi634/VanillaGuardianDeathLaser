// Includes code from DraconicEvolution (LaserBeamPhase and ChargeUpPhase)

package io.github.musimusi634.guardiandeathlaser.mixin;

import com.brandon3055.draconicevolution.client.sound.SimpleSoundImpl;
import com.brandon3055.draconicevolution.handlers.DESounds;
import io.github.musimusi634.guardiandeathlaser.LaserBeam;
import io.github.musimusi634.guardiandeathlaser.interfaces.IGuardianMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Guardian.class)
public class GuardianMixin implements IGuardianMixin {
    @Unique
    protected int vanillaGuardianDeathLaser$chargeTime = 0;
    @Unique
    protected int vanillaGuardianDeathLaser$chargedTime = 0;
    @Unique
    protected int vanillaGuardianDeathLaser$effectTimer = 0;
    @Unique
    protected boolean vanillaGuardianDeathLaser$active = false;
    @Unique
    protected boolean vanillaGuardianDeathLaser$soundInitialized = false;
    @Unique
    protected boolean vanillaGuardianDeathLaser$secondarySoundInit = false;

    @Override
    public void vanillaGuardianDeathLaser$syncProgress(int chargeTime, int chargedTime) {
        vanillaGuardianDeathLaser$chargeTime = chargeTime;
        vanillaGuardianDeathLaser$chargedTime = chargedTime;
        if (!vanillaGuardianDeathLaser$isActive()) {
            vanillaGuardianDeathLaser$effectTimer = 0;
            vanillaGuardianDeathLaser$active = true;
            vanillaGuardianDeathLaser$soundInitialized = false;
            vanillaGuardianDeathLaser$secondarySoundInit = false;
        }
    }

    @Override
    public boolean vanillaGuardianDeathLaser$isEnded() {
        return !vanillaGuardianDeathLaser$isActive() || !((Guardian) (Object) this).isAlive();
    }

    @Override
    public boolean vanillaGuardianDeathLaser$isActive() {
        return vanillaGuardianDeathLaser$active;
    }

    @Override
    public void vanillaGuardianDeathLaser$endLaser() {
        vanillaGuardianDeathLaser$active = false;
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void onAiStep(CallbackInfo ci) {
        if (!vanillaGuardianDeathLaser$isActive()) return;
        Guardian guardian = (Guardian) (Object) this;
        Level level = guardian.level();
        if (!level.isClientSide()) return;
        int requiredChargeTime = 3 * 20;
        if (vanillaGuardianDeathLaser$effectTimer == 0) {
            vanillaGuardianDeathLaser$effectTimer = 20;
            level.playLocalSound(guardian.getX(), guardian.getY(), guardian.getZ(), DESounds.CRYSTAL_BEAM.get(), SoundSource.HOSTILE, 64, 1F + (float) vanillaGuardianDeathLaser$chargeTime / requiredChargeTime, false);
        }else {
            vanillaGuardianDeathLaser$effectTimer--;
        }

        if (vanillaGuardianDeathLaser$chargeTime >= requiredChargeTime && !vanillaGuardianDeathLaser$soundInitialized) {
            vanillaGuardianDeathLaser$soundInitialized = true;
            SimpleSoundImpl.create(DESounds.BEAM.get(), SoundSource.HOSTILE, level.random)
                    .setPitchSupplier(() -> 0.5F + Math.min(vanillaGuardianDeathLaser$chargedTime / LaserBeam.BUILD_UP_TIME, 1F))
                    .setStoppedSupplier(this::vanillaGuardianDeathLaser$isEnded)
                    .setPos(guardian)
                    .setVolume(100)
                    .loop()
                    .play(Minecraft.getInstance());
        }
        if (vanillaGuardianDeathLaser$chargedTime - LaserBeam.BUILD_UP_TIME - LaserBeam.SECONDARY_DELAY > 0 && !vanillaGuardianDeathLaser$secondarySoundInit) {
            vanillaGuardianDeathLaser$secondarySoundInit = true;
            SimpleSoundImpl.create(DESounds.BEAM.get(), SoundSource.HOSTILE, level.random)
                    .setPitchSupplier(() -> 1.5F + Math.min((vanillaGuardianDeathLaser$chargedTime - LaserBeam.BUILD_UP_TIME - LaserBeam.SECONDARY_DELAY) / LaserBeam.SECONDARY_BUILD_UP, 1F))
                    .setStoppedSupplier(this::vanillaGuardianDeathLaser$isEnded)
                    .setPos(guardian)
                    .setVolume(100)
                    .loop()
                    .play(Minecraft.getInstance());
        }
    }
}
