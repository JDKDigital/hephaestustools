package com.titammods.hephaestus_tools.table.upgrade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.api.item.IModifiable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record UpgradeCost(Optional<Item> item, Optional<TagKey<Item>> tag, int count) {

    private static final long CYCLE_MS = 1000L;

    public static final Codec<Item> ITEM_CODEC = Identifier.CODEC.comapFlatMap(
            id -> BuiltInRegistries.ITEM.containsKey(id) && BuiltInRegistries.ITEM.getValue(id) != Items.AIR
                    ? DataResult.success(BuiltInRegistries.ITEM.getValue(id))
                    : DataResult.error(() -> "Unknown item: " + id),
            BuiltInRegistries.ITEM::getKey);

    public static final Codec<UpgradeCost> CODEC = RecordCodecBuilder.<UpgradeCost>create(instance ->
            instance.group(
                    ITEM_CODEC.optionalFieldOf("item").forGetter(UpgradeCost::item),
                    TagKey.codec(Registries.ITEM).optionalFieldOf("tag").forGetter(UpgradeCost::tag),
                    Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("count", 1).forGetter(UpgradeCost::count)
            ).apply(instance, UpgradeCost::new)).validate(UpgradeCost::checkSource);

    public static UpgradeCost of(Item item, int count) {
        return new UpgradeCost(Optional.of(item), Optional.empty(), count);
    }

    public static UpgradeCost of(Item item) {
        return of(item, 1);
    }

    public static UpgradeCost of(TagKey<Item> tag, int count) {
        return new UpgradeCost(Optional.empty(), Optional.of(tag), count);
    }

    static DataResult<UpgradeCost> checkSource(UpgradeCost cost) {
        return cost.item.isPresent() == cost.tag.isPresent()
                ? DataResult.error(() -> "A cost needs exactly one of \"item\" or \"tag\"")
                : DataResult.success(cost);
    }

    public UpgradeCost withCount(int amount) {
        return new UpgradeCost(item, tag, amount);
    }

    public boolean sameSource(UpgradeCost other) {
        return item.equals(other.item) && tag.equals(other.tag);
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (item.isPresent()) return stack.getItem() == item.get();
        return stack.is(tag.orElseThrow()) && !(stack.getItem() instanceof IModifiable);
    }

    public List<Item> options() {
        if (item.isPresent()) return List.of(item.get());
        List<Item> out = new ArrayList<>();
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag.orElseThrow())) out.add(holder.value());
        return out;
    }

    public ItemStack icon() {
        if (item.isPresent()) return new ItemStack(item.get());
        List<Item> options = options();
        return new ItemStack(options.isEmpty() ? Items.BARRIER
                : options.get((int) (System.currentTimeMillis() / CYCLE_MS % options.size())));
    }

    public Component name() {
        if (item.isPresent()) return new ItemStack(item.get()).getHoverName();
        Identifier id = tag.orElseThrow().location();
        String key = "tag.item." + id.getNamespace() + "." + id.getPath().replace('/', '.');
        if (Language.getInstance().has(key)) return Component.translatable(key);
        return options().isEmpty() ? Component.literal("#" + id) : icon().getHoverName();
    }

    public Component label() {
        return Component.literal(count + " x ").append(name());
    }
}
