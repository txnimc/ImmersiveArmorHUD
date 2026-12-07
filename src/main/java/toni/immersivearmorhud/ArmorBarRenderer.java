package toni.immersivearmorhud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import toni.immersivearmorhud.foundation.ArmorHUDResourceListener;
import toni.immersivearmorhud.foundation.config.AllConfigs;

//? if >=26.1 {
import net.minecraft.client.renderer.RenderPipelines;
//?}

/** Draws one 8x8 icon for each armor piece worn, in a row above the health (or food) bar, with a durability bar below half. */
public class ArmorBarRenderer {
    public static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

    private static final int BLACK = 0xFF000000, GREEN = 0xFF00FF00, ORANGE = 0xFFFFA500, RED = 0xFFFF0000;

    // what the last frame drew, for the playtests
    public static long framesDrawn;
    public static int lastIcons, lastBars, lastY;

    /** Survival HUD shown: not hidden with F1, a player's view, and a game mode with health. */
    public static boolean shouldRender() {
        var minecraft = Minecraft.getInstance();
        //? if >=26.3 {
        boolean hidden = minecraft.gui.hud.isHidden();
        //?} else {
        /*boolean hidden = minecraft.options.hideGui;
        *///?}
        return !hidden && minecraft.getCameraEntity() instanceof Player
            && minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer();
    }

    public static boolean rightAligned() {
        return AllConfigs.client() != null && AllConfigs.client().rightAligned.get();
    }

    /**
     * Where the row goes in the game's own HUD layout (Fabric; NeoForge and Forge keep count of the rows themselves):
     * on the left above the hearts and the armor points, on the right above the food and the air bubbles.
     */
    public static int vanillaTop(int guiHeight) {
        var player = Minecraft.getInstance().player;
        if (player == null || rightAligned()) return guiHeight - 59;

        float health = Math.max(player.getMaxHealth(), player.getHealth());
        int rows = Math.max(Mth.ceil((health + Mth.ceil(player.getAbsorptionAmount())) / 2f / 10f), 1);
        int rowHeight = Math.max(10 - (rows - 2), 3);
        int top = guiHeight - 39 - (rows - 1) * rowHeight - 10;
        return player.getArmorValue() > 0 ? top - 10 : top;
    }

    private static float getDurabilityPercentage(ItemStack stack) {
        int maxDurability = stack.getMaxDamage();
        if (!stack.isDamageableItem() || maxDurability <= 0) return 1f;
        return 1f - (stack.getDamageValue() / (float) maxDurability);
    }

    private static int getDurabilityColor(float durability) {
        if (durability > 0.51) return GREEN;
        if (durability > 0.25) return ORANGE;
        return RED;
    }

    /** Draws the row with its top at {@code vanillaHeight} (plus the config's offset). True when anything was drawn. */
    public static boolean render(GuiGraphicsExtractor graphics, int vanillaHeight) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || client.level == null || AllConfigs.client() == null)
            return false;

        boolean rightAligned = AllConfigs.client().rightAligned.get();
        int yOffset = AllConfigs.client().yOffset.get();
        int xOffset = AllConfigs.client().xOffset.get();
        int screenWidth = graphics.guiWidth();

        int slotOffset = 0, bars = 0;
        int y = yOffset + vanillaHeight;

        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            ItemStack stack = player.getItemBySlot(ARMOR_SLOTS[i]);
            if (stack.isEmpty()) continue;

            int u = i * 8;
            int x = (rightAligned ? 149 : 0) + xOffset + (screenWidth / 2) - 91 + (slotOffset * 8);
            Identifier texture = ArmorHUDResourceListener.textureFor(stack.getItem());

            //? if >=26.1 {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, texture, 33, 9, u, 0, x, y, 8, 8);
            //?}
            //? if >=1.21 <26.1 {
            /*graphics.blitSprite(texture, 33, 9, u, 0, x, y, 8, 8);
            *///?}
            //? if <1.21 {
            /*graphics.blit(texture, x, y, 8, 8, (float) u, 0f, 8, 8, 33, 9);
            *///?}

            float durability = getDurabilityPercentage(stack);
            if (durability < 0.5f) {
                int barWidth = (int) (6 * durability);
                graphics.fill(x + 1, y + 7, x + 8, y + 8, BLACK);
                graphics.fill(x + 1, y + 7, x + 2 + barWidth, y + 8, getDurabilityColor(durability));
                bars++;
            }

            slotOffset++;
        }

        if (slotOffset > 0) framesDrawn++;
        lastIcons = slotOffset;
        lastBars = bars;
        lastY = y;
        return slotOffset > 0;
    }
}
