package toni.immersivearmorhud;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import toni.immersivearmorhud.foundation.ArmorHUDResourceListener;
import toni.immersivearmorhud.foundation.config.AllConfigs;
import toni.immersivearmorhud.platform.Platform;

/** Client-only setup, called by each loader's client entry after {@link ImmersiveArmorHUD#init}. Never runs on a dedicated server. */
public final class ImmersiveArmorHUDClient {

    private ImmersiveArmorHUDClient() {
    }

    public static void init() {
        AllConfigs.register();
        registerChecks();
        ImmersiveArmorHUD.LOG.info("{} client ready", ImmersiveArmorHUD.NAME);
    }

    // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). They only run during a playtest.
    private static void registerChecks() {
    }
}
