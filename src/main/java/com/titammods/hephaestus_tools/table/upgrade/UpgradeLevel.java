package com.titammods.hephaestus_tools.table.upgrade;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record UpgradeLevel(boolean scaling, List<UpgradeCost> items) {

    private static final Codec<UpgradeLevel> OBJECT_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.BOOL.optionalFieldOf("scaling", false).forGetter(UpgradeLevel::scaling),
                    UpgradeCost.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(UpgradeLevel::items)
            ).apply(instance, UpgradeLevel::new));

    public static final Codec<UpgradeLevel> CODEC = Codec.either(UpgradeCost.CODEC.listOf(), OBJECT_CODEC).xmap(
            either -> either.map(items -> new UpgradeLevel(false, items), level -> level),
            level -> level.scaling() ? Either.right(level) : Either.left(level.items()));

    public UpgradeLevel {
        items = List.copyOf(items);
    }

    public static UpgradeLevel items(UpgradeCost... items) {
        return new UpgradeLevel(false, List.of(items));
    }

    public static UpgradeLevel scalingWith(UpgradeCost... items) {
        return new UpgradeLevel(true, List.of(items));
    }
}
