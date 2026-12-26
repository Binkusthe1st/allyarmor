package dev.allyarmor;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public class AllyArmor implements ClientModInitializer {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("allyarmor.txt");
    private static final Set<String> ALLIES = new TreeSet<>();
    public static boolean enabled = true;

    public static boolean isAlly(String name) {
        return ALLIES.contains(name.toLowerCase(Locale.ROOT));
    }

    @Override
    public void onInitializeClient() {
        load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            dispatcher.register(ClientCommands.literal("allyadd")
                .then(ClientCommands.argument("username", StringArgumentType.word()).executes(c -> {
                    String name = StringArgumentType.getString(c, "username");
                    ALLIES.add(name.toLowerCase(Locale.ROOT));
                    save(c.getSource());
                    return say(c.getSource(), name + " is now an ally (blue)");
                })));
            dispatcher.register(ClientCommands.literal("allyremove")
                .then(ClientCommands.argument("username", StringArgumentType.word()).executes(c -> {
                    String name = StringArgumentType.getString(c, "username");
                    boolean removed = ALLIES.remove(name.toLowerCase(Locale.ROOT));
                    save(c.getSource());
                    return say(c.getSource(), removed ? name + " removed (red)" : name + " wasn't on your list");
                })));
            dispatcher.register(ClientCommands.literal("allylist").executes(c ->
                say(c.getSource(), ALLIES.isEmpty() ? "No allies yet" : "Allies: " + String.join(", ", ALLIES))));
            dispatcher.register(ClientCommands.literal("allyclear").executes(c -> {
                ALLIES.clear();
                save(c.getSource());
                return say(c.getSource(), "Ally list cleared");
            }));
            dispatcher.register(ClientCommands.literal("allytoggle").executes(c -> {
                enabled = !enabled;
                return say(c.getSource(), enabled ? "Team armor ON" : "Team armor OFF");
            }));
        });
    }

    private static int say(FabricClientCommandSource source, String text) {
        source.sendFeedback(Component.literal("[Ally] " + text));
        return 1;
    }

    private static void load() {
        try {
            if (Files.exists(FILE)) {
                for (String line : Files.readAllLines(FILE)) {
                    if (!line.isBlank()) ALLIES.add(line.trim().toLowerCase(Locale.ROOT));
                }
            }
        } catch (IOException e) {
            System.err.println("[allyarmor] couldn't read ally list: " + e);
        }
    }

    private static void save(FabricClientCommandSource source) {
        try {
            Files.write(FILE, ALLIES);
        } catch (IOException e) {
            say(source, "Couldn't save the list: " + e.getMessage());
        }
    }
}
