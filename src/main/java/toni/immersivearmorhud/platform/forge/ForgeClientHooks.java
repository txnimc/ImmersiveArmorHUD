package toni.immersivearmorhud.platform.forge;

//? forge {
/*import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import toni.immersivearmorhud.ArmorBarRenderer;

// Forge 1.20.1 draws the HUD as a list of overlays that count the rows used on each side: the armor row is one more,
// after the vehicle's hearts.
final class ForgeClientHooks {
    private ForgeClientHooks() {
    }

    static void register() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterGuiOverlaysEvent event) ->
            event.registerAbove(VanillaGuiOverlay.MOUNT_HEALTH.id(), "armor_hud", (gui, graphics, partialTick, width, height) -> {
                if (gui.getMinecraft().options.hideGui || !gui.shouldDrawSurvivalElements()) return;
                boolean right = ArmorBarRenderer.rightAligned();
                if (ArmorBarRenderer.render(graphics, graphics.guiHeight() - (right ? gui.rightHeight : gui.leftHeight))) {
                    if (right) gui.rightHeight += 10;
                    else gui.leftHeight += 10;
                }
            }));
    }
}
*///?}
