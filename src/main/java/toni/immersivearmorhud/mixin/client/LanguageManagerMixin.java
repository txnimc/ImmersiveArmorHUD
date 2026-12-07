package toni.immersivearmorhud.mixin.client;

import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.immersivearmorhud.foundation.ArmorHUDResourceListener;

/** The resource packs were (re)loaded: read the armor texture lists. A hook that exists on every version, without Fabric API. */
@Mixin(LanguageManager.class)
public class LanguageManagerMixin {
    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void immersivearmorhud$loadTextures(ResourceManager manager, CallbackInfo ci) {
        ArmorHUDResourceListener.onResourceManagerReload(manager);
    }
}
