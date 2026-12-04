package com.possible_triangle.create_jetpack.client;

import com.possible_triangle.create_jetpack.CJConstants;
import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import com.possible_triangle.create_jetpack.world.item.JetpackItem;
import com.zurrtum.create.content.equipment.armor.BacktankUtil;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ControlsDisplay {

    private static final Identifier CONTROLS = Identifier.fromNamespaceAndPath(
            CJConstants.MOD_ID, "textures/gui/controls.png"
    );
    private static final Identifier AIR_INDICATOR = Identifier.fromNamespaceAndPath(
            CJConstants.MOD_ID, "textures/gui/air_indicator.png"
    );
    private static final Identifier LAYER_ID = Identifier.fromNamespaceAndPath(
            CJConstants.MOD_ID, "jetpack_controls"
    );

    private static final int ICON_MARGIN = 6;
    private static final int SPRITE_WIDTH = 16 + ICON_MARGIN;
    private static final int AIR_BAR_WIDTH = 5;

    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, LAYER_ID, ControlsDisplay::render);
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!Configs.CLIENT.overlay.enabled) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        Player player = mc.player;
        ItemStack equipped = JetpackItem.getEquippedJetpack(player);
        if (equipped == null || equipped.isEmpty()) {
            return;
        }

        float scale = (float) Configs.CLIENT.overlay.scale;
        if (scale <= 0.0F) {
            return;
        }

        int rawX = Configs.CLIENT.overlay.positionX;
        int rawY = Configs.CLIENT.overlay.positionY;
        int startX = (int) ((rawX >= 0 ? rawX : graphics.guiWidth() + rawX - 50) / scale);
        int startY = (int) ((rawY >= 0 ? rawY : graphics.guiHeight() + rawY - 24) / scale);

        boolean engineActive = JetpackKeybinds.isActive();
        boolean hoverActive = JetpackKeybinds.isHover();

        renderControlIcon(
                graphics,
                mc,
                startX,
                startY,
                scale,
                0,
                0,
                engineActive,
                JetpackKeybinds.TOGGLE_ACTIVE,
                "overlay." + CJConstants.MOD_ID + ".control.active"
        );

        int renderedIcons = 1;
        if (engineActive) {
            renderControlIcon(
                    graphics,
                    mc,
                    startX,
                    startY,
                    scale,
                    1,
                    SPRITE_WIDTH,
                    hoverActive,
                    JetpackKeybinds.TOGGLE_HOVER,
                    "overlay." + CJConstants.MOD_ID + ".control.hover"
            );
            renderedIcons = 2;

            renderAirBar(graphics, player, startX + SPRITE_WIDTH * renderedIcons, startY, scale);
        }
    }

    private static void renderControlIcon(
            GuiGraphicsExtractor graphics,
            Minecraft mc,
            int startX,
            int startY,
            float scale,
            int iconIndex,
            int xOffset,
            boolean active,
            KeyMapping key,
            String labelKey
    ) {
        graphics.pose().pushMatrix();
        graphics.pose().scale(scale, scale);

        int spriteIndex = iconIndex + (active ? 0 : 2);
        float u = (spriteIndex % 2) * 16.0F;
        float v = (spriteIndex / 2) * 16.0F;
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                CONTROLS,
                startX + xOffset,
                startY,
                u,
                v,
                16,
                16,
                32,
                32
        );

        float textScale = 0.5F;
        graphics.pose().scale(textScale, textScale);
        int textX = (int) ((startX + 8 + xOffset) * (1.0F / textScale));
        int textY = startY * 2 + 36;
        Component text = Component.translatable(labelKey, key.getTranslatedKeyMessage());
        int color = active ? 0xFFFFFFFF : 0xFFBBBBBB;
        graphics.centeredText(mc.font, text, textX, textY, color);

        graphics.pose().popMatrix();
    }

    private static void renderAirBar(
            GuiGraphicsExtractor graphics,
            Player player,
            int x,
            int startY,
            float scale
    ) {
        graphics.pose().pushMatrix();
        graphics.pose().scale(scale, scale);

        List<ItemStack> backtanks = BacktankUtil.getAllWithAir(player);
        ItemStack airSource = backtanks.isEmpty() ? ItemStack.EMPTY : backtanks.getFirst();
        int maxAir = BacktankUtil.maxAir(airSource);
        int air = BacktankUtil.getAir(airSource);
        int barHeight = maxAir > 0 ? Math.clamp((int) Math.ceil((air * 14.0) / maxAir), 0, 14) : 0;

        boolean blink = player.level().getGameTime() % 20 < 5;
        boolean shrinking = JetpackFlightHandler.getCurrentAction(player) != JetpackFlightHandler.FlightAction.NONE;

        renderBarSegment(graphics, x, startY, 1, 16, 0);
        int fillHeight = (shrinking && barHeight > 0 && blink) ? barHeight - 1 : barHeight;
        if (fillHeight > 0) {
            renderBarSegment(graphics, x, startY, 0, fillHeight, 1);
        }

        graphics.pose().popMatrix();
    }

    private static void renderBarSegment(
            GuiGraphicsExtractor graphics,
            int x,
            int startY,
            int index,
            int barHeight,
            int spriteOffset
    ) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                AIR_INDICATOR,
                x,
                startY + (19 - barHeight) - spriteOffset,
                (float) (AIR_BAR_WIDTH * index),
                16.0F - barHeight - spriteOffset,
                AIR_BAR_WIDTH,
                barHeight,
                16,
                16
        );
    }
}
