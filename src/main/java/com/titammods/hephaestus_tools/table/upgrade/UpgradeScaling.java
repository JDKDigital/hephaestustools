package com.titammods.hephaestus_tools.table.upgrade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.Optional;

public record UpgradeScaling(UpgradeCost base, double multiplier) {

    public static final double DEFAULT_MULTIPLIER = 2.0;
    private static final double ROUNDING = 1.0e-6;

    public static final Codec<UpgradeScaling> CODEC = RecordCodecBuilder.<UpgradeScaling>create(instance ->
            instance.group(
                    UpgradeCost.ITEM_CODEC.optionalFieldOf("item").forGetter(scaling -> scaling.base.item()),
                    TagKey.codec(Registries.ITEM).optionalFieldOf("tag").forGetter(scaling -> scaling.base.tag()),
                    Codec.intRange(1, Integer.MAX_VALUE).fieldOf("base").forGetter(scaling -> scaling.base.count()),
                    Codec.DOUBLE.optionalFieldOf("multiplier").forGetter(scaling -> Optional.of(scaling.multiplier))
            ).apply(instance, UpgradeScaling::create)).validate(UpgradeScaling::check);

    private static UpgradeScaling create(Optional<Item> item, Optional<TagKey<Item>> tag, int base, Optional<Double> multiplier) {
        return new UpgradeScaling(new UpgradeCost(item, tag, base), multiplier.orElse(DEFAULT_MULTIPLIER));
    }

    private static DataResult<UpgradeScaling> check(UpgradeScaling scaling) {
        if (!(scaling.multiplier > 0.0) || Double.isInfinite(scaling.multiplier))
            return DataResult.error(() -> "\"multiplier\" must be greater than 0");
        return UpgradeCost.checkSource(scaling.base).map(cost -> scaling);
    }

    public UpgradeCost at(int level) {
        double amount = Math.ceil(base.count() * Math.pow(multiplier, level - 1) - ROUNDING);
        return base.withCount((int) Math.max(1.0, Math.min(Integer.MAX_VALUE, amount)));
    }
}
