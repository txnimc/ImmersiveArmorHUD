package toni.immersivearmorhud;

import toni.immersivearmorhud.platform.Platform;
import toni.immersivearmorhud.playtest.PlaytestBoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class ImmersiveArmorHUD {
    public static final String MOD_ID = "immersivearmorhud";
    public static final String NAME = "Immersive Armor HUD";
    /** The names the 1.x versions of this mod used. */
    public static final String ID = MOD_ID;
    public static final String MODNAME = NAME;
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    private ImmersiveArmorHUD() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        PlaytestBoot.init();
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }
}
