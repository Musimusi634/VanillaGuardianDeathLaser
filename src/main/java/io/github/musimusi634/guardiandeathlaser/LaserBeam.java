// Includes code from DraconicEvolution (LaserBeamPhase and ChargeUpPhase and Phase)

package io.github.musimusi634.guardiandeathlaser;

import codechicken.lib.vec.Vector3;
import com.brandon3055.draconicevolution.init.DEDamage;
import com.brandon3055.draconicevolution.network.DraconicNetwork;
import io.github.musimusi634.guardiandeathlaser.network.GuardianDeathLaserNetwork;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.PacketDistributor;

public class LaserBeam {
    public LaserBeam(LivingEntity target,Guardian guardian) {
        this.guardian = guardian;
        attackTarget = target;
        laserTime = 0;
        RandomSource random = RandomSource.create();
        maxLaserTime = (4 * 30) + random.nextInt((4 * 30));
        this.damage = DEDamage.guardianLaser(guardian.level(), guardian);
    }

    public static final float BUILD_UP_TIME = 6F * 20F;
    public static final float SECONDARY_DELAY = 0.5F * 20F;
    public static final float SECONDARY_BUILD_UP = 20F;

    private final LivingEntity attackTarget;
    private final Guardian guardian;
    private int laserTime;
    private final int maxLaserTime;
    private boolean active = true;
    private final DamageSource damage;

    private int chargeTime;
    private int chargedTime;

    public void tick() {
        if (!attackTarget.isAlive()) return;
        int requiredChargeTime = 3 * 20;
        if (chargeTime < requiredChargeTime) {
            chargeTime++;
        } else {
            chargedTime++;
        }

        if (laserTime >= maxLaserTime) {
            active = false;
            return;
        }
        GuardianDeathLaserNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> guardian),
                new GuardianDeathLaserNetwork.GuardianLaserPacket(guardian.getId(),chargeTime,chargedTime));

        Vector3 headPos = new Vector3(guardian.getEyePosition());

        //Check for block Collision
        Vector3 beamPos = Vector3.fromEntityCenter(attackTarget);
        boolean obstructed = false;
        HitResult result = guardian.level().clip(new ClipContext(headPos.vec3(), beamPos.vec3(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, guardian));
        if (result.getType() != HitResult.Type.MISS) {
            beamPos = new Vector3(result.getLocation());
            obstructed = true;
        }

        if (getBeamCharge() < 0.5F) {
            return;
        }

        float beamPower = (getBeamCharge() - 0.5F) / 0.5F;
        if (fireSecondary()) {
            beamPower += getSecondaryCharge();
            DraconicNetwork.sendGuardianBeam(guardian.level(), headPos, beamPos, beamPower);
            beamPower += getSecondaryCharge() * (Float.MAX_VALUE / 5F);
        } else {
            DraconicNetwork.sendGuardianBeam(guardian.level(), headPos, beamPos, beamPower);
            beamPower *= 20;
        }

        if (obstructed & chargedTime % 2 == 0) {
            guardian.level().explode(null, damage, null, beamPos.x, beamPos.y, beamPos.z, 8, false, Level.ExplosionInteraction.MOB);
        } else if (!obstructed) {
            float prevHealth = attackTarget.getHealth();
            if (getSecondaryCharge() >= 1) {
                /*
                 * I absolutely hate that I have to do this. But seriously. If some random mid-tier armor with "100% damage absorption" can just magically block
                 * 60,000,000,000,000,000,000,000,000,000,000,000,000 hit points worth of damage like It's nothing. What the hell am I supposed to do?
                 * Guardian beam at full power = death. End of story.
                 * */
                attackTarget.getCombatTracker().recordDamage(damage, beamPower);
                attackTarget.setHealth(prevHealth - beamPower);
                attackTarget.gameEvent(GameEvent.ENTITY_DAMAGE, damage.getEntity());
                if (attackTarget.isDeadOrDying()) {
                    attackTarget.die(damage);
                    GuardianDeathLaserMod.LOGGER.info("die : " + attackTarget.getDisplayName().getString() + attackTarget.isDeadOrDying() + attackTarget.isAlive() + attackTarget.getHealth());
                }
            } else {
                attackTarget.hurt(damage, beamPower);
            }
        }
        if (getBeamCharge() >= 1) {
            laserTime++;
        }
    }

    public float getBeamCharge() {
        return Math.min(chargedTime / BUILD_UP_TIME, 1F);
    }

    public boolean fireSecondary() {
        return chargedTime - BUILD_UP_TIME - SECONDARY_DELAY > 0;
    }

    public float getSecondaryCharge() {
        return Math.min((chargedTime - BUILD_UP_TIME - SECONDARY_DELAY) / SECONDARY_BUILD_UP, 1F);
    }

    public boolean isActive() {
        return active;
    }

    public static void sendStopPacket(Guardian guardian) {
        GuardianDeathLaserNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> guardian),
                new GuardianDeathLaserNetwork.GuardianLaserStopPacket(guardian.getId()));
    }
}
