package toni.immersivearmorhud;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import toni.immersivearmorhud.foundation.ArmorHUDResourceListener;
import toni.immersivearmorhud.foundation.config.AllConfigs;
import toni.immersivearmorhud.platform.Platform;
import toni.immersivearmorhud.playtest.PlaytestChecks;

/** Client-only setup, called by each loader's client entry after {@link ImmersiveArmorHUD#init}. Never runs on a dedicated server. */
public final class ImmersiveArmorHUDClient {
    private static long markFrames;

    private ImmersiveArmorHUDClient() {
    }

    public static void init() {
        AllConfigs.register();
        registerChecks();
        ImmersiveArmorHUD.LOG.info("{} client ready", ImmersiveArmorHUD.NAME);
    }

    // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). They only run during a playtest.
    private static void registerChecks() {
        PlaytestChecks.register("mod_loaded", () -> PlaytestChecks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
        // the bundled list is loaded, and the helmet worn gets the sprite named: `java armorhud_textures diamond`
        PlaytestChecks.registerWithArgument("armorhud_textures", argument -> {
            var player = Minecraft.getInstance().player;
            if (player == null) return PlaytestChecks.result(false, "no player");
            var item = player.getItemBySlot(EquipmentSlot.HEAD).getItem();
            String sprite = ArmorHUDResourceListener.spriteFor(item);
            String texture = String.valueOf(ArmorHUDResourceListener.textureFor(item));
            boolean ok = ArmorHUDResourceListener.size() >= 19 && sprite.equals("immersivearmorhud:" + argument.trim());
            return PlaytestChecks.result(ok, ArmorHUDResourceListener.size() + " entries, helmet " + sprite + " (" + texture + ")");
        });
        PlaytestChecks.register("armorhud_mark", () -> {
            markFrames = ArmorBarRenderer.framesDrawn;
            return PlaytestChecks.result(true, "frames " + markFrames);
        });
        // `java armorhud_drawn <icons> <bars>`: frames were drawn since the mark, the last one with that many icons and durability bars
        PlaytestChecks.registerWithArgument("armorhud_drawn", argument -> {
            String[] parts = argument.trim().split("\\s+");
            int icons = Integer.parseInt(parts[0]), bars = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            long frames = ArmorBarRenderer.framesDrawn - markFrames;
            int fromBottom = Minecraft.getInstance().getWindow().getGuiScaledHeight() - ArmorBarRenderer.lastY;
            boolean ok = frames > 0 && ArmorBarRenderer.lastIcons == icons && ArmorBarRenderer.lastBars == bars;
            return PlaytestChecks.result(ok, frames + " frames since the mark, " + ArmorBarRenderer.lastIcons + " icons, "
                + ArmorBarRenderer.lastBars + " bars, " + fromBottom + " px above the bottom");
        });
        // nothing was drawn since the mark (creative mode, no armor)
        PlaytestChecks.register("armorhud_hidden", () -> {
            long frames = ArmorBarRenderer.framesDrawn - markFrames;
            return PlaytestChecks.result(frames == 0, frames + " frames since the mark");
        });
        // `java armorhud_wear <fraction>`: uses up that much of every worn piece's durability (on the integrated server)
        PlaytestChecks.registerWithArgument("armorhud_wear", argument -> {
            float fraction = Float.parseFloat(argument.trim());
            var server = Minecraft.getInstance().getSingleplayerServer();
            if (server == null) return PlaytestChecks.result(false, "no integrated server");
            server.execute(() -> {
                for (var player : server.getPlayerList().getPlayers()) {
                    for (var slot : ArmorBarRenderer.ARMOR_SLOTS) {
                        var stack = player.getItemBySlot(slot);
                        if (!stack.isEmpty() && stack.isDamageableItem()) stack.setDamageValue((int) (stack.getMaxDamage() * fraction));
                    }
                }
            });
            return PlaytestChecks.result(true, "wear " + fraction);
        });
    }
}
