package com.heavenage.minions.configs;

import com.google.gson.Gson;
import com.heavenage.minions.api.MinionModuleConfig;
import com.heavenage.minions.api.MinionModuleType;
import com.heavenage.minions.configs.dto.MinionModuleConfigDto;
import com.heavenage.minions.configs.dto.MinionModulesFileDto;
import com.heavenage.minions.services.MinionModuleRegistry;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.asset.AssetModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class MinionModuleConfigAssetLoader {
    private final Gson gson = new Gson();

    public void loadFromAssetPack(
            String assetPackName,
            String relativePath,
            MinionModuleRegistry registry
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
                    .log("Minion modules config not found: " + assetPackName + "/" + relativePath);
            return;
        }

        loadFile(path, registry);
    }

    private void loadFile(Path path, MinionModuleRegistry registry) {
        try {
            String json = Files.readString(path);
            MinionModulesFileDto fileDto = gson.fromJson(json, MinionModulesFileDto.class);

            if (fileDto == null || fileDto.modules == null) {
                return;
            }

            int loaded = 0;

            for (MinionModuleConfigDto dto : fileDto.modules) {
                MinionModuleConfig config = fromDto(dto);

                if (config == null) {
                    continue;
                }

                registry.register(config);
                loaded++;
            }

            HytaleLogger.getLogger()
                    .atInfo()
                    .log("Loaded minion modules: " + loaded);
        } catch (IOException e) {
            HytaleLogger.getLogger()
                    .atSevere()
                    .withCause(e)
                    .log("Failed to load minion modules config: " + path);
        }
    }

    private MinionModuleConfig fromDto(MinionModuleConfigDto dto) {
        if (dto == null || dto.id == null || dto.id.isBlank()) {
            return null;
        }

        MinionModuleType type = parseType(dto.type);

        if (type == null) {
            HytaleLogger.getLogger()
                    .atWarning()
                    .log("Skipped minion module '" + dto.id + "': invalid type '" + dto.type + "'");
            return null;
        }

        if (dto.itemId == null || dto.itemId.isBlank()) {
            HytaleLogger.getLogger()
                    .atWarning()
                    .log("Skipped minion module '" + dto.id + "': itemId is empty");
            return null;
        }

        if (type == MinionModuleType.Output
                && (dto.outputResourceId == null || dto.outputResourceId.isBlank())) {
            HytaleLogger.getLogger()
                    .atWarning()
                    .log("Skipped output minion module '" + dto.id + "': outputResourceId is empty");
            return null;
        }

        return new MinionModuleConfig(
                dto.id,
                dto.displayName,
                dto.description,
                type,
                dto.itemId,
                toAllowedSet(dto.allowedMinionIds),
                toAllowedSet(dto.allowedEvolutionIds),
                dto.speedMultiplier,
                dto.storageMultiplier,
                dto.outputResourceId,
                dto.intervalMultiplier,
                dto.amountPerCycleOverride
        );
    }

    private MinionModuleType parseType(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        for (MinionModuleType type : MinionModuleType.values()) {
            if (type.name().equalsIgnoreCase(value.trim())) {
                return type;
            }
        }

        return null;
    }

    private Set<String> toAllowedSet(Iterable<String> values) {
        if (values == null) {
            return Set.of("*");
        }

        Set<String> result = new HashSet<>();

        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }

            result.add(value.trim().toLowerCase());
        }

        if (result.isEmpty()) {
            result.add("*");
        }

        return result;
    }
}