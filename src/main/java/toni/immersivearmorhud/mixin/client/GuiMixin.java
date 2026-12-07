package toni.immersivearmorhud.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.immersivearmorhud.ArmorBarRenderer;

/**
 * Draws the armor row with the survival HUD, after the vehicle's hearts (the last of the bars but the air bubbles).
 * 26.3 moved the HUD from Gui to Hud. NeoForge counts the rows used on each side (leftHeight, rightHeight): the row
 * takes the next free one there. Forge 1.20.1 draws its own HUD (ForgeGui): platform/forge/ForgeClientHooks.
 */
//? if >=26.3 {
@Mixin(net.minecraft.client.gui.Hud.class)
//?} else {
/*@Mixin(net.minecraft.client.gui.Gui.class)
*///?}
public class GuiMixin {
    //? if neoforge {
    /*@Shadow(remap = false) public int leftHeight;
    @Shadow(remap = false) public int rightHeight;
    *///?}

    //? if >=26.1 {
    @Inject(method = "extractVehicleHealth", at = @At("RETURN"))
    //?} else {
    /*@Inject(method = "renderVehicleHealth", at = @At("RETURN"))
    *///?}
    private void immersivearmorhud$drawArmor(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        //? if !forge {
        if (!ArmorBarRenderer.shouldRender()) return;
        //?}
        //? if fabric {
        ArmorBarRenderer.render(graphics, ArmorBarRenderer.vanillaTop(graphics.guiHeight()));
        //?}
        //? if neoforge {
        /*boolean right = ArmorBarRenderer.rightAligned();
        if (ArmorBarRenderer.render(graphics, graphics.guiHeight() - (right ? rightHeight : leftHeight))) {
            if (right) rightHeight += 10;
            else leftHeight += 10;
        }
        *///?}
    }
}
