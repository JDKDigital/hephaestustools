package com.titammods.hephaestus_tools.table.upgrade;

import com.titammods.hephaestus_tools.table.ToolRole;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffects;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BuiltInUpgrades {

    private BuiltInUpgrades() {}

    public static Map<Identifier, UpgradeDefinition> definitions() {
        Map<Integer, UpgradeLevel> milestones = Map.of(
                6, UpgradeLevel.scalingWith(UpgradeCost.of(Items.NETHER_STAR, 5)),
                7, UpgradeLevel.scalingWith(UpgradeCost.of(Items.TORCHFLOWER)),
                8, UpgradeLevel.scalingWith(UpgradeCost.of(Items.DRIED_GHAST)),
                9, UpgradeLevel.scalingWith(UpgradeCost.of(Items.PALE_OAK_LOG, 64)),
                10, UpgradeLevel.scalingWith(UpgradeCost.of(Items.MACE), UpgradeCost.of(Items.DRAGON_EGG)));

        Map<Identifier, UpgradeDefinition> out = new LinkedHashMap<>();
        out.put(ModifierEffects.REINFORCED, UpgradeDefinition.scaling(
                EnumSet.of(ToolRole.MINING, ToolRole.COMBAT, ToolRole.HARVEST), 5, Items.OBSIDIAN, 6));
        out.put(ModifierEffects.HASTE, UpgradeDefinition.scaling(
                EnumSet.of(ToolRole.MINING), 10, Items.REDSTONE_BLOCK, 4).withLevels(milestones));
        out.put(ModifierEffects.FORTUNE, UpgradeDefinition.scaling(
                EnumSet.of(ToolRole.MINING, ToolRole.HARVEST), 10, Items.DIAMOND, 3).withLevels(milestones)
                .withIncompatible(List.of(ModifierEffects.SILK_TOUCH)));
        out.put(ModifierEffects.SHARPNESS, UpgradeDefinition.scaling(
                EnumSet.of(ToolRole.COMBAT), 10, Items.DIAMOND, 2).withLevels(milestones));
        out.put(ModifierEffects.LOOTING, UpgradeDefinition.scaling(
                EnumSet.of(ToolRole.COMBAT), 10, Items.EMERALD, 4).withLevels(milestones)
                .withIncompatible(List.of(ModifierEffects.SILK_TOUCH)));
        out.put(ModifierEffects.SILK_TOUCH, UpgradeDefinition.scaling(
                EnumSet.of(ToolRole.MINING, ToolRole.HARVEST), 1, Items.ECHO_SHARD, 6)
                .withIncompatible(List.of(ModifierEffects.FORTUNE, ModifierEffects.LOOTING)));
        out.put(ModifierEffects.FLAME, UpgradeDefinition.scaling(
                EnumSet.of(ToolRole.COMBAT), 1, Items.BLAZE_ROD, 8));
        out.put(ModifierEffects.SWEEPING, UpgradeDefinition.scaling(
                EnumSet.of(ToolRole.COMBAT), 3, Items.DIAMOND, 2));
        return out;
    }
}
