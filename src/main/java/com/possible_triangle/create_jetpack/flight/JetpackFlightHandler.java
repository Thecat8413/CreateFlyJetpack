package com.possible_triangle.create_jetpack.flight;

import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.config.ServerConfig;
import com.possible_triangle.create_jetpack.network.JetpackInputPayload;
import com.possible_triangle.create_jetpack.world.item.JetpackItem;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class JetpackFlightHandler {

    public enum FlightAction {
        NONE,
        UP,
        HOVER,
        DOWN,
        ELYTRA_BOOST
    }

    public record JetpackInputState(
            boolean active,
            boolean hover,
            boolean ascend,
            boolean descend,
            boolean forward,
            boolean backward,
            boolean left,
            boolean right
    ) {
        public static JetpackInputState fromPayload(JetpackInputPayload payload) {
            return new JetpackInputState(
                    payload.active(),
                    payload.hover(),
                    payload.ascend(),
                    payload.descend(),
                    payload.forward(),
                    payload.backward(),
                    payload.left(),
                    payload.right()
            );
        }
    }

    private static final Map<UUID, JetpackInputState> SERVER_INPUTS = new ConcurrentHashMap<>();
    private static final Map<UUID, FlightAction> SERVER_ACTIONS = new ConcurrentHashMap<>();
    private static final Map<UUID, JetpackInputState> CLIENT_INPUTS = new ConcurrentHashMap<>();
    private static final Map<UUID, FlightAction> CLIENT_ACTIONS = new ConcurrentHashMap<>();

    private JetpackFlightHandler() {
    }

    public static void registerServerEvents() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tickServerPlayer(player);
            }
        });
    }

    public static void updatePlayerInput(ServerPlayer player, JetpackInputPayload payload) {
        JetpackInputState state = JetpackInputState.fromPayload(payload);
        SERVER_INPUTS.put(player.getUUID(), state);
        SERVER_ACTIONS.put(player.getUUID(), resolveAction(player, state));
    }

    public static void clearPlayer(UUID uuid) {
        SERVER_INPUTS.remove(uuid);
        SERVER_ACTIONS.remove(uuid);
        CLIENT_INPUTS.remove(uuid);
        CLIENT_ACTIONS.remove(uuid);
    }

    public static void tickClientPlayer(Player player, JetpackInputState input) {
        CLIENT_INPUTS.put(player.getUUID(), input);
        FlightAction action = resolveAction(player, input);
        CLIENT_ACTIONS.put(player.getUUID(), action);

        if (action == FlightAction.NONE) {
            return;
        }

        player.resetFallDistance();

        ServerConfig config = Configs.getEffectiveServer();
        double swimFactor = player.isInWater() ? config.speed.swimModifier : 1.0;

        if (action == FlightAction.ELYTRA_BOOST) {
            Vec3 look = player.getLookAngle();
            Vec3 target = look.scale(config.features.elytraBoost * swimFactor);
            player.setDeltaMovement(player.getDeltaMovement().lerp(target, 0.15));
        } else {
            Vec3 current = player.getDeltaMovement();
            double targetVy = switch (action) {
                case UP -> config.speed.vertical * swimFactor;
                case HOVER -> 0.0;
                case DOWN -> config.speed.hoverDescend * swimFactor;
                default -> current.y;
            };
            double vy = approach(current.y, targetVy, config.speed.acceleration);

            double forwardInput = (input.forward() ? 1.0 : 0.0) - (input.backward() ? 1.0 : 0.0);
            double strafeInput = (input.left() ? 1.0 : 0.0) - (input.right() ? 1.0 : 0.0);
            double vx = current.x;
            double vz = current.z;

            if (forwardInput != 0.0 || strafeInput != 0.0) {
                Vec3 inputVec = new Vec3(strafeInput, 0.0, forwardInput);
                if (inputVec.lengthSqr() > 1.0) {
                    inputVec = inputVec.normalize();
                }
                double horizSpeed = config.speed.horizontal * swimFactor;
                Vec3 rotated = inputVec.scale(horizSpeed).yRot(-player.getYRot() * Mth.DEG_TO_RAD);
                vx += rotated.x;
                vz += rotated.z;
            }

            player.setDeltaMovement(vx, vy, vz);
        }

        if (player.level().isClientSide()) {
            JetpackItem.spawnThrusterParticles(player);
        }
    }

    public static FlightAction getCurrentAction(Player player) {
        if (player instanceof ServerPlayer) {
            return SERVER_ACTIONS.getOrDefault(player.getUUID(), FlightAction.NONE);
        }
        return CLIENT_ACTIONS.getOrDefault(player.getUUID(), FlightAction.NONE);
    }

    public static boolean isJetpackActive(Player player) {
        Map<UUID, JetpackInputState> map = player instanceof ServerPlayer ? SERVER_INPUTS : CLIENT_INPUTS;
        JetpackInputState state = map.get(player.getUUID());
        return state != null && state.active();
    }

    public static boolean isHoverActive(Player player) {
        Map<UUID, JetpackInputState> map = player instanceof ServerPlayer ? SERVER_INPUTS : CLIENT_INPUTS;
        JetpackInputState state = map.get(player.getUUID());
        return state != null && state.hover();
    }

    public static boolean isActivelyUsingJetpack(ServerPlayer player) {
        return getCurrentAction(player) != FlightAction.NONE;
    }

    private static void tickServerPlayer(ServerPlayer player) {
        JetpackInputState input = SERVER_INPUTS.get(player.getUUID());
        FlightAction action = resolveAction(player, input);
        SERVER_ACTIONS.put(player.getUUID(), action);

        if (action != FlightAction.NONE) {
            player.resetFallDistance();
            boolean hovering = action == FlightAction.HOVER || action == FlightAction.DOWN;
            JetpackItem.consumeAir(player, hovering);
        }
    }

    private static FlightAction resolveAction(Player player, @Nullable JetpackInputState input) {
        if (input == null || !input.active() || !canUseJetpack(player)) {
            return FlightAction.NONE;
        }

        if (player.isFallFlying()) {
            return input.ascend() ? FlightAction.ELYTRA_BOOST : FlightAction.NONE;
        }

        ServerConfig config = Configs.getEffectiveServer();
        if (input.ascend() && isWithinHeightLimit(player, config.getHeightAboveGroundLimit())) {
            return FlightAction.UP;
        }

        if (input.hover() && !player.onGround()) {
            return input.descend() ? FlightAction.DOWN : FlightAction.HOVER;
        }

        return FlightAction.NONE;
    }

    private static boolean canUseJetpack(Player player) {
        return !player.isSpectator()
                && !player.getAbilities().flying
                && !player.isPassenger()
                && !JetpackItem.getEquippedJetpack(player).isEmpty()
                && JetpackItem.hasAir(player);
    }

    private static boolean isWithinHeightLimit(Player player, @Nullable Integer limit) {
        if (limit == null) {
            return true;
        }
        Level level = player.level();
        BlockPos start = player.blockPosition();
        int minY = level.getMinY();
        for (int dy = 0; dy <= limit; dy++) {
            int y = start.getY() - dy;
            if (y < minY) {
                return false;
            }
            BlockPos checkPos = new BlockPos(start.getX(), y, start.getZ());
            if (!level.getBlockState(checkPos).isAir()) {
                return true;
            }
        }
        return false;
    }

    private static double approach(double current, double target, double step) {
        if (current < target) {
            return Math.min(current + step, target);
        }
        if (current > target) {
            return Math.max(current - step, target);
        }
        return target;
    }
}
