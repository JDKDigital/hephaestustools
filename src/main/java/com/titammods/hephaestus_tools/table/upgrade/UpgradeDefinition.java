package com.titammods.hephaestus_tools.table.upgrade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.materials.DefinitionId;
import com.titammods.hephaestus_tools.table.ToolRole;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

public record UpgradeDefinition(boolean enabled, Set<ToolRole> roles, int maxLevel, Optional<UpgradeScaling> scaling,
                                Map<Integer, UpgradeLevel> levels, List<Identifier> incompatible) {

    public static final int MAX_COSTS = 4;
    private static final int LEVEL_LIMIT = 255;

    private static final Codec<ToolRole> ROLE_CODEC = Codec.STRING.comapFlatMap(UpgradeDefinition::parseRole,
            role -> role.name().toLowerCase(Locale.ROOT));

    private static final Codec<Integer> LEVEL_KEY_CODEC = Codec.STRING.comapFlatMap(UpgradeDefinition::parseLevel, String::valueOf);

    public static final Codec<UpgradeDefinition> CODEC = RecordCodecBuilder.<UpgradeDefinition>create(instance ->
            instance.group(
                    Codec.BOOL.optionalFieldOf("enabled", true).forGetter(UpgradeDefinition::enabled),
                    ROLE_CODEC.listOf().optionalFieldOf("roles", List.of()).forGetter(definition -> List.copyOf(definition.roles)),
                    Codec.intRange(1, LEVEL_LIMIT).optionalFieldOf("max_level").forGetter(UpgradeDefinition::declaredMaxLevel),
                    UpgradeScaling.CODEC.optionalFieldOf("scaling").forGetter(UpgradeDefinition::scaling),
                    Codec.unboundedMap(LEVEL_KEY_CODEC, UpgradeLevel.CODEC).optionalFieldOf("levels", Map.of()).forGetter(UpgradeDefinition::levels),
                    DefinitionId.CODEC.listOf().optionalFieldOf("incompatible", List.of()).forGetter(UpgradeDefinition::incompatible)
            ).apply(instance, UpgradeDefinition::create)).validate(UpgradeDefinition::check);

    public UpgradeDefinition {
        EnumSet<ToolRole> ordered = EnumSet.noneOf(ToolRole.class);
        ordered.addAll(roles);
        roles = Collections.unmodifiableSet(ordered);
        levels = Collections.unmodifiableMap(new TreeMap<>(levels));
        incompatible = List.copyOf(incompatible);
    }

    private static UpgradeDefinition create(boolean enabled, Collection<ToolRole> roles, Optional<Integer> maxLevel,
                                            Optional<UpgradeScaling> scaling, Map<Integer, UpgradeLevel> levels, List<Identifier> incompatible) {
        return new UpgradeDefinition(enabled, Set.copyOf(roles), maxLevel.orElseGet(() -> lastLevel(levels)), scaling, levels, incompatible);
    }

    public static UpgradeDefinition scaling(Set<ToolRole> roles, int maxLevel, Item item, int base) {
        return new UpgradeDefinition(true, roles, maxLevel,
                Optional.of(new UpgradeScaling(UpgradeCost.of(item, base), UpgradeScaling.DEFAULT_MULTIPLIER)), Map.of(), List.of());
    }

    public UpgradeDefinition withLevels(Map<Integer, UpgradeLevel> overrides) {
        return new UpgradeDefinition(enabled, roles, maxLevel, scaling, overrides, incompatible);
    }

    public UpgradeDefinition withIncompatible(List<Identifier> ids) {
        return new UpgradeDefinition(enabled, roles, maxLevel, scaling, levels, ids);
    }

    public List<UpgradeCost> costs(int level) {
        if (level < 1 || level > maxLevel) return List.of();
        UpgradeLevel override = levels.get(level);
        if (override == null) return scaling.map(value -> List.of(value.at(level))).orElse(List.of());
        if (!override.scaling() || scaling.isEmpty()) return override.items();
        List<UpgradeCost> out = new ArrayList<>(override.items().size() + 1);
        out.add(scaling.get().at(level));
        out.addAll(override.items());
        return out;
    }

    private Optional<Integer> declaredMaxLevel() {
        return maxLevel < 1 || scaling.isEmpty() && maxLevel == lastLevel(levels) ? Optional.empty() : Optional.of(maxLevel);
    }

    private static int lastLevel(Map<Integer, UpgradeLevel> levels) {
        return levels.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    private static DataResult<UpgradeDefinition> check(UpgradeDefinition definition) {
        return definition.problem().<DataResult<UpgradeDefinition>>map(message -> DataResult.error(() -> message))
                .orElseGet(() -> DataResult.success(definition));
    }

    private Optional<String> problem() {
        if (!enabled) return Optional.empty();
        if (roles.isEmpty()) return Optional.of("\"roles\" cannot be empty");
        if (maxLevel < 1) return Optional.of("\"max_level\" or \"levels\" is required");
        for (Map.Entry<Integer, UpgradeLevel> entry : levels.entrySet()) {
            if (entry.getKey() > maxLevel) return Optional.of("level " + entry.getKey() + " is above max_level " + maxLevel);
            if (entry.getValue().scaling() && scaling.isEmpty())
                return Optional.of("level " + entry.getKey() + " uses scaling, but the upgrade has no \"scaling\"");
        }
        for (int level = 1; level <= maxLevel; level++) {
            List<UpgradeCost> costs = costs(level);
            if (costs.isEmpty()) return Optional.of("level " + level + " has no cost");
            if (costs.size() > MAX_COSTS) return Optional.of("level " + level + " has more than " + MAX_COSTS + " different costs");
            for (int i = 0; i < costs.size(); i++)
                for (int j = i + 1; j < costs.size(); j++)
                    if (costs.get(i).sameSource(costs.get(j))) return Optional.of("level " + level + " repeats the same item or tag");
        }
        return Optional.empty();
    }

    private static DataResult<ToolRole> parseRole(String name) {
        for (ToolRole role : ToolRole.values())
            if (role.name().toLowerCase(Locale.ROOT).equals(name)) return DataResult.success(role);
        return DataResult.error(() -> "Unknown role: " + name);
    }

    private static DataResult<Integer> parseLevel(String key) {
        try {
            int level = Integer.parseInt(key);
            if (level >= 1 && level <= LEVEL_LIMIT) return DataResult.success(level);
        } catch (NumberFormatException ignored) {
        }
        return DataResult.error(() -> "Not a valid level: " + key);
    }
}
