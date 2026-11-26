package com.niveleslocos;

import com.google.gson.Gson;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Guarda los datos de cada jugador en la carpeta del mundo (niveles_locos/UUID.json). */
public final class DataStore {
    private DataStore() {}

    private static final Gson GSON = new Gson();
    private static final Map<UUID, PlayerData> DATA = new HashMap<>();

    private static Path dir(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("niveles_locos");
    }

    public static PlayerData load(MinecraftServer server, UUID id) {
        PlayerData d = null;
        try {
            Path f = dir(server).resolve(id + ".json");
            if (Files.exists(f)) {
                d = GSON.fromJson(Files.readString(f), PlayerData.class);
            }
        } catch (Exception e) {
            NivelesMod.LOGGER.error("No se pudo leer los datos de {}", id, e);
        }
        PlayerData fixed = new PlayerData();
        if (d != null && d.v != null) {
            System.arraycopy(d.v, 0, fixed.v, 0, Math.min(d.v.length, fixed.v.length));
        }
        DATA.put(id, fixed);
        return fixed;
    }

    public static PlayerData get(ServerPlayer p) {
        PlayerData d = DATA.get(p.getUUID());
        if (d == null) {
            d = load(p.getServer(), p.getUUID());
        }
        return d;
    }

    public static void save(MinecraftServer server, UUID id) {
        PlayerData d = DATA.get(id);
        if (d == null) return;
        try {
            Path folder = dir(server);
            Files.createDirectories(folder);
            Files.writeString(folder.resolve(id + ".json"), GSON.toJson(d));
        } catch (Exception e) {
            NivelesMod.LOGGER.error("No se pudo guardar los datos de {}", id, e);
        }
    }

    public static void saveAll(MinecraftServer server) {
        for (UUID id : new java.util.ArrayList<>(DATA.keySet())) {
            save(server, id);
        }
    }

    public static void remove(UUID id) {
        DATA.remove(id);
    }
}
