package toni.immersivearmorhud.platform.fabric;

//? fabric {
import toni.immersivearmorhud.ImmersiveArmorHUDClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ImmersiveArmorHUDClient.init();
    }
}
//?}
