package toni.immersivearmorhud.playtest;

import toni.immersivearmorhud.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import toni.immersivearmorhud.foundation.ArmorHUDResourceListener;
import toni.immersivearmorhud.foundation.config.AllConfigs;
import toni.immersivearmorhud.platform.Platform;
import ol1v3.comparator.api.CheckSet;

/** Immersive Armor HUD's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    private static long markFrames;

    @Override
    public void register() {
        // the bundled list is loaded, and the helmet worn gets the sprite named: `java armorhud_textures diamond`
        ol1v3.comparator.api.Checks.registerWithArgument("armorhud_textures", argument -> {
            var player = Minecraft.getInstance().player;
            if (player == null) return ol1v3.comparator.api.Checks.result(false, "no player");
            var item = player.getItemBySlot(EquipmentSlot.HEAD).getItem();
            String sprite = ArmorHUDResourceListener.spriteFor(item);
            String texture = String.valueOf(ArmorHUDResourceListener.textureFor(item));
            boolean ok = ArmorHUDResourceListener.size() >= 19 && sprite.equals("immersivearmorhud:" + argument.trim());
            return ol1v3.comparator.api.Checks.result(ok, ArmorHUDResourceListener.size() + " entries, helmet " + sprite + " (" + texture + ")");
        });
        ol1v3.comparator.api.Checks.register("armorhud_mark", () -> {
            markFrames = ArmorBarRenderer.framesDrawn;
            return ol1v3.comparator.api.Checks.result(true, "frames " + markFrames);
        });
        // `java armorhud_drawn <icons> <bars>`: frames were drawn since the mark, the last one with that many icons and durability bars
        ol1v3.comparator.api.Checks.registerWithArgument("armorhud_drawn", argument -> {
            String[] parts = argument.trim().split("\\s+");
            int icons = Integer.parseInt(parts[0]), bars = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            long frames = ArmorBarRenderer.framesDrawn - markFrames;
            int fromBottom = Minecraft.getInstance().getWindow().getGuiScaledHeight() - ArmorBarRenderer.lastY;
            boolean ok = frames > 0 && ArmorBarRenderer.lastIcons == icons && ArmorBarRenderer.lastBars == bars;
            return ol1v3.comparator.api.Checks.result(ok, frames + " frames since the mark, " + ArmorBarRenderer.lastIcons + " icons, "
                + ArmorBarRenderer.lastBars + " bars, " + fromBottom + " px above the bottom");
        });
        // nothing was drawn since the mark (creative mode, no armor)
        ol1v3.comparator.api.Checks.register("armorhud_hidden", () -> {
            long frames = ArmorBarRenderer.framesDrawn - markFrames;
            return ol1v3.comparator.api.Checks.result(frames == 0, frames + " frames since the mark");
        });
        // `java armorhud_wear <fraction>`: uses up that much of every worn piece's durability (on the integrated server)
        ol1v3.comparator.api.Checks.registerWithArgument("armorhud_wear", argument -> {
            float fraction = Float.parseFloat(argument.trim());
            var server = Minecraft.getInstance().getSingleplayerServer();
            if (server == null) return ol1v3.comparator.api.Checks.result(false, "no integrated server");
            server.execute(() -> {
                for (var player : server.getPlayerList().getPlayers()) {
                    for (var slot : ArmorBarRenderer.ARMOR_SLOTS) {
                        var stack = player.getItemBySlot(slot);
                        if (!stack.isEmpty() && stack.isDamageableItem()) stack.setDamageValue((int) (stack.getMaxDamage() * fraction));
                    }
                }
            });
            return ol1v3.comparator.api.Checks.result(true, "wear " + fraction);
        });
    }
}
