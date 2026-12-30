package com.titammods.hephaestus_tools.table;

import com.titammods.hephaestus_tools.table.upgrade.UpgradeCost;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeDefinition;
import com.titammods.hephaestus_tools.table.upgrade.UpgradeManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;

public record ToolUpgrade(Identifier id, String nameKey, UpgradeDefinition defaults, Identifier icon) {

    public ToolUpgrade(Identifier id, String nameKey, Set<ToolRole> roles, int maxLevel, Item costItem, int baseCost, Identifier icon) {
        this(id, nameKey, UpgradeDefinition.scaling(roles, maxLevel, costItem, baseCost), icon);
    }

    public UpgradeDefinition definition() {
        return UpgradeManager.getInstance().get(id).orElse(defaults);
    }

    public boolean enabled() {
        return definition().enabled();
    }

    public Set<ToolRole> roles() {
        UpgradeDefinition definition = definition();
        return definition.enabled() ? definition.roles() : defaults.roles();
    }

    public int maxLevel() {
        UpgradeDefinition definition = definition();
        return definition.enabled() ? definition.maxLevel() : defaults.maxLevel();
    }

    public List<UpgradeCost> costs(int targetLevel) {
        return definition().costs(targetLevel);
    }

    public boolean accepts(ItemStack stack, int targetLevel) {
        for (UpgradeCost cost : costs(targetLevel)) if (cost.matches(stack)) return true;
        return false;
    }
}
