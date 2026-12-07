package toni.immersivearmorhud.foundation.config;

import toni.immersivearmorhud.ImmersiveArmorHUD;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/** config/immersivearmorhud-client.toml, read and written by TxniLib's ConfigBase. */
public class AllConfigs {
    private static CClient client;

    public static CClient client() {
        return client;
    }

    public static void register() {
        if (client == null) client = ConfigBase.register(ImmersiveArmorHUD.MOD_ID, ConfigType.CLIENT, CClient::new);
    }
}
