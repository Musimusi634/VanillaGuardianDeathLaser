package io.github.musimusi634.guardiandeathlaser;

import com.mojang.logging.LogUtils;
import io.github.musimusi634.guardiandeathlaser.network.GuardianDeathLaserNetwork;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(GuardianDeathLaserMod.MODID)
public class GuardianDeathLaserMod
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "guardian_death_laser";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    static {
        GuardianDeathLaserNetwork.register();
    }
}
