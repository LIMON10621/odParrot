package com.parrot.originscommands;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ForgeEvents {
    private static final Map<UUID, PendingCommand> PENDING = new ConcurrentHashMap<>();
    private ForgeEvents() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.register(ForgeEvents.class);
    }

    // Origins compatibility adapter must call this after the player selects an Origin.
    public static void onOriginSelected(ServerPlayer player, String originId) {
        if (!ConfigManager.enabled()) return;
        PENDING.put(player.getUUID(), new PendingCommand(originId, ConfigManager.delaySeconds()));
        OriginsCommands.LOGGER.info("Origin {} selected by {}; timer started.",
                originId, player.getGameProfile().getName());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        PENDING.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        PENDING.entrySet().removeIf(entry -> {
            PendingCommand pending = entry.getValue();
            if (--pending.ticksRemaining > 0) return false;
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player != null) executeConfiguredCommands(server, player, pending.originId);
            return true;
        });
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
        private final String originId;
        private int ticksRemaining;
        private PendingCommand(String originId, int delaySeconds) {
            this.originId = originId;
            this.ticksRemaining = delaySeconds * 20;
        }
    }
}
