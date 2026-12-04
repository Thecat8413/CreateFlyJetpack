package com.possible_triangle.create_jetpack.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.possible_triangle.create_jetpack.CJConstants;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;

public final class Configs {

    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static ServerConfig SERVER = new ServerConfig();
    public static volatile @Nullable ServerConfig SYNCED_SERVER = null;
    public static ClientConfig CLIENT = new ClientConfig();

    private Configs() {
    }

    public static ServerConfig getEffectiveServer() {
        ServerConfig synced = SYNCED_SERVER;
        return synced != null ? synced : SERVER;
    }

    public static void loadServer() {
        SERVER = loadOrCreate("create_jetpack-server.json", ServerConfig.class, ServerConfig::new, ServerConfig::sanitize);
    }

    public static void loadClient() {
        CLIENT = loadOrCreate("create_jetpack-client.json", ClientConfig.class, ClientConfig::new, ClientConfig::sanitize);
    }

    private static <T> T loadOrCreate(
            String fileName,
            Class<T> type,
            Supplier<T> defaultSupplier,
            Consumer<T> sanitizer
    ) {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(fileName);
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                T loaded = GSON.fromJson(reader, type);
                if (loaded != null) {
                    sanitizer.accept(loaded);
                    return loaded;
                }
            } catch (IOException | JsonParseException e) {
                CJConstants.LOGGER.error("Failed to read config {}, using defaults", path, e);
            }
        }

        T defaults = defaultSupplier.get();
        sanitizer.accept(defaults);
        save(path, defaults);
        return defaults;
    }

    private static <T> void save(Path path, T config) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            CJConstants.LOGGER.error("Failed to write config {}", path, e);
        }
    }
}
