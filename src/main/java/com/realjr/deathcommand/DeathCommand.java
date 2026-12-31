package com.realjr.deathcommand;

import com.google.gson.Gson;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import java.nio.file.Files;
import java.nio.file.Path;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.*;

public class DeathCommand implements ClientModInitializer {
    private static final Gson GSON = new Gson();
    private final Path path = FabricLoader.getInstance().getConfigDir().resolve("deathcommand.json");
    private Config config = new Config();
    private boolean wasDead;
    static class Config { boolean enabled = false; String command = "sethome death"; }
    private void save() {
        try { Files.createDirectories(path.getParent()); Files.writeString(path, GSON.toJson(config)); }
        catch (Exception e) { throw new IllegalStateException("Could not save DeathCommand configuration", e); }
    }
    @Override public void onInitializeClient() {
        try { if (Files.exists(path)) { Config loaded = GSON.fromJson(Files.readString(path), Config.class); if (loaded != null && loaded.command != null) config = loaded; } }
        catch (Exception e) { System.err.println("DeathCommand: could not load config: " + e); }
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(literal("deathcmd")
            .then(literal("set").then(argument("command", StringArgumentType.greedyString()).executes(ctx -> {
                String cmd = StringArgumentType.getString(ctx, "command").strip();
                if (cmd.startsWith("/")) cmd = cmd.substring(1).strip();
                if (cmd.isBlank() || cmd.contains("\n") || cmd.contains("\r")) { ctx.getSource().sendError(Text.literal("Enter one valid command.")); return 0; }
                config.command = cmd; save(); ctx.getSource().sendFeedback(Text.literal("Death command: /" + cmd)); return 1;
            })))
            .then(literal("enable").executes(ctx -> { config.enabled = true; save(); ctx.getSource().sendFeedback(Text.literal("DeathCommand enabled")); return 1; }))
            .then(literal("disable").executes(ctx -> { config.enabled = false; save(); ctx.getSource().sendFeedback(Text.literal("DeathCommand disabled")); return 1; }))
            .then(literal("status").executes(ctx -> { ctx.getSource().sendFeedback(Text.literal("DeathCommand: " + (config.enabled ? "enabled" : "disabled") + " | /" + config.command)); return 1; }))));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> wasDead = false);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getNetworkHandler() == null) { wasDead = false; return; }
            boolean dead = client.player.isDead() || client.player.getHealth() <= 0;
            if (dead && !wasDead && config.enabled && !config.command.isBlank()) {
                wasDead = true;
                client.getNetworkHandler().sendChatCommand(config.command);
            }
            wasDead = dead;
        });
    }
}
