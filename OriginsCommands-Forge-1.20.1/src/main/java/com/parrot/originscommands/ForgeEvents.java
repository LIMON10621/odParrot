package com.parrot.originscommands;

import io.github.edwinmindcraft.origins.api.capabilities.IOriginContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ForgeEvents {
    private static final Map<UUID, Map<String, PendingCommand>> PENDING = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<ResourceLocation, ResourceLocation>> ORIGIN_SNAPSHOTS =
            new ConcurrentHashMap<>();
    private ForgeEvents() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.register(ForgeEvents.class);
    }

    public static void onOriginSelected(ServerPlayer player, String originId) {
        if (!ConfigManager.enabled()) return;
        PENDING.computeIfAbsent(player.getUUID(), id -> new ConcurrentHashMap<>())
                .put(originId, new PendingCommand(ConfigManager.delaySeconds()));
        OriginsCommands.LOGGER.info("Origin {} selected by {}; timer started.",
                originId, player.getGameProfile().getName());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID playerId = event.getEntity().getUUID();
        PENDING.remove(playerId);
        ORIGIN_SNAPSHOTS.remove(playerId);
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        IOriginContainer.get(event.getEntity()).ifPresent(container ->
                ORIGIN_SNAPSHOTS.put(event.getEntity().getUUID(), getOrigins(container)));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;

        IOriginContainer.get(player).ifPresent(container -> {
            UUID playerId = player.getUUID();
            Map<ResourceLocation, ResourceLocation> currentOrigins = getOrigins(container);
            Map<ResourceLocation, ResourceLocation> previousOrigins =
                    ORIGIN_SNAPSHOTS.put(playerId, currentOrigins);
            if (previousOrigins == null) return;

            currentOrigins.forEach((layerId, originId) -> {
                if (!Objects.equals(previousOrigins.get(layerId), originId)) {
                    onOriginSelected(player, originId.toString());
                }
            });
        });
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        PENDING.forEach((playerId, pendingCommands) -> {
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            pendingCommands.forEach((originId, pending) -> {
                if (--pending.ticksRemaining > 0) return;
                if (player != null) executeConfiguredCommands(server, player, originId);
                pendingCommands.remove(originId, pending);
            });
            if (pendingCommands.isEmpty()) PENDING.remove(playerId, pendingCommands);
        });
    }

    private static Map<ResourceLocation, ResourceLocation> getOrigins(IOriginContainer container) {
        Map<ResourceLocation, ResourceLocation> origins = new HashMap<>();
        container.getOrigins().forEach((layer, origin) ->
                origins.put(layer.location(), origin.location()));
        return origins;
    }

    private static void executeConfiguredCommands(MinecraftServer server, ServerPlayer player, String originId) {
        var entry = ConfigManager.commandsFor(originId);
        if (entry == null || !entry.has("commands") || !entry.get("commands").isJsonArray()) return;

        for (var element : entry.getAsJsonArray("commands")) {
            if (!element.isJsonPrimitive()) continue;
            String command = element.getAsString()
                    .replace("{player}", player.getGameProfile().getName())
                    .replace("{uuid}", player.getUUID().toString())
                    .replace("{origin}", originId);
            if (command.startsWith("/")) command = command.substring(1);
            try {
                server.getCommands().performPrefixedCommand(
                    server.createCommandSourceStack().withPermission(4), command);
            } catch (Exception e) {
                OriginsCommands.LOGGER.error("Command failed: " + command, e);
            }
        }
    }

    private static final class PendingCommand {
        private int ticksRemaining;
        private PendingCommand(int delaySeconds) {
            this.ticksRemaining = delaySeconds * 20;
        }
    }
}
