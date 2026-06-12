package com.heavenage.minions.configs;

import com.google.gson.Gson;
import com.heavenage.minions.api.MinionConfig;
import com.heavenage.minions.api.MinionEvolutionConfig;
import com.heavenage.minions.api.MinionTierConfig;
import com.heavenage.minions.configs.dto.MinionConfigDto;
import com.heavenage.minions.configs.dto.MinionEvolutionConfigDto;
import com.heavenage.minions.configs.dto.MinionTierConfigDto;
import com.heavenage.minions.configs.dto.MinionsFileDto;
import com.heavenage.minions.services.MinionRegistry;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.asset.AssetModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class MinionConfigAssetLoader {
    private final Gson gson = new Gson();

    public void loadFromAssetPack(
            String assetPackName,
            String relativePath,
            MinionRegistry registry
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
                    .log("Minions config not found: " + assetPackName + "/" + relativePath);
            return;
        }

        loadFile(path, registry);
    }

    private void loadFile(Path path, MinionRegistry registry) {
        try {
            String json = Files.readString(path);
            MinionsFileDto fileDto = gson.fromJson(json, MinionsFileDto.class);

            if (fileDto == null || fileDto.minions == null) {
                return;
            }

            int loaded = 0;

            for (MinionConfigDto dto : fileDto.minions) {
                MinionConfig config = fromDto(dto);

                if (config == null) {
                    continue;
                }

                registry.register(config);
                loaded++;
            }

            HytaleLogger.getLogger()
                    .atInfo()
                    .log("Loaded minions: " + loaded);
        } catch (IOException e) {
            HytaleLogger.getLogger()
                    .atSevere()
                    .withCause(e)
                    .log("Failed to load minions config: " + path);
        }
    }

    private MinionConfig fromDto(MinionConfigDto dto) {
        if (dto == null || dto.id == null || dto.id.isBlank()) {
            return null;
        }

        ArrayList<MinionTierConfig> tiers = new ArrayList<>();

        if (dto.tiers != null) {
            for (MinionTierConfigDto tierDto : dto.tiers) {
                if (tierDto.tier <= 0
                        || tierDto.intervalSeconds <= 0
                        || tierDto.amountPerCycle <= 0
                        || tierDto.maxStorage <= 0) {
                    continue;
                }

                tiers.add(new MinionTierConfig(
                        tierDto.tier,
                        tierDto.intervalSeconds,
                        tierDto.amountPerCycle,
                        tierDto.maxStorage,
                        tierDto.upgradeCostResourceId,
                        tierDto.upgradeCostAmount
                ));
            }
        }

        ArrayList<MinionEvolutionConfig> evolutions = new ArrayList<>();

        if (dto.evolutions != null) {
            for (MinionEvolutionConfigDto evolutionDto : dto.evolutions) {
                MinionEvolutionConfig evolution = fromEvolutionDto(evolutionDto);

                if (evolution == null) {
                    continue;
                }

                evolutions.add(evolution);
            }
        }

        return new MinionConfig(
                dto.id,
                dto.displayName,
                dto.resourceId,
                dto.roleId,
                dto.itemId,
                dto.evolutionUnlockTier,
                evolutions,
                tiers
        );
    }

    private MinionEvolutionConfig fromEvolutionDto(MinionEvolutionConfigDto dto) {
        if (dto == null || dto.id == null || dto.id.isBlank()) {
            return null;
        }

        if (dto.outputResourceId == null || dto.outputResourceId.isBlank()) {
            HytaleLogger.getLogger()
                    .atWarning()
                    .log("Skipped minion evolution '" + dto.id + "': outputResourceId is empty");
            return null;
        }

        return new MinionEvolutionConfig(
                dto.id,
                dto.displayName,
                dto.description,
                dto.outputResourceId,
                dto.intervalMultiplier,
                dto.amountPerCycleMultiplier,
                dto.storageMultiplier
        );
    }
}