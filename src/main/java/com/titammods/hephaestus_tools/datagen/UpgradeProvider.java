package com.titammods.hephaestus_tools.datagen;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeDefinition;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeManager;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class UpgradeProvider extends JsonProvider {

    private final Supplier<Map<Identifier, UpgradeDefinition>> entries;
    private final List<String> requiredMods;

    public UpgradeProvider(PackOutput output, String modId, String name, Supplier<Map<Identifier, UpgradeDefinition>> entries,
                           List<String> requiredMods) {
        super(output, modId, name);
        this.entries = entries;
        this.requiredMods = requiredMods;
    }

    @Override
    protected void gather() {
        List<JsonObject> conditions = requiredMods.stream().map(DataJson::modLoaded).toList();
        for (Map.Entry<Identifier, UpgradeDefinition> entry : entries.get().entrySet()) {
            JsonObject json = UpgradeDefinition.CODEC.encodeStart(JsonOps.INSTANCE, entry.getValue())
                    .getOrThrow(message -> new IllegalStateException(entry.getKey() + ": " + message)).getAsJsonObject();
            data(UpgradeManager.FOLDER, entry.getKey(), conditions.isEmpty() ? json : DataJson.withConditions(json, conditions));
        }
    }
}
