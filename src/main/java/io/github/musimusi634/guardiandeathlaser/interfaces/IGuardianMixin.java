package io.github.musimusi634.guardiandeathlaser.interfaces;

public interface IGuardianMixin {
    void vanillaGuardianDeathLaser$syncProgress(int chargeTime,int chargedTime);
    boolean vanillaGuardianDeathLaser$isActive();
    boolean vanillaGuardianDeathLaser$isEnded();
    void vanillaGuardianDeathLaser$endLaser();
}
