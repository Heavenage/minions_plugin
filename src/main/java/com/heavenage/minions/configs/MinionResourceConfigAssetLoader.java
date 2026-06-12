package com.heavenage.minions.configs;

import com.google.gson.Gson;
import com.heavenage.minions.api.MinionResourceConfig;
import com.heavenage.minions.configs.dto.MinionResourceConfigDto;
import com.heavenage.minions.configs.dto.MinionResourcesFileDto;
import com.heavenage.minions.services.MinionResourceRegistry;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.asset.AssetModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MinionResourceConfigAssetLoader {
    private final Gson gson = new Gson();

    public void loadFromAssetPack(
            String assetPackName,
            String relativePath,
            MinionResourceRegistry registry
    ) {
        Path path = AssetModule.get()
                .getAssetPacks()
                .stream()
                .filter(pack -> pack.getName().equals(assetPackName))
                .findFirst()
                .map(pack -> pack.getRoot().resolve(relativePath))
                .orElse(null);

        if (path == null || !Files.exists(path)) {
            HytaleLogger.getLogger()
                    .atWarning()
                    .log("Minion resources config not found: " + assetPackName + "/" + relativePath);
            return;
        }

        loadFile(path, registry);
    }

    private void loadFile(
            Path path,
            MinionResourceRegistry registry
    ) {
        try {
            String json = Files.readString(path);
            MinionResourcesFileDto fileDto = gson.fromJson(
                    json,
                    MinionResourcesFileDto.class
            );

            if (fileDto == null || fileDto.resources == null) {
                return;
            }

            int loaded = 0;

            for (MinionResourceConfigDto dto : fileDto.resources) {
                MinionResourceConfig config = fromDto(dto);

                if (config == null) {
                    continue;
                }

                registry.register(config);
                loaded++;
            }

            HytaleLogger.getLogger()
                    .atInfo()
                    .log("Loaded minion resources: " + loaded);
        } catch (IOException e) {
            HytaleLogger.getLogger()
                    .atSevere()
                    .withCause(e)
                    .log("Failed to load minion resources config: " + path);
        }
    }

    private MinionResourceConfig fromDto(MinionResourceConfigDto dto) {
        if (dto == null || dto.id == null || dto.id.isBlank()) {
            return null;
        }

        if (dto.itemId == null || dto.itemId.isBlank()) {
            HytaleLogger.getLogger()
                    .atWarning()
                    .log("Skipped minion resource '" + dto.id + "': itemId is empty");
            return null;
        }

        return new MinionResourceConfig(
                dto.id,
                dto.itemId,
                dto.displayNameKey
        );
    }
}