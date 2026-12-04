package com.possible_triangle.create_jetpack.client;

import com.possible_triangle.create_jetpack.CJConstants;
import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import com.possible_triangle.create_jetpack.network.JetpackInputPayload;
import com.possible_triangle.create_jetpack.world.item.JetpackItem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class JetpackKeybinds {

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(CJConstants.MOD_ID, "jetpack")
    );

    public static final KeyMapping TOGGLE_ACTIVE = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key." + CJConstants.MOD_ID + ".toggle_active", GLFW.GLFW_KEY_V, CATEGORY)
    );

    public static final KeyMapping TOGGLE_HOVER = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key." + CJConstants.MOD_ID + ".toggle_hover", GLFW.GLFW_KEY_H, CATEGORY)
    );

    private static boolean active;
    private static boolean hover;
    private static JetpackFlightHandler.JetpackInputState lastSentState;
    private static int ticksSinceSend;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(JetpackKeybinds::onEndClientTick);
    }

    private static void onEndClientTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            reset();
            return;
        }
        if (mc.isPaused()) {
            return;
        }

        ItemStack equipped = JetpackItem.getEquippedJetpack(mc.player);
        if (equipped == null || equipped.isEmpty()) {
            drainClicks();
            if (active || hover || (lastSentState != null && lastSentState.active())) {
                active = false;
                hover = false;
                sendPayload(new JetpackFlightHandler.JetpackInputState(
                        false, false, false, false, false, false, false, false
                ));
                lastSentState = null;
                ticksSinceSend = 0;
            }
            return;
        }

        while (TOGGLE_ACTIVE.consumeClick()) {
            active = !active;
        }
        while (TOGGLE_HOVER.consumeClick()) {
            hover = !hover;
        }

        JetpackFlightHandler.JetpackInputState input = new JetpackFlightHandler.JetpackInputState(
                active,
                hover,
                mc.options.keyJump.isDown(),
                mc.options.keyShift.isDown(),
                mc.options.keyUp.isDown(),
                mc.options.keyDown.isDown(),
                mc.options.keyLeft.isDown(),
                mc.options.keyRight.isDown()
        );

        if (!input.equals(lastSentState) || (active && ticksSinceSend >= 10)) {
            sendPayload(input);
            lastSentState = input;
            ticksSinceSend = 0;
        } else {
            ticksSinceSend++;
        }

        JetpackFlightHandler.tickClientPlayer(mc.player, input);
    }

    private static void drainClicks() {
        while (TOGGLE_ACTIVE.consumeClick()) {
            // discard buffered key presses while no jetpack is equipped
        }
        while (TOGGLE_HOVER.consumeClick()) {
            // discard buffered key presses while no jetpack is equipped
        }
    }

    private static void sendPayload(JetpackFlightHandler.JetpackInputState input) {
        ClientPlayNetworking.send(new JetpackInputPayload(
                input.active(),
                input.hover(),
                input.ascend(),
                input.descend(),
                input.forward(),
                input.backward(),
                input.left(),
                input.right()
        ));
    }

    public static void reset() {
        active = false;
        hover = false;
        lastSentState = null;
        ticksSinceSend = 0;
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isHover() {
        return hover;
    }
}
